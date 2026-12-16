package com.lordreset.fnb58.data

/** A BLE MAC address (six hex pairs). Redacted from exports: a shared log must not leak device addresses. */
private val BLE_ADDRESS = Regex("""\b(?:[0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}\b""")

private val METER_SERIAL = Regex("""\bSN \d+\b""")

/**
 * Strip device identifiers from an export: BLE MAC addresses and meter
 * serials in identity lines (the header already omits the serial; body
 * lines like "Device: FNB58 ... SN 582417" carry it). Pure; unit-tested.
 */
fun redactDiagnosticsText(text: String): String =
    METER_SERIAL.replace(BLE_ADDRESS.replace(text, "<ble-address>"), "SN <serial>")

/**
 * Header for a diagnostics export (BLOO LogReport shape): build, device,
 * connected meter (model + firmware only — never the serial), generation
 * time. [meterLine] is null when no meter identity is known.
 */
fun diagnosticsHeader(
    appVersionName: String,
    appVersionCode: Int,
    debugBuild: Boolean,
    deviceManufacturer: String,
    deviceModel: String,
    androidRelease: String,
    androidApi: Int,
    meterLine: String?,
    generatedAt: String,
): String = buildString {
    appendLine("FNB Studio diagnostics")
    appendLine("App: v$appVersionName ($appVersionCode, ${if (debugBuild) "debug" else "release"})")
    appendLine("Device: $deviceManufacturer $deviceModel, Android $androidRelease (API $androidApi)")
    if (!meterLine.isNullOrBlank()) appendLine("Meter: $meterLine")
    appendLine("Generated: $generatedAt")
    appendLine("---")
}
