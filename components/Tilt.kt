package com.example.app.ui.components

/**
 * Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
 * Vendor-copy into your app: change the package line. Ported from BLOO
 * (ServerReset/Bloo Tilt.kt + GlassChrome.liquidRim): one accelerometer
 * listener (NORMAL rate, while started) feeds a pure TiltFilter (seeded
 * fast/slow averages; high-passed lean clamped to TiltMax, held-angle
 * clamped to +-1); state is READ in the draw phase so samples redraw the
 * rim sheen without recomposing. Gate at the root: provide only on the
 * full-motion tier with reduced motion off. Pure sheen math
 * (sheenCentre/sheenStrength/glintStrength) is unit-tested.
 */

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.abs
import kotlin.math.hypot

/*
 * The phone's tilt, read once for the whole app (BLOO Tilt.kt, condensed):
 * the glass rim's sheen glides with it, so there is one sensor listener and
 * one pair of numbers, not one per consumer. Both readings are small, eased
 * and high-passed (a rested hold reads as zero, a change of grip as a brief
 * lean), and both are READ in the draw phase, so a sample redraws what reads
 * it and recomposes nothing. The idle-touch gate is deliberately omitted
 * (this is a live meter screen; the listener runs at NORMAL rate only while
 * the app is started and motion is allowed).
 */

/** Tilt gain per m/s^2, the most the tilt may reach, and the easing between samples. */
private const val TiltGain = 0.012f
const val TiltMax = 0.06f
private const val TiltEase = 0.12f

/** The held-angle reading range (m/s^2 of turning from the settled grip) and its easing. */
private const val HoldRange = 3f
private const val HoldEase = 0.12f
private const val HoldStep = 0.01f

/** A write only when it has moved by more than the eye can see: each write redraws every reader. */
private const val TiltStep = 0.004f

/** The most often the tilt is published (ms between writes); the filters still take every sample. */
private const val TiltPublishMs = 100L

/** The eased, high-passed tilt on each axis, -[TiltMax]..[TiltMax]. */
@Stable
class TiltState {
    var x by mutableFloatStateOf(0f)
    var y by mutableFloatStateOf(0f)

    /** How far the phone is turned from the grip it has settled into, -1..1 per axis. */
    var holdX by mutableFloatStateOf(0f)
    var holdY by mutableFloatStateOf(0f)

    /** Plain, not state: the sensor callback reads it, nothing draws from it. */
    @Volatile var paused: Boolean = false
}

/** The app's tilt, or null where none is provided or motion is gated off: readers then see a phone lying still. */
val LocalTilt = compositionLocalOf<TiltState?> { null }

/**
 * The pure filter behind the listener (BLOO listener math): raw values include
 * gravity (~9.8 m/s^2). The fast average tracks the sensor, the slow average
 * tracks the settled grip; their difference is the lean, centred at any
 * resting angle. Seeded from the first sample so rest reads as zero.
 */
internal class TiltFilter {
    private var rawX = 0f
    private var rawY = 0f
    private var baseX = 0f
    private var baseY = 0f
    private var seeded = false

    /** One sample ([x] = -accelerometer.x, [y] = accelerometer.y, as BLOO reads them). Returns [targetX, targetY, holdTargetX, holdTargetY]. */
    fun onSample(x: Float, y: Float): FloatArray {
        if (!seeded) {
            rawX = x; rawY = y; baseX = x; baseY = y; seeded = true
        }
        val fastAlpha = 0.08f
        val slowAlpha = 0.01f
        rawX = rawX * (1 - fastAlpha) + x * fastAlpha
        rawY = rawY * (1 - fastAlpha) + y * fastAlpha
        baseX = baseX * (1 - slowAlpha) + x * slowAlpha
        baseY = baseY * (1 - slowAlpha) + y * slowAlpha
        val dx = rawX - baseX
        val dy = rawY - baseY
        return floatArrayOf(
            (dx * TiltGain).coerceIn(-TiltMax, TiltMax),
            (dy * TiltGain).coerceIn(-TiltMax, TiltMax),
            (dx / HoldRange).coerceIn(-1f, 1f),
            (dy / HoldRange).coerceIn(-1f, 1f),
        )
    }
}

/**
 * Listens to the accelerometer while the app is on screen and [active]
 * (the root passes power-tier/reduced-motion gating), feeding the returned
 * [TiltState]. When [active] goes false the readings ease back to zero and
 * the listener stands down.
 */
@Composable
fun rememberTilt(active: Boolean): TiltState {
    val tilt = remember { TiltState() }
    if (!active) {
        LaunchedEffect(Unit) { tilt.x = 0f; tilt.y = 0f; tilt.holdX = 0f; tilt.holdY = 0f }
        return tilt
    }
    val ctx = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(ctx, lifecycleOwner) {
        val mgr = ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = mgr.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val filter = TiltFilter()
        var lastPublish = 0L
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (tilt.paused) return
                val t = filter.onSample(-event.values[0], event.values[1])
                val now = SystemClock.uptimeMillis()
                if (now - lastPublish < TiltPublishMs) return
                lastPublish = now
                val nx = tilt.x + (t[0] - tilt.x) * TiltEase
                val ny = tilt.y + (t[1] - tilt.y) * TiltEase
                if (abs(nx - tilt.x) > TiltStep) tilt.x = nx
                if (abs(ny - tilt.y) > TiltStep) tilt.y = ny
                val hx = tilt.holdX + (t[2] - tilt.holdX) * HoldEase
                val hy = tilt.holdY + (t[3] - tilt.holdY) * HoldEase
                if (abs(hx - tilt.holdX) > HoldStep) tilt.holdX = hx
                if (abs(hy - tilt.holdY) > HoldStep) tilt.holdY = hy
            }

            override fun onAccuracyChanged(s: Sensor, acc: Int) {}
        }
        // Listening only while the app is on screen: the observer replays
        // ON_START on attach. NORMAL (~5Hz), not UI: this is a slow parallax.
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> if (sensor != null) mgr.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
                Lifecycle.Event.ON_STOP -> mgr.unregisterListener(listener)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mgr.unregisterListener(listener)
        }
    }
    return tilt
}

/**
 * Where the sheen band's middle sits along the rim sweep, 0..1 and a little
 * beyond so it can leave the pebble: mostly from turning about the long
 * axis, a little from tipping. Level is the middle (BLOO sheenCentre).
 */
fun sheenCentre(holdX: Float, holdY: Float): Float =
    (0.5f + (holdX * 0.8f + holdY * 0.35f) * 0.65f).coerceIn(-0.15f, 1f + 0.15f)

/** The sheen's strength: a steady base from the held angle, swelling with recent motion, 0..1. */
fun sheenStrength(motion: Float): Float = 0.55f + 0.45f * motion.coerceIn(0f, 1f)

/** How hard the phone is moving, 0 (held still) to 1 (the most the tilt reaches). */
fun glintStrength(tiltX: Float, tiltY: Float): Float = (hypot(tiltX, tiltY) / TiltMax).coerceIn(0f, 1f)
