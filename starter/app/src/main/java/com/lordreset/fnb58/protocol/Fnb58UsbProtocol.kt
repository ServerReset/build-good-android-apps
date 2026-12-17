package com.lordreset.fnb58.protocol

/**
 * USB HID flavour of the FNB protocol (FNB58 / FNB48 / FNB48S/P / C1 family).
 *
 * Reports are 64 bytes over the HID interface (interface 3 on the FNB58,
 * endpoints 0x03 OUT / 0x83 IN). Layout:
 *   byte 0     AA sync
 *   byte 1     command / response type
 *   byte 2     payload length (commands); response type 0x04 carries samples
 *   bytes 3..62 payload / sample data, zero padded
 *   byte 63    CRC-8 (poly 0x39, init 0x42) over bytes 1..62 only
 *              (sync byte and CRC byte excluded — verified against the
 *              INIT1/INIT2/POLL vectors 0x8E / 0x96 / 0x9E).
 *
 * Response type 0x04: four 15-byte samples starting at byte 2:
 *   +0  voltage  u32 LE / 100000 V
 *   +4  current  u32 LE / 100000 A
 *   +8  D+       u16 LE / 1000 V
 *   +10 D-       u16 LE / 1000 V
 *   +12 unknown
 *   +13 temp     u16 LE / 10 °C
 */
object Fnb58UsbProtocol {
    const val REPORT_SIZE = 64
    const val RESPONSE_SAMPLES = 0x04

    val init1: ByteArray get() = buildReport(Fnb58Protocol.CMD_GET_INFO)
    val init2: ByteArray get() = buildReport(Fnb58Protocol.CMD_START_STREAM)
    val poll: ByteArray get() = buildReport(Fnb58Protocol.CMD_POLL)

    fun crc8Hid(data: ByteArray, offset: Int = 0, length: Int = data.size - offset): Int {
        var crc = 0x42
        for (i in offset until offset + length) {
            crc = crc xor (data[i].toInt() and 0xFF)
            repeat(8) {
                crc = if (crc and 0x80 != 0) ((crc shl 1) xor 0x39) and 0xFF else (crc shl 1) and 0xFF
            }
        }
        return crc and 0xFF
    }

    /** Builds a 64-byte HID report for [type] with [payload] (max 60 bytes). */
    fun buildReport(type: Int, payload: ByteArray = ByteArray(0)): ByteArray {
        require(payload.size <= 60) { "USB payload too large: ${payload.size}" }
        val out = ByteArray(REPORT_SIZE)
        out[0] = Fnb58Protocol.SYNC.toByte()
        out[1] = type.toByte()
        out[2] = payload.size.toByte()
        System.arraycopy(payload, 0, out, 3, payload.size)
        out[REPORT_SIZE - 1] = crc8Hid(out, 1, REPORT_SIZE - 2).toByte()
        return out
    }

    /** Converts a BLE-style `AA type len payload crc` frame into a HID report. */
    fun bleFrameToReport(frame: ByteArray): ByteArray? {
        if (frame.size < 4 || (frame[0].toInt() and 0xFF) != Fnb58Protocol.SYNC) return null
        val type = frame[1].toInt() and 0xFF
        val len = frame[2].toInt() and 0xFF
        if (frame.size < 3 + len) return null
        return buildReport(type, frame.copyOfRange(3, 3 + len))
    }

    fun crcValid(report: ByteArray): Boolean {
        if (report.size != REPORT_SIZE) return false
        return crc8Hid(report, 1, REPORT_SIZE - 2) == (report[REPORT_SIZE - 1].toInt() and 0xFF)
    }

    data class UsbSample(
        val voltage: Double,
        val current: Double,
        val power: Double,
        val dPlus: Double,
        val dMinus: Double,
        val temperatureC: Double,
    )

    /** Parses a response report; returns empty for non-sample or malformed reports. */
    fun parseSamples(report: ByteArray): List<UsbSample> {
        if (report.size < REPORT_SIZE) return emptyList()
        if ((report[0].toInt() and 0xFF) != Fnb58Protocol.SYNC) return emptyList()
        if ((report[1].toInt() and 0xFF) != RESPONSE_SAMPLES) return emptyList()
        if (!crcValid(report)) return emptyList()
        return (0 until 4).map { idx ->
            val off = 2 + idx * 15
            val v = report.u32(off) / 100_000.0
            val i = report.u32(off + 4) / 100_000.0
            UsbSample(
                voltage = v,
                current = i,
                power = v * i,
                dPlus = report.u16(off + 8) / 1000.0,
                dMinus = report.u16(off + 10) / 1000.0,
                temperatureC = report.u16(off + 13) / 10.0,
            )
        }
    }
}
