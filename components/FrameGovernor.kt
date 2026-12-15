package com.example.app.ui.components

/**
 * Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
 * Vendor-copy into your app: change the package line. Ported from BLOO
 * (ServerReset/Bloo FrameBudgetJudge + AdaptiveFrameRate): step 1 votes the
 * window's preferredRefreshRate down to the highest intermediate rate
 * (>=90Hz) when frames keep missing the full rate (24 of last 48 late),
 * restoring after 3s calm; step 2 (FrameBudgetJudge) sets the costly
 * drawing aside (struggling -> flat) and latches on a second trip.
 */

import android.app.Activity
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.SystemClock
import android.util.Log
import android.view.FrameMetrics
import android.view.Window
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The frame governor's step-2 decision (BLOO `FrameBudgetJudge` in
 * ServerReset/Bloo), with no Android in it so it can be tested: fed each
 * frame's duration, it says when to set the costliest drawing aside (most
 * of the last [window] frames over one 60 Hz frame) and when to bring it
 * back (nothing over budget for [recoverMs]). A second step-aside is for
 * the rest of the run, so the effects never flicker on and off.
 */
internal class FrameBudgetJudge(
    var budgetMs: Float = 1000f / 60f,
    private val window: Int = 48,
    private val overToTrip: Int = 24,
    private val settleMs: Long = 5_000L,
    private val recoverMs: Long = 20_000L,
    private val pauseMs: Float = 700f,
) {
    private val recent = BooleanArray(window)
    private var cursor = 0
    private var overCount = 0
    private var startedAt = 0L
    private var lastOverAt = 0L

    var struggling = false
        private set

    var stepAsides = 0
        private set

    val canRecover: Boolean get() = struggling && stepAsides < 2

    fun restart(now: Long) {
        startedAt = now
        recent.fill(false)
        cursor = 0
        overCount = 0
    }

    fun onFrame(frameMs: Float, now: Long): Boolean {
        if (now - startedAt < settleMs || frameMs > pauseMs) return false
        val over = frameMs > budgetMs * 1.05f
        if (recent[cursor]) overCount--
        recent[cursor] = over
        if (over) overCount++
        cursor = (cursor + 1) % window
        if (over) lastOverAt = now
        if (!struggling && overCount >= overToTrip) {
            struggling = true
            stepAsides++
            return true
        }
        return false
    }

    val overInWindow: Int get() = overCount

    fun checkRecover(now: Long): Boolean {
        if (!canRecover || now - lastOverAt < recoverMs) return false
        struggling = false
        recent.fill(false)
        overCount = 0
        return true
    }
}

/**
 * Watches the activity's frames and publishes the struggling verdict
 * (BLOO `AdaptiveFrameRate` step 2, condensed: no refresh-rate voting —
 * this panel has no intermediate rate to step down to — and no GPU hint
 * session). When struggling trips, the app's power tier drops to FLAT:
 * backdrop blur/refraction and ambient pulsing step aside, springs
 * become plain tweens. A second trip latches for the rest of the run.
 */
object FrameGovernor {
    private const val TAG = "FrameGovernor"
    private const val RECOVER_CHECK_MS = 5_000L

    private val _struggling = MutableStateFlow(false)
    val struggling: StateFlow<Boolean> = _struggling.asStateFlow()

    private val judge = FrameBudgetJudge()

    // Step 1 (BLOO refresh-rate voting): step down to a steady intermediate
    // rate while frames cannot keep up with the full rate, back up when calm.
    private const val HIGH_REFRESH_HZ = 75f
    private const val CAPPED_HZ = 90f
    private const val VOTE_WINDOW = 48
    private const val HEAVY_TO_CAP = 24
    private const val CALM_MS = 3_000L
    private val recentLate = BooleanArray(VOTE_WINDOW)
    private var lateCursor = 0
    private var heavyCount = 0
    private var capped = false
    private var stepHz: Float? = null
    private var lastHeavyAt = 0L
    private var activityRef = java.lang.ref.WeakReference<android.app.Activity?>(null)
    private var listener: Window.OnFrameMetricsAvailableListener? = null
    private var thread: HandlerThread? = null

    fun install(activity: Activity) {
        if (listener != null) return
        // An emulator draws in software, where every frame is slow: judging
        // it would only switch the effects off in CI screenshots (BLOO guard).
        if (Build.HARDWARE == "ranchu" || Build.HARDWARE == "goldfish") return
        judge.restart(SystemClock.uptimeMillis())
        activityRef = java.lang.ref.WeakReference(activity)
        val refresh = refreshRate(activity)
        stepHz = if (refresh >= HIGH_REFRESH_HZ && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            stepDownHz(activity, refresh)
        } else null
        recentLate.fill(false)
        lateCursor = 0
        heavyCount = 0
        capped = false
        val t = HandlerThread("fnb-frame-rate").also { it.start() }
        thread = t
        val handler = Handler(t.looper)
        if (judge.canRecover) scheduleRecoverCheck(handler)
        val l = Window.OnFrameMetricsAvailableListener { _, metrics, _ ->
            if (metrics.getMetric(FrameMetrics.FIRST_DRAW_FRAME) == 1L) return@OnFrameMetricsAvailableListener
            val totalNs = metrics.getMetric(FrameMetrics.TOTAL_DURATION)
            val deadlineNs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                metrics.getMetric(FrameMetrics.DEADLINE)
            } else 0L
            val late = if (deadlineNs > 0L) totalNs > deadlineNs else totalNs / 1_000_000f > judge.budgetMs * 1.05f
            judgeSixty(if (late) judge.budgetMs * 2f else 0f, handler)
            // Step 1: rate voting (only where the panel has a step-down rate).
            val step = stepHz
            if (step != null) {
                if (recentLate[lateCursor]) heavyCount--
                recentLate[lateCursor] = late
                if (late) heavyCount++
                lateCursor = (lateCursor + 1) % VOTE_WINDOW
                if (late) lastHeavyAt = SystemClock.uptimeMillis()
                if (!capped && heavyCount >= HEAVY_TO_CAP) {
                    capped = true
                    Handler(android.os.Looper.getMainLooper()).post { vote(step) }
                    Log.d(TAG, "frame rate: stepping down to ${step.toInt()} Hz ($heavyCount of $VOTE_WINDOW frames late)")
                    scheduleCalmCheck(handler)
                }
            }
        }
        listener = l
        activity.window.addOnFrameMetricsAvailableListener(l, handler)
        Log.d(TAG, "watching frames (budget ${judge.budgetMs} ms)")
    }

    private fun judgeSixty(frameMs: Float, handler: Handler) {
        if (!judge.onFrame(frameMs, SystemClock.uptimeMillis())) return
        _struggling.value = true
        Log.d(TAG, "frame budget: costliest drawing aside (${judge.overInWindow} of 48 frames over ${judge.budgetMs} ms)")
        if (judge.canRecover) scheduleRecoverCheck(handler)
    }

    private fun scheduleRecoverCheck(handler: Handler) {
        handler.postDelayed({
            if (!judge.struggling) return@postDelayed
            if (judge.checkRecover(SystemClock.uptimeMillis())) {
                _struggling.value = false
                Log.d(TAG, "frame budget: blur and ambient motion back on")
            } else if (judge.canRecover) {
                scheduleRecoverCheck(handler)
            }
        }, RECOVER_CHECK_MS)
    }

    private fun scheduleCalmCheck(handler: Handler) {
        handler.postDelayed({
            if (!capped) return@postDelayed
            if (SystemClock.uptimeMillis() - lastHeavyAt >= CALM_MS) {
                capped = false
                recentLate.fill(false)
                lateCursor = 0
                heavyCount = 0
                Handler(android.os.Looper.getMainLooper()).post { vote(0f) }
                Log.d(TAG, "frame rate: back to the screen's full rate")
            } else {
                scheduleCalmCheck(handler)
            }
        }, CALM_MS)
    }

    /** Asks the window for [hz] (0 = no preference); the system decides. */
    private fun vote(hz: Float) {
        val activity = activityRef.get() ?: return
        if (activity.isFinishing || activity.isDestroyed) return
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.R) return
        val window = activity.window
        val attributes = window.attributes
        if (attributes.preferredRefreshRate == hz) return
        attributes.preferredRefreshRate = hz
        window.attributes = attributes
    }

    @Suppress("DEPRECATION")
    private fun refreshRate(activity: Activity): Float =
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            activity.display?.refreshRate ?: 60f
        } else {
            activity.windowManager.defaultDisplay.refreshRate
        }

    @Suppress("DEPRECATION")
    private fun stepDownHz(activity: Activity, full: Float): Float? {
        val display = (if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            activity.display
        } else {
            activity.windowManager.defaultDisplay
        }) ?: return null
        val current = display.mode
        val rates = display.supportedModes
            .filter { it.physicalWidth == current.physicalWidth && it.physicalHeight == current.physicalHeight }
            .map { it.refreshRate }
        return chooseStepDownHz(rates, full)
    }

    fun uninstall(activity: Activity) {
        listener?.let { runCatching { activity.window.removeOnFrameMetricsAvailableListener(it) } }
        listener = null
        thread?.quitSafely()
        thread = null
        if (capped) {
            capped = false
            vote(0f)
        }
        recentLate.fill(false)
        lateCursor = 0
        heavyCount = 0
        activityRef = java.lang.ref.WeakReference(null)
    }
}

/**
 * The rate to step down to: the highest rate in [rates] at least 90 Hz and
 * below [fullHz], or null when the panel has none there (BLOO stepDownHz
 * selection, without the mode/size filtering of the call site).
 */
internal fun chooseStepDownHz(rates: List<Float>, fullHz: Float): Float? =
    rates.filter { it >= 89.5f && it < fullHz - 1f }.maxOrNull()
