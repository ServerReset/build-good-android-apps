package com.lordreset.fnb58.data

import com.lordreset.fnb58.protocol.MeterEvent

enum class Source(val label: String) {
    DEMO("Demo"),
    BLE("Bluetooth LE"),
    USB("USB"),
}

enum class ConnectionPhase(val label: String) {
    IDLE("Not connected"),
    SCANNING("Scanning"),
    CONNECTING("Connecting"),
    INITIALIZING("Starting stream"),
    STREAMING("Live"),
    PAUSED("Paused"),
    ERROR("Connection error"),
}

data class DeviceIdentity(
    val modelId: Int,
    val modelName: String,
    val firmware: String,
    val serial: String,
    val runSeconds: Long,
    val groupCount: Int,
)

data class GroupStats(
    val group: Int,
    val wattHours: Double,
    val ampHours: Double,
    val recordSeconds: Long,
    val onSeconds: Long,
)

data class LiveValues(
    val voltage: Double = 0.0,
    val current: Double = 0.0,
    val power: Double = 0.0,
    val dPlus: Double? = null,
    val dMinus: Double? = null,
    val protocolDp: Int? = null,
    val protocolDm: Int? = null,
    val temperatureC: Double? = null,
    val resistanceOhm: Double? = null,
    val activeProtocolCode: Int = 0,
    val lastUpdateMs: Long = 0L,
    val rateHz: Double = 0.0,
)

data class Sample(
    val t: Long,
    val voltage: Double,
    val current: Double,
    val power: Double,
    val dPlus: Double,
    val dMinus: Double,
    val tempC: Double,
    val wh: Double,
    val ah: Double,
    val protocol: Int,
    val group: Int,
)

data class SavedSession(
    val id: Long,
    val startedAt: Long,
    val endedAt: Long,
    val source: Source,
    val deviceName: String,
    val group: Int,
    val samples: List<Sample>,
    val avgV: Double,
    val minV: Double,
    val maxV: Double,
    val avgI: Double,
    val minI: Double,
    val maxI: Double,
    val avgP: Double,
    val minP: Double,
    val maxP: Double,
    val energyWh: Double,
    val capacityAh: Double,
    val maxTempC: Double?,
    val activeSeconds: Double,
) {
    val durationMs: Long get() = (endedAt - startedAt).coerceAtLeast(0L)
}

data class ActiveRecording(
    val startedAt: Long,
    val source: Source,
    val deviceName: String,
    val group: Int,
    val elapsedMs: Long = 0L,
    val energyWh: Double = 0.0,
    val capacityAh: Double = 0.0,
    val avgPower: Double = 0.0,
    val peakPower: Double = 0.0,
    val sampleCount: Int = 0,
)

data class WireEntry(
    val id: Long,
    val timeMs: Long,
    val tx: Boolean,
    val bytesHex: String,
    val label: String,
)

data class LogLine(
    val timeMs: Long,
    val level: String,
    val message: String,
)

data class DiscoveredDevice(
    val address: String,
    val name: String,
    val rssi: Int,
    val isFnb: Boolean,
)

data class ScanState(
    val scanning: Boolean = false,
    val devices: List<DiscoveredDevice> = emptyList(),
    val error: String? = null,
)

enum class AlertKind(val title: String, val detail: String) {
    UNDER_VOLTAGE("Low voltage", "VBUS is below your limit"),
    OVER_VOLTAGE("High voltage", "VBUS is above your limit"),
    OVER_CURRENT("High current", "Current draw is above your limit"),
    OVER_POWER("High power", "Power is above your limit"),
    OVER_TEMP("High temperature", "The meter is running hot"),
    ENERGY_TARGET("Energy target reached", "Recording energy is at your target"),
}

enum class ThemeMode(val label: String) { SYSTEM("System"), LIGHT("Light"), DARK("Dark") }
enum class TempUnit(val label: String, val symbol: String) { CELSIUS("°C", "°C"), FAHRENHEIT("°F", "°F") }

enum class FontChoice(val label: String) { SYSTEM("System font"), ATKINSON("Atkinson Hyperlegible") }

data class AppSettings(
    val lastAddress: String = "",
    val lastName: String = "",
    val autoConnect: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val palette: com.lordreset.fnb58.ui.components.PaletteSource = com.lordreset.fnb58.ui.components.PaletteSource.PHONE,
    /** Hue (0-360) for [com.lordreset.fnb58.ui.components.PaletteSource.CUSTOM]. */
    val customHue: Float = 200f,
    val font: FontChoice = FontChoice.SYSTEM,
    val liquidGlass: Boolean = true,
    // (Glass profile is fixed - BLOO normal; no clarity/ultra/lean settings.)
    val reduceMotion: Boolean = false,
    /** Titles of Settings cards the user has collapsed (BLOO collapsed-sections set). */
    val collapsedCards: Set<String> = emptySet(),
    val tempUnit: TempUnit = TempUnit.CELSIUS,
    val keepScreenOn: Boolean = true,
    val liveActivity: Boolean = true,
    val haptics: Boolean = true,
    val alertSound: Boolean = true,
    val alertsEnabled: Boolean = true,
    val alertLowVoltageV: Float = 4f,
    val alertHighVoltageV: Float = 24f,
    val alertHighCurrentA: Float = 5.0f,
    val alertHighPowerW: Float = 65f,
    val alertHighTempC: Float = 55f,
    val autoRecord: Boolean = true,
    val showWireLog: Boolean = true,
    val showFramePreview: Boolean = true,
    val electricityRatePerKwh: Float = 0.16f,
    /** Recording-energy alert target in Wh; 0 = off. Fires via the normal alert path (master [alertsEnabled] switch applies). */
    val energyTargetWh: Float = 0f,
    val batteryVoltageV: Float = 3.7f,
    val batteryEfficiencyPct: Float = 90f,
) {
    fun tempText(celsius: Double?): String {
        if (celsius == null) return "—"
        val value = if (tempUnit == TempUnit.CELSIUS) celsius else celsius * 9.0 / 5.0 + 32.0
        return "%.1f %s".format(java.util.Locale.US, value, tempUnit.symbol)
    }
}

/** Why reduce-motion is held on other than by the user's own switch (BLOO OverrideReason). */
enum class ReduceMotionOverride {
    /** Battery Saver is on: reduce motion stays on, whatever the switch says. */
    BATTERY_SAVER,

    /** Android's "Remove animations" is on (animator scale 0): the app cannot turn animation back on. */
    SYSTEM_SETTING,
}

/** Reduce-motion as resolved for use: its [value], and the [override] holding it there, or null when the user's choice stands. */
data class ResolvedReduceMotion(val value: Boolean, val override: ReduceMotionOverride? = null) {
    /** True when a system reason holds the switch, so the control is shown but cannot be changed. */
    val locked: Boolean get() = override != null
}

/**
 * Precedence (BLOO `resolveAccessibility`, reduce-motion half): Android's
 * Remove animations first, then Battery Saver, lock reduce motion on
 * (the user's choice is kept for later); otherwise the user's switch.
 */
fun resolveReduceMotion(
    userChoice: Boolean,
    systemReduceMotion: Boolean,
    batterySaver: Boolean,
): ResolvedReduceMotion = when {
    systemReduceMotion -> ResolvedReduceMotion(true, ReduceMotionOverride.SYSTEM_SETTING)
    batterySaver -> ResolvedReduceMotion(true, ReduceMotionOverride.BATTERY_SAVER)
    else -> ResolvedReduceMotion(userChoice)
}

/** Whether an animator duration scale means "Remove animations" is on (BLOO reduceMotionCached test). */
fun systemReduceMotionForScale(animatorDurationScale: Float): Boolean = animatorDurationScale == 0f

/** Toggles [item] in a collapsed-sections set (BLOO setSectionCollapsed): add if absent, remove if present. */
fun Set<String>.toggled(item: String): Set<String> =
    if (item in this) this - item else this + item

/** Phone-side integrated draw since the stream started (any transport: BLE, USB, demo). */
data class DrawStats(
    val totalWh: Double = 0.0,
    val totalAh: Double = 0.0,
    val avgPowerW: Double = 0.0,
    val peakPowerW: Double = 0.0,
    val elapsedMs: Long = 0L,
    val sampleCount: Int = 0,
) {
    /** Estimated electricity cost of [totalWh] at [ratePerKwh] dollars per kWh. */
    fun costUsd(ratePerKwh: Float): Double = totalWh / 1000.0 * ratePerKwh.toDouble()
}

fun formatUsd(amount: Double): String = when {
    amount < 0.00005 -> String.format(java.util.Locale.US, "$%.6f", amount)
    amount < 0.01 -> String.format(java.util.Locale.US, "$%.4f", amount)
    else -> String.format(java.util.Locale.US, "$%.2f", amount)
}

/** What a transient message is telling the user: drives toast colour, icon and linger (BLOO ToastKind). */
enum class ToastKind { ERROR, INFO, SUCCESS }

/** One transient message from the repository to the toast layer. */
data class ToastMessage(val text: String, val kind: ToastKind = ToastKind.INFO)

sealed interface ConnectionEvent {
    data class Phase(val phase: ConnectionPhase, val detail: String? = null) : ConnectionEvent
    data class DeviceInfo(val info: MeterEvent.DeviceInfo) : ConnectionEvent
    data class FrameReceived(
        val event: MeterEvent,
        val frame: com.lordreset.fnb58.protocol.Frame? = null,
    ) : ConnectionEvent
    data class Error(val message: String) : ConnectionEvent
    data class Disconnected(val reason: String? = null) : ConnectionEvent
}
