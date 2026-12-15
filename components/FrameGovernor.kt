package com.example.app.ui.components

/**
 * Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
 * Vendor-copy into your app: change the package line. Ported from BLOO
 * (ServerReset/Bloo FrameBudgetJudge + AdaptiveFrameRate step 2): a pure
 * frame-budget judge (48-frame window, settle, trip, recover, latch) fed by
 * Window.OnFrameMetricsAvailableListener. When struggling trips, callers
 * drop glass to flat and gate springs/ambient motion (see LiquidGlass.kt
 * PowerTier + PressGrowthGroup.kt expressivePressFraction).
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
    private var listener: Window.OnFrameMetricsAvailableListener? = null
    private var thread: HandlerThread? = null

    fun install(activity: Activity) {
        if (listener != null) return
        // An emulator draws in software, where every frame is slow: judging
        // it would only switch the effects off in CI screenshots (BLOO guard).
        if (Build.HARDWARE == "ranchu" || Build.HARDWARE == "goldfish") return
        judge.restart(SystemClock.uptimeMillis())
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

    fun uninstall(activity: Activity) {
        listener?.let { runCatching { activity.window.removeOnFrameMetricsAvailableListener(it) } }
        listener = null
        thread?.quitSafely()
        thread = null
    }
}
