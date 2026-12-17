package com.lordreset.fnb58.data

/** A known FNIRSI FNB-family USB identity (normal mode, not DFU flashing mode). */
data class FnbUsbId(val vendorId: Int, val productId: Int) {
    override fun toString(): String = "%04X:%04X".format(vendorId, productId)
}

/**
 * Generic registry for the FNB brand meters Studio can talk to.
 *
 * Verified USB identities (FNIRSI UsbMeter / community loggers):
 *  - FNB58:      2E3C:5558 (older hardware also reports 2E3C:5555)
 *  - FNB48P/S:   2E3C:0049 (P and S share this PID)
 *  - FNB48:      0483:003A
 *  - FNIRSI C1:  0483:003B (FNAC-28 reports the same PID)
 * FNB38 has no published USB PID; it is matched over BLE by name / model id.
 * FNB-C2 (2026, USB-C/PD3.1, HID PC port) likewise has no published VID:PID or
 * confirmed BLE HID scaling yet — it is catalogued for name recognition only
 * (modelId sentinel -1 = unknown) until hardware/protocol evidence exists;
 * never invent a PID for it.
 * Every model that does Bluetooth exposes the same RFstar UART (`ffe4`/`ffe9`)
 * and the same `AA` framed protocol, and every model above speaks the same
 * 64-byte USB HID measurement protocol — hence one stack for the whole family.
 */
enum class FnbModel(
    val modelId: Int,
    val displayName: String,
    val usbIds: List<FnbUsbId>,
    val bleNamePrefixes: List<String>,
    /** Energy-group count used only for USB synthetic info (BLE meters report the real count in 0x03). */
    val defaultGroupCount: Int = 10,
    /** Trigger protocols this meter's fast-charge menu supports (manual-derived), shown in Lab from identity. */
    val deviceTriggerProtocols: List<com.lordreset.fnb58.protocol.TriggerProtocol> =
        listOf(
            com.lordreset.fnb58.protocol.TriggerProtocol.QC2,
            com.lordreset.fnb58.protocol.TriggerProtocol.QC3,
            com.lordreset.fnb58.protocol.TriggerProtocol.FCP,
            com.lordreset.fnb58.protocol.TriggerProtocol.SCP,
            com.lordreset.fnb58.protocol.TriggerProtocol.AFC,
        ),
) {
    FNB58(
        modelId = 58,
        displayName = "FNB58",
        usbIds = listOf(FnbUsbId(0x2E3C, 0x5558), FnbUsbId(0x2E3C, 0x5555)),
        bleNamePrefixes = listOf("FNB58"),
        // Manual fast-charge menu: PD, QC2, QC3, FCP, SCP, AFC, VOOC/WARP, SVOOC 1.0/2.0.
        deviceTriggerProtocols = listOf(
            com.lordreset.fnb58.protocol.TriggerProtocol.QC2,
            com.lordreset.fnb58.protocol.TriggerProtocol.QC3,
            com.lordreset.fnb58.protocol.TriggerProtocol.FCP,
            com.lordreset.fnb58.protocol.TriggerProtocol.SCP,
            com.lordreset.fnb58.protocol.TriggerProtocol.AFC,
            com.lordreset.fnb58.protocol.TriggerProtocol.PD,
            com.lordreset.fnb58.protocol.TriggerProtocol.VOOC,
            com.lordreset.fnb58.protocol.TriggerProtocol.SVOOC1,
            com.lordreset.fnb58.protocol.TriggerProtocol.SVOOC2,
        ),
    ),
    FNB48PS(
        modelId = 48,
        displayName = "FNB48P/S",
        usbIds = listOf(FnbUsbId(0x2E3C, 0x0049)),
        bleNamePrefixes = listOf("FNB48P", "FNB48S", "FNB48"),
    ),
    FNB48(
        modelId = 48,
        displayName = "FNB48",
        usbIds = listOf(FnbUsbId(0x0483, 0x003A)),
        bleNamePrefixes = listOf("FNB48"),
    ),
    FNB38(
        modelId = 38,
        displayName = "FNB38",
        usbIds = emptyList(),
        bleNamePrefixes = listOf("FNB38"),
    ),
    FNBC2(
        modelId = -1,
        displayName = "FNB-C2",
        usbIds = emptyList(),
        bleNamePrefixes = listOf("FNB-C2", "FNIRSI-C2", "FNB C2"),
    ),
    C1(
        modelId = 9,
        displayName = "FNIRSI C1",
        usbIds = listOf(FnbUsbId(0x0483, 0x003B)),
        bleNamePrefixes = listOf("FNAC", "FNIRSI-C1", "FNIRSI C1"),
        // FNAC-28 (same 0483:003B identity) is specified with 5 groups; the
        // original C1 count is unverified, so this only seeds USB synthetic info.
        defaultGroupCount = 5,
    );

    companion object {
        fun forUsb(vendorId: Int, productId: Int): FnbModel? =
            entries.firstOrNull { model -> model.usbIds.any { it.vendorId == vendorId && it.productId == productId } }

        fun forModelId(modelId: Int): FnbModel? =
            if (modelId < 0) null else entries.firstOrNull { it.modelId == modelId }

        /**
         * Name-based model match for USB descriptors (product/manufacturer
         * strings). Used only when VID/PID misses — e.g. FNB38/FNB-C2 whose
         * PIDs are unpublished. Longest contained prefix wins.
         */
        fun forUsbName(productName: String?, manufacturerName: String?): FnbModel? {
            val haystack = listOfNotNull(productName, manufacturerName).joinToString(" ").uppercase()
            if (haystack.isBlank()) return null
            return entries
                .flatMap { model -> model.bleNamePrefixes.map { model to it } }
                .filter { (_, prefix) -> haystack.contains(prefix.uppercase()) }
                .maxByOrNull { (_, prefix) -> prefix.length }
                ?.first
        }

        /** True for any descriptor that looks FNIRSI-FNB, even an uncatalogued variant. */
        fun isGenericFnbUsbName(productName: String?, manufacturerName: String?): Boolean {
            val haystack = listOfNotNull(productName, manufacturerName).joinToString(" ").uppercase()
            return haystack.contains("FNB") && haystack.contains("FNIRSI") ||
                haystack.contains("FNIRSI") && haystack.contains("FNAC")
        }

        /** Longest-prefix BLE name match, so FNB48P wins over FNB48. */
        fun forBleName(name: String?): FnbModel? {
            if (name.isNullOrBlank()) return null
            val upper = name.uppercase()
            return entries
                .flatMap { model -> model.bleNamePrefixes.map { model to it } }
                .filter { (_, prefix) -> upper.startsWith(prefix.uppercase()) }
                .maxByOrNull { (_, prefix) -> prefix.length }
                ?.first
        }

        val allUsbIds: List<FnbUsbId> get() = entries.flatMap { it.usbIds }
    }
}
