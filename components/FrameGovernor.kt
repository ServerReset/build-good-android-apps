package com.example.app.ui.components

/**
 * Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
 * Vendor-copy into your app: change the package line. Ported from BLOO
 * (ServerReset/Bloo FrameBudgetJudge + AdaptiveFrameRate + GpuWorkHints):
 * step 1 votes preferredRefreshRate down to the highest intermediate rate
 * (>=90Hz) when frames keep missing the full rate; step 2 sets costly
 * drawing aside (struggling -> flat) and latches on a second trip; GPU
 * hint sessions report real GPU frame time to PerformanceHintManager on
 * API 35+ so the platform governor can raise clocks before frames miss.
 */

import android.app.Activity
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.PerformanceHintManager
import android.os.Process
import android.os.SystemClock
import android.os.WorkDuration
import android.util.Log
import android.view.FrameMetrics
import android.view.Window
import androidx.annotation.RequiresApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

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
 * (BLOO `AdaptiveFrameRate`): step 1 votes the refresh rate down where
 * the panel has an intermediate rate, step 2 sets the costliest drawing
 * aside when frames cannot hold 60 Hz, and every judged frame is also
 * reported to the platform GPU hint session ([GpuWorkHints]) so the
 * system GPU governor can raise clocks before frames actually miss.
 * When struggling trips, the app's power tier drops to FLAT: backdrop
 * blur/refraction and ambient pulsing step aside, springs become plain
 * tweens. A second trip latches for the rest of the run.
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

    // GPU hint session, created lazily on the first judged frame (BLOO):
    // the RenderThread only exists once the window has drawn something.
    private const val GPU_HINT_HEADROOM = 1.0
    private var gpuHints: GpuWorkHints? = null
    private var gpuHintsTried = false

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
        val appContext = activity.applicationContext
        val l = Window.OnFrameMetricsAvailableListener { _, metrics, _ ->
            if (metrics.getMetric(FrameMetrics.FIRST_DRAW_FRAME) == 1L) return@OnFrameMetricsAvailableListener
            val totalNs = metrics.getMetric(FrameMetrics.TOTAL_DURATION)
            val deadlineNs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                metrics.getMetric(FrameMetrics.DEADLINE)
            } else 0L
            val late = if (deadlineNs > 0L) totalNs > deadlineNs else totalNs / 1_000_000f > judge.budgetMs * 1.05f
            reportGpuHint(appContext, metrics, refresh)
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

    /**
     * Reports one frame's timings, GPU time included, against the budget
     * the screen runs at now (frame-metrics thread; BLOO `reportGpuHint`).
     * The session is created on the first judged frame, once a render
     * thread exists, and only once per install.
     */
    private fun reportGpuHint(context: Context, metrics: FrameMetrics, refresh: Float) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return
        if (metrics.getMetric(FrameMetrics.FIRST_DRAW_FRAME) == 1L) return
        val effectiveHz = if (capped) (stepHz ?: refresh) else refresh
        if (effectiveHz <= 0f) return
        val budgetNs = (1_000_000_000.0 / effectiveHz * GPU_HINT_HEADROOM).toLong()
        if (budgetNs <= 0L) return
        if (!gpuHintsTried) {
            gpuHintsTried = true
            gpuHints = GpuWorkHints.create(context, budgetNs)
        }
        val hints = gpuHints ?: return
        hints.setTarget(budgetNs)
        val totalNs = metrics.getMetric(FrameMetrics.TOTAL_DURATION)
        val gpuNs = metrics.getMetric(FrameMetrics.GPU_DURATION)
        hints.report(
            startNs = metrics.getMetric(FrameMetrics.INTENDED_VSYNC_TIMESTAMP),
            totalNs = totalNs,
            gpuNs = gpuNs,
        )
        hints.nudgeIfLate(totalNs = totalNs, gpuNs = gpuNs)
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
        // GpuWorkHints wraps API 31 types and is only created on Android 15+.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) gpuHints?.close()
        gpuHints = null
        gpuHintsTried = false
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

/** CPU/GPU split for one reported frame: GPU clamped to [0, total], CPU at least 1 ns. */
internal fun gpuHintDurations(totalNs: Long, gpuNs: Long): Pair<Long, Long>? {
    if (totalNs <= 0L) return null
    val gpu = gpuNs.coerceIn(0L, totalNs)
    val cpu = (totalNs - gpu).coerceAtLeast(1L)
    return cpu to gpu
}

/** Whether a late, GPU-heavy frame should send the load-up nudge now (at most twice a second). */
internal fun shouldNudgeGpu(totalNs: Long, gpuNs: Long, targetNs: Long, nowMs: Long, lastNudgeMs: Long): Boolean {
    if (targetNs <= 0L || totalNs <= targetNs || gpuNs * 2L < targetNs) return false
    return nowMs - lastNudgeMs >= GPU_LOAD_UP_EVERY_MS
}

internal const val GPU_LOAD_UP_EVERY_MS = 500L

/**
 * Tells Android how long each frame took, GPU time included, against the
 * frame budget (the platform's performance hints; BLOO `GpuWorkHints`).
 *
 * The platform's own renderer reports a GPU duration of zero to the hint
 * session, so nothing told the governor the frames were late on the GPU
 * and it left the clock low. Reporting the real GPU time (FrameMetrics)
 * lets it raise the clock as frames near the budget, also when no finger
 * is down. GPU time can be reported from Android 15 (API 35); earlier
 * only the CPU time, which the platform already sends. A no-op where
 * hints are unsupported.
 */
// The whole class wraps API 31 types; create() returns null below Android 15, where the
// GPU-duration reporting is only meaningful.
@RequiresApi(Build.VERSION_CODES.S)
internal class GpuWorkHints private constructor(
    private val session: PerformanceHintManager.Session,
    initialTargetNs: Long,
) {
    private var targetNs: Long = initialTargetNs
    private var lastLoadUpMs = 0L

    /** The budget a frame should fit, in ns (one refresh period at the rate the screen runs now). */
    fun setTarget(budgetNs: Long) {
        if (budgetNs <= 0L || budgetNs == targetNs) return
        targetNs = budgetNs
        runCatching { session.updateTargetWorkDuration(budgetNs) }
    }

    /** One frame: when it was meant to start, how long it took in all, and how much of that the GPU took (0 if unknown). */
    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    fun report(startNs: Long, totalNs: Long, gpuNs: Long) {
        if (startNs <= 0L || totalNs <= 0L) return
        val (cpuNs, gpuDurationNs) = gpuHintDurations(totalNs, gpuNs) ?: return
        runCatching {
            session.reportActualWorkDuration(
                WorkDuration().apply {
                    setWorkPeriodStartTimestampNanos(startNs)
                    setActualTotalDurationNanos(totalNs)
                    // The CPU part of the frame (main thread and render thread); the platform requires it to be positive.
                    setActualCpuDurationNanos(cpuNs)
                    setActualGpuDurationNanos(gpuDurationNs)
                },
            )
        }
    }

    /**
     * Asks for more GPU at once (the session's GPU load-up hint) when a
     * frame ran over its budget with the GPU the larger part. At most
     * twice a second.
     */
    fun nudgeIfLate(totalNs: Long, gpuNs: Long) {
        val now = SystemClock.uptimeMillis()
        if (!shouldNudgeGpu(totalNs, gpuNs, targetNs, now, lastLoadUpMs)) return
        lastLoadUpMs = now
        val hint = GPU_LOAD_UP ?: return
        val send = SEND_HINT ?: return
        runCatching { send.invoke(session, hint) }
    }

    fun close() {
        runCatching { session.close() }
    }

    companion object {
        /**
         * The platform's own GPU load-up hint (Session.GPU_LOAD_UP), read
         * from the platform rather than written here as a number, so a
         * release without it simply sends nothing.
         */
        private val GPU_LOAD_UP: Int? by lazy {
            runCatching { PerformanceHintManager.Session::class.java.getField("GPU_LOAD_UP").getInt(null) }.getOrNull()
        }

        /** The session's hint call, where the platform exposes it to apps; absent, only the durations are reported. */
        private val SEND_HINT: java.lang.reflect.Method? by lazy {
            runCatching {
                PerformanceHintManager.Session::class.java.getMethod("sendHint", Int::class.javaPrimitiveType)
            }.getOrNull()
        }

        /**
         * A hint session for this process's main thread and render thread,
         * or null where GPU hints cannot be reported (before Android 15,
         * no hint service, or the render thread not found).
         */
        @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
        fun create(context: Context, budgetNs: Long): GpuWorkHints? {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return null
            if (budgetNs <= 0L) return null
            val manager = context.getSystemService(PerformanceHintManager::class.java) ?: return null
            val renderThread = renderThreadTid() ?: return null
            val tids = intArrayOf(Process.myTid(), renderThread)
            val session = runCatching { manager.createHintSession(tids, budgetNs) }.getOrNull() ?: return null
            val loadUp = SEND_HINT != null && GPU_LOAD_UP != null
            Log.d(
                "FrameGovernor",
                "GPU hints: session created (load-up hint ${if (loadUp) "available" else "not available"})",
            )
            return GpuWorkHints(session, budgetNs)
        }

        /** The render thread's id, found by name among this process's threads. */
        private fun renderThreadTid(): Int? = runCatching {
            File("/proc/self/task").listFiles()?.firstOrNull { dir ->
                runCatching { File(dir, "comm").readText().trim() == "RenderThread" }.getOrDefault(false)
            }?.name?.toIntOrNull()
        }.getOrNull()
    }
}
