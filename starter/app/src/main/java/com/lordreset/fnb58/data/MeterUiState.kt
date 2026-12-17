package com.lordreset.fnb58.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

data class MeterUiState(
    val phase: ConnectionPhase = ConnectionPhase.IDLE,
    val phaseDetail: String? = null,
    val source: Source? = null,
    val deviceName: String = "",
    val deviceAddress: String = "",
    val identity: DeviceIdentity? = null,
    val live: LiveValues = LiveValues(),
    val activeGroup: Int = 1,
    val groupCount: Int = 10,
    val groups: Map<Int, GroupStats> = emptyMap(),
    val refreshingGroups: Boolean = false,
    val refreshProgress: Pair<Int, Int>? = null,
    val recording: ActiveRecording? = null,
    val activeAlerts: Set<AlertKind> = emptySet(),
    val scan: ScanState = ScanState(),
    val capacityRecords: List<Pair<Int, Pair<Long, Long>>> = emptyList(),
)

fun hasBlePermissions(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        ContextCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
    } else {
        ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }
}
