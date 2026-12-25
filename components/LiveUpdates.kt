package com.lordreset.fnb58

import com.lordreset.fnb58.core.R

/**
 * Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
 * Vendor-copy into your app: change the package line and manifest (service +
 * POST_NOTIFICATIONS/FOREGROUND_SERVICE_SPECIAL_USE permissions + specialUse
 * subtype property). Android Live Updates pattern: a specialUse foreground
 * service posts a promoted ongoing notification (API 36+
 * setRequestPromotedOngoing + ProgressStyle scaled to a limit) while the
 * measured thing streams; content title carries the headline value, body
 * the detail segments. Calm the readout: refresh <=1/3s from the caller,
 * EMA-smooth displayed values, deadband on the rounded snapshot so equal
 * frames never re-post, coarse display precision (0.1 headline units).
 */

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.drawable.Icon
import android.os.Build
import android.os.IBinder
import androidx.core.content.ContextCompat
import java.util.Locale

/**
 * Live Updates readout while streaming (Android 16+ promoted ongoing
 * notifications; plain ongoing notification on older versions): a
 * foreground service posting a promoted chip + shade notification with
 * the current draw. The progress bar scales watts against the user's
 * high-power alert limit. Started/stopped by MainActivity on stream
 * state; content refreshed at most once a second from there.
 */
class LiveMeterService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureChannel(this)
        val notification = buildNotification(this, latest)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            } else {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            }
            startForeground(NOTIFICATION_ID, notification, type)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        running = true
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        running = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).cancel(NOTIFICATION_ID)
        super.onDestroy()
    }

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "live_meter"

        @Volatile private var running = false
        @Volatile private var latest: LiveSnapshot = LiveSnapshot()

        fun start(context: Context) {
            ContextCompat.startForegroundService(context, Intent(context, LiveMeterService::class.java))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, LiveMeterService::class.java))
        }

        /** Refreshes the posted notification (no-op until the service runs). */
        fun update(context: Context, snapshot: LiveSnapshot) {
            latest = snapshot
            if (!running) return
            ensureChannel(context)
            val nm = context.getSystemService(NotificationManager::class.java)
            nm?.notify(NOTIFICATION_ID, buildNotification(context, snapshot))
        }

        private fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            val existing = nm.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                nm.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, "Live meter", NotificationManager.IMPORTANCE_DEFAULT).apply {
                        description = "Current power draw while streaming from your FNB meter"
                        setShowBadge(false)
                        setSound(null, null)
                    },
                )
            } else if (existing.importance < NotificationManager.IMPORTANCE_DEFAULT) {
                // Created LOW by an earlier build: recreate at DEFAULT so
                // the readout promotes out of the shade's Silent section.
                nm.deleteNotificationChannel(CHANNEL_ID)
                nm.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, "Live meter", NotificationManager.IMPORTANCE_DEFAULT).apply {
                        description = "Current power draw while streaming from your FNB meter"
                        setShowBadge(false)
                        setSound(null, null)
                    },
                )
            }
        }

        private fun buildNotification(context: Context, s: LiveSnapshot): Notification {
            val openApp = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            val builder = Notification.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_bolt)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .setContentIntent(openApp)
                .setContentTitle(liveTitle(s.powerW))
                .setContentText(liveBody(s))
                .setStyle(Notification.BigTextStyle().bigText(liveBody(s)))
                .setCategory(Notification.CATEGORY_SERVICE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
                // Android 16+ Live Updates: promote to the status-bar chip.
                builder.setRequestPromotedOngoing(true)
                val maxW = s.alertHighPowerW.takeIf { it > 0.0 } ?: 240.0
                val style = Notification.ProgressStyle()
                    .setProgress(liveProgress(s.powerW, maxW))
                    .setProgressStartIcon(Icon.createWithResource(context, R.drawable.ic_bolt))
                    .setProgressEndIcon(Icon.createWithResource(context, R.drawable.ic_bolt))
                    .addProgressSegment(Notification.ProgressStyle.Segment(10_000))
                if (s.alertsEnabled) {
                    style.addProgressPoint(Notification.ProgressStyle.Point(10_000))
                }
                builder.setStyle(style)
            }
            return builder.build()
        }
    }
}

/** One readout frame for the live notification. */
data class LiveSnapshot(
    val powerW: Double = 0.0,
    val voltageV: Double = 0.0,
    val currentA: Double = 0.0,
    val temperatureC: Double? = null,
    val energyWh: Double = 0.0,
    val recording: Boolean = false,
    val alertCount: Int = 0,
    val alertHighPowerW: Double = 240.0,
    val alertsEnabled: Boolean = true,
)

/** Chip title: the draw itself, one decimal - finer digits flicker on a live meter. Pure, tested. */
fun liveTitle(powerW: Double): String = String.format(Locale.US, "%.1f W", powerW)

/** Exponential smoothing step for displayed values: [previous] a weighted majority, [next] the new sample. Pure, tested. */
fun emaStep(previous: Double, next: Double, alpha: Double = 0.4): Double =
    previous + (next - previous) * alpha.coerceIn(0.0, 1.0)

/** Shade body: voltage · current · temperature · integrated energy (+ recording/alerts). Pure, tested. */
fun liveBody(s: LiveSnapshot) : String = liveBodyBackend(s = s)

/** Progress 0..10000 of [powerW] toward [maxW] (clamped). Pure, tested. */
fun liveProgress(powerW: Double, maxW: Double) : Int = liveProgressBackend(powerW = powerW, maxW = maxW)

// Backends: the bodies behind the one-line presets above.

fun liveBodyBackend(s: LiveSnapshot) : String {
    val parts = mutableListOf(
        String.format(Locale.US, "%.2f V · %.2f A", s.voltageV, s.currentA),
    )
    s.temperatureC?.let { parts += String.format(Locale.US, "%.0f°C", it) }
    if (s.energyWh > 0.0) parts += String.format(Locale.US, "%.2f Wh", s.energyWh)
    if (s.recording) parts += "Recording"
    if (s.alertCount == 1) parts += "1 alert"
    else if (s.alertCount > 1) parts += "${s.alertCount} alerts"
    return parts.joinToString(" · ")
}

fun liveProgressBackend(powerW: Double, maxW: Double) : Int {
    if (maxW <= 0.0 || powerW <= 0.0) return 0
    return (powerW / maxW * 10_000.0).toInt().coerceIn(0, 10_000)
}
