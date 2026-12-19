// Shared component from the build-android-material3 skill (ServerReset/build-good-android-apps).
// Vendor-copy into your app: change the package line and the marked constants.

package com.example.m3e.components

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

/**
 * Per-server notification channels: one channel per (kind, server), so each
 * server's notifications can be silenced independently in system settings and
 * read as "<server> • <kind>" in the channel list. The base kind channels
 * (created by your ensure()) remain the fallback when the server is unknown.
 *
 * Live Updates pairing: post promoted ongoing notifications
 * (setRequestPromotedOngoing(true), API 36+) with a ProgressStyle on a
 * silent IMPORTANCE_DEFAULT channel, request POST_NOTIFICATIONS at first
 * stream start, and verify the posted record via dumpsys — see
 * LiveUpdates.kt for the foreground-service form.
 */
object PerServerChannels {

    /** Channel id for [base] notifications from one server: "<base>:<sanitized server id>". */
    fun channelId(base: String, serverID: String): String =
        base + ":" + serverID.replace(Regex("[^A-Za-z0-9_-]"), "_")

    /**
     * Creates (idempotently) and returns the per-server channel id for [base].
     * Importance is set at creation only, per Android rules; the name updates
     * when the server is renamed. Falls back to [base] without a manager.
     */
    fun ensure(
        context: Context,
        base: String,
        serverID: String,
        serverName: String,
        kindLabel: String,
        importance: Int,
    ): String {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return base
        val id = channelId(base, serverID)
        manager.createNotificationChannel(NotificationChannel(id, "$serverName • $kindLabel", importance))
        return id
    }
}
