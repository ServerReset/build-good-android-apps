package com.lordreset.fnb58.data

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.Choreographer
import java.lang.ref.WeakReference
import java.util.Locale

/** Frame-time buckets for the startup window. Pure; unit-tested. */
data class FrameBuckets(
    val count: Int,
    val avgMs: Double,
    val over16: Int,
    val over32: Int,
    val over50: Int,
    val over100: Int,
    val worstMs: Double,
)

fun frameBuckets(durationsMs: List<Double>) : FrameBuckets = frameBucketsBackend(durationsMs = durationsMs)

fun formatStartupSummary(elapsedMs: Long, buckets: FrameBuckets): String =
    "frames settled: ${buckets.count} frames in ${elapsedMs}ms, " +
        "avg ${String.format(Locale.US, "%.1f", buckets.avgMs)}ms, " +
        ">16ms ${buckets.over16}, >32ms ${buckets.over32}, >50ms ${buckets.over50}, >100ms ${buckets.over100}, " +
        "worst ${String.format(Locale.US, "%.1f", buckets.worstMs)}ms"

/**
 * Per-frame jank telemetry for the first seconds of a cold start (BLOO
 * StartupFrameMonitor, condensed): counts frames for [WINDOW_MS] or
 * [MAX_FRAMES], logs individual hitches (>32ms) to logcat, then emits one
 * summary line both to logcat and to the registered sink (the repo's event
 * log, so it lands in the exported diagnostics). Also reports the system
 * "fully drawn" signal on the first frame. Costs nothing after settling:
 * the callback unregisters and a handler backstop guarantees one summary.
 */
object StartupFrameMonitor {
    private const val TAG = "FnbStartup"
    private const val HITCH_MS = 32.0
    private const val WINDOW_MS = 6_000L
    private const val MAX_FRAMES = 400

    private var scheduled = false
    private var settled = false
    private var windowStartUptime = 0L
    private var lastFrameNanos = 0L
    private var firstFrameSeen = false
    private val durationsMs = ArrayList<Double>(MAX_FRAMES)
    private var activityRef: WeakReference<Activity>? = null

    @Volatile
    var summary: String? = null
        private set

    private var listener: ((String) -> Unit)? = null
    private var delivered = false

    /** Begin the window. Idempotent: later calls are ignored. */
    fun start(activity: Activity?) {
        if (scheduled) return
        scheduled = true
        activityRef = activity?.let { WeakReference(it) }
        windowStartUptime = SystemClock.uptimeMillis()
        Choreographer.getInstance().postFrameCallback(frameCallback)
        Handler(Looper.getMainLooper()).postDelayed({ settle() }, WINDOW_MS + 250L)
    }

    /** One-shot summary sink; if the summary already landed it fires immediately. */
    @Synchronized
    fun setSummaryListener(onSummary: (String) -> Unit) {
        listener = onSummary
        val s = summary
        if (s != null && !delivered) {
            delivered = true
            onSummary(s)
        }
    }

    @Synchronized
    private fun settle() {
        if (settled) return
        settled = true
        val elapsed = SystemClock.uptimeMillis() - windowStartUptime
        val text = formatStartupSummary(elapsed, frameBuckets(durationsMs))
        summary = text
        Log.d(TAG, text)
        val l = listener
        if (l != null && !delivered) {
            delivered = true
            l(text)
        }
    }

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            val nowUptime = SystemClock.uptimeMillis()
            if (!firstFrameSeen) {
                firstFrameSeen = true
                runCatching { activityRef?.get()?.reportFullyDrawn() }
            }
            if (lastFrameNanos != 0L) {
                val frameMs = (frameTimeNanos - lastFrameNanos) / 1_000_000.0
                durationsMs.add(frameMs)
                if (frameMs > HITCH_MS) {
                    Log.d(
                        TAG,
                        "frame ${durationsMs.size}: ${String.format(Locale.US, "%.1f", frameMs)}ms " +
                            "(+${nowUptime - windowStartUptime}ms into window)",
                    )
                }
            }
            lastFrameNanos = frameTimeNanos

            val elapsedInWindow = nowUptime - windowStartUptime
            if (elapsedInWindow < WINDOW_MS && durationsMs.size < MAX_FRAMES) {
                Choreographer.getInstance().postFrameCallback(this)
            } else {
                settle()
            }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

fun frameBucketsBackend(durationsMs: List<Double>) : FrameBuckets {
    var total = 0.0
    var worst = 0.0
    var over16 = 0
    var over32 = 0
    var over50 = 0
    var over100 = 0
    for (d in durationsMs) {
        total += d
        if (d > worst) worst = d
        if (d > 16.0) over16++
        if (d > 32.0) over32++
        if (d > 50.0) over50++
        if (d > 100.0) over100++
    }
    return FrameBuckets(
        count = durationsMs.size,
        avgMs = if (durationsMs.isEmpty()) 0.0 else total / durationsMs.size,
        over16 = over16,
        over32 = over32,
        over50 = over50,
        over100 = over100,
        worstMs = worst,
    )
}
