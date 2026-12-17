package com.lordreset.fnb58.protocol

import java.util.Locale
import kotlin.math.abs
import kotlin.math.max

/**
 * Wire protocol recovered from the official FNIRSI Android app (com.officialwebsite 1.0)
 * and cross-checked against the community USB/BLE write-ups.
 *
 * Every frame, in both directions, is:
 *   AA | type | length | payload[length] | crc8
 * where crc8 is the low byte of CRC-16/XMODEM over AA..payload.
 */
object Crc16 {
    fun xmodem(data: ByteArray, offset: Int = 0, length: Int = data.size - offset): Int {
        var crc = 0
        for (i in offset until offset + length) {
            crc = crc xor ((data[i].toInt() and 0xFF) shl 8)
            repeat(8) {
                crc = if (crc and 0x8000 != 0) {
                    ((crc shl 1) xor 0x1021) and 0xFFFF
                } else {
                    (crc shl 1) and 0xFFFF
                }
            }
        }
        return crc and 0xFFFF
    }
}

data class Frame(val type: Int, val payload: ByteArray) {
    fun typeHex(): String = "%02X".format(type)
    fun hex(): String = Fnb58Protocol.encode(type, payload).joinToString(" ") { "%02X".format(it) }
    override fun equals(other: Any?): Boolean =
        other is Frame && type == other.type && payload.contentEquals(other.payload)

    override fun hashCode(): Int = 31 * type + payload.contentHashCode()
}

enum class TriggerProtocol(
    val code: Int,
    val label: String,
    val shortLabel: String,
    val fixedVoltagesMv: List<Int>? = null,
    val minMv: Int = 0,
    val maxMv: Int = 0,
    val stepMv: Int = 200,
    /**
     * True when [code] is a verified wire id: QC2/QC3/FCP/AFC from the stock
     * BLE app decompile (0..3 by its radio mapping - AFC there is a stock
     * bug, see AFC below), SCP/AFC ids from the PC tool's combo userData
     * constants (disassembly: QC2=0, QC3=1, FCP=2, SCP=3, AFC=4).
     */
    val bleVerified: Boolean = true,
) {
    QC2(
        code = 0,
        label = "QC 2.0",
        shortLabel = "QC2",
        fixedVoltagesMv = listOf(5000, 9000, 12000, 20000),
    ),
    QC3(
        code = 1,
        label = "QC 3.0",
        shortLabel = "QC3",
        minMv = 3000,
        maxMv = 20000,
        stepMv = 200,
    ),
    FCP(
        code = 2,
        label = "Huawei FCP",
        shortLabel = "FCP",
        fixedVoltagesMv = listOf(5000, 9000, 12000),
    ),
    // PC-tool-verified enum (combo userData constants in UsbMeter.exe
    // disassembly): SCP=3 sits between FCP and AFC. The stock BLE app's
    // AFC radio returns 3 by position - on the shared firmware enum that
    // triggers SCP, not AFC (stock bug or per-transport enum; the state
    // feedback in the wire log arbitrates on real hardware).
    SCP(
        code = 3,
        label = "Huawei SCP",
        shortLabel = "SCP",
        minMv = 3000,
        maxMv = 20000,
        stepMv = 200,
    ),
    AFC(
        code = 4,
        label = "Samsung AFC",
        shortLabel = "AFC",
        fixedVoltagesMv = listOf(5000, 9000, 12000),
    ),
    // Device-supported per the FNB58 manual fast-charge menu, but with no
    // verified wire id anywhere (PC tool has no VOOC/PD trigger path):
    // listed from device identity, not sendable until hardware-verified.
    PD(
        code = -1,
        label = "USB PD",
        shortLabel = "PD",
        fixedVoltagesMv = emptyList(),
        bleVerified = false,
    ),
    VOOC(
        code = -1,
        label = "VOOC / WARP",
        shortLabel = "VOOC",
        minMv = 3000,
        maxMv = 20000,
        stepMv = 200,
        bleVerified = false,
    ),
    SVOOC1(
        code = -1,
        label = "SuperVOOC 1.0",
        shortLabel = "SVOOC 1.0",
        fixedVoltagesMv = listOf(10500),
        bleVerified = false,
    ),
    SVOOC2(
        code = -1,
        label = "SuperVOOC 2.0",
        shortLabel = "SVOOC 2.0",
        fixedVoltagesMv = listOf(10500),
        bleVerified = false,
    );

    val voltagesMv: List<Int>
        get() = fixedVoltagesMv ?: (minMv..maxMv step stepMv).toList()

    val rangeLabel: String
        get() = when {
            fixedVoltagesMv != null && fixedVoltagesMv.isEmpty() -> "charger-defined gears"
            fixedVoltagesMv != null -> fixedVoltagesMv.joinToString(" / ") { "${it / 1000} V" }
            else -> "${minMv / 1000.0}–${maxMv / 1000.0} V · ${stepMv / 1000.0} V steps"
        }

    companion object {
        fun fromCode(code: Int): TriggerProtocol? = entries.firstOrNull { it.code == code }
    }
}

object Fnb58Protocol {
    const val SYNC = 0xAA

    const val CMD_GET_INFO = 0x81
    const val CMD_START_STREAM = 0x82
    const val CMD_POLL = 0x83
    const val CMD_STOP_STREAM = 0x84
    const val CMD_GET_TRIGGER_STATE = 0x85
    const val CMD_TRIGGER = 0x86
    const val CMD_RELEASE_TRIGGER = 0x87
    const val CMD_SELECT_GROUP = 0x88
    const val CMD_CLEAR_GROUP = 0x89
    const val CMD_READ_CAPACITY_TABLE = 0x8A

    const val RX_ACK_1 = 0x01
    const val RX_ACK_2 = 0x02
    const val RX_DEVICE_INFO = 0x03
    const val RX_LIVE_READING = 0x04
    const val RX_RESISTANCE_TEMP = 0x05
    const val RX_DATA_LINES = 0x06
    const val RX_FAST_SAMPLE = 0x07
    const val RX_GROUP_DATA = 0x08
    const val RX_TRIGGER_STATE = 0x09
    const val RX_CAPACITY_RECORD = 0x0A

    val maxPayloadByType = mapOf(
        RX_ACK_1 to 8,
        RX_ACK_2 to 8,
        RX_DEVICE_INFO to 14,
        RX_LIVE_READING to 12,
        RX_RESISTANCE_TEMP to 7,
        RX_DATA_LINES to 6,
        RX_FAST_SAMPLE to 4,
        RX_GROUP_DATA to 17,
        RX_TRIGGER_STATE to 1,
        RX_CAPACITY_RECORD to 9,
    )

    val TRIGGER_STATE_NAMES = listOf(
        "None", "QC 2.0", "QC 3.0", "Huawei FCP", "Huawei SCP", "Samsung AFC",
        "USB PD", "PD 1.0", "VOOC / WARP", "SuperVOOC 1.0", "SuperVOOC 2.0",
    )

    /** D+/D- protocol index table from the official app's Global.sbxyhb. */
    val DP_PROTOCOL_NAMES = listOf(
        "Unknown", "DCP 1.5 A", "QC 2.0 5 V", "QC 2.0 9 V", "QC 2.0 12 V", "QC 2.0 20 V",
        "QC 3.0", "Apple 2.1 A", "Apple 2.4 A", "Samsung 2.0 A", "USB 2.0 Full",
        "USB 2.0 High", "FCP / AFC 9 V", "FCP / AFC 12 V", "Huawei SCP", "PD / MTK",
    )

    fun encode(type: Int, payload: ByteArray = ByteArray(0)): ByteArray {
        require(payload.size <= 255) { "Payload too large" }
        val out = ByteArray(payload.size + 4)
        out[0] = SYNC.toByte()
        out[1] = type.toByte()
        out[2] = payload.size.toByte()
        System.arraycopy(payload, 0, out, 3, payload.size)
        val crc = Crc16.xmodem(out, 0, payload.size + 3)
        out[out.lastIndex] = (crc and 0xFF).toByte()
        return out
    }

    fun getInfo(): ByteArray = encode(CMD_GET_INFO)
    fun startStream(): ByteArray = encode(CMD_START_STREAM)
    fun stopStream(): ByteArray = encode(CMD_STOP_STREAM)
    fun getTriggerState(): ByteArray = encode(CMD_GET_TRIGGER_STATE)

    fun trigger(protocol: TriggerProtocol, voltageMv: Int): ByteArray {
        val mv = voltageMv.coerceIn(0, 0xFFFF)
        return encode(
            CMD_TRIGGER,
            byteArrayOf(
                protocol.code.toByte(),
                (mv and 0xFF).toByte(),
                ((mv shr 8) and 0xFF).toByte(),
            ),
        )
    }

    fun releaseTrigger(): ByteArray = encode(CMD_RELEASE_TRIGGER)

    fun selectGroup(group: Int): ByteArray {
        require(group in 1..255) { "Group out of range: $group" }
        return encode(CMD_SELECT_GROUP, byteArrayOf(group.toByte()))
    }

    fun clearGroup(group: Int): ByteArray {
        require(group in 1..255) { "Group out of range: $group" }
        return encode(CMD_CLEAR_GROUP, byteArrayOf(group.toByte()))
    }

    fun readCapacityTable(): ByteArray = encode(CMD_READ_CAPACITY_TABLE)

    fun commandName(type: Int): String = when (type) {
        CMD_GET_INFO -> "Get device info"
        CMD_START_STREAM -> "Start stream"
        CMD_POLL -> "Poll"
        CMD_STOP_STREAM -> "Stop stream"
        CMD_GET_TRIGGER_STATE -> "Get trigger state"
        CMD_TRIGGER -> "Trigger protocol"
        CMD_RELEASE_TRIGGER -> "Release trigger"
        CMD_SELECT_GROUP -> "Select group"
        CMD_CLEAR_GROUP -> "Clear group"
        CMD_READ_CAPACITY_TABLE -> "Read capacity table"
        else -> "Command 0x%02X".format(type)
    }

    fun triggerStateName(code: Int): String = TRIGGER_STATE_NAMES.getOrElse(code) { "State $code" }

    fun dpProtocolName(index: Int): String = DP_PROTOCOL_NAMES.getOrElse(index) { "Unknown ($index)" }

    fun modelName(modelId: Int): String = when (modelId) {
        9 -> "FNIRSI C1"
        38 -> "FNB38"
        48 -> "FNB48"
        58 -> "FNB58"
        else -> "FNB device ($modelId)"
    }

    fun decode(frame: Frame): List<MeterEvent> {
        val p = frame.payload
        return when (frame.type) {
            RX_ACK_1, RX_ACK_2 -> if (p.isNotEmpty()) listOf(MeterEvent.Ack(p[0].toInt() and 0xFF)) else emptyList()
            RX_DEVICE_INFO -> if (p.size >= 14) listOf(
                MeterEvent.DeviceInfo(
                    modelId = p.u16(0),
                    firmwareRaw = p.u16(2),
                    serial = p.u32(4),
                    runSeconds = p.u32(8),
                    groupCount = p[12].toInt() and 0xFF,
                    activeGroup = p[13].toInt() and 0xFF,
                ),
            ) else emptyList()
            RX_LIVE_READING -> if (p.size >= 12) listOf(
                MeterEvent.LiveReading(
                    voltage = p.u32(0) / 10_000.0,
                    current = p.u32(4) / 10_000.0,
                    power = p.u32(8) / 10_000.0,
                ),
            ) else emptyList()
            RX_RESISTANCE_TEMP -> if (p.size >= 7) {
                val sign = if (p[4].toInt() < 0) -1.0 else 1.0
                listOf(
                    MeterEvent.ResistanceTemperature(
                        resistanceOhm = p.u32(0) / 10_000.0,
                        temperatureC = sign * p.u16(5) / 10.0,
                    ),
                )
            } else emptyList()
            RX_DATA_LINES -> if (p.size >= 6) listOf(
                MeterEvent.DataLines(
                    dPlus = p.u16(0) / 1000.0,
                    dMinus = p.u16(2) / 1000.0,
                    protocolDp = p[4].toInt() and 0xFF,
                    protocolDm = p[5].toInt() and 0xFF,
                ),
            ) else emptyList()
            RX_FAST_SAMPLE -> if (p.size >= 4) {
                val v = p.u16(0) / 1000.0
                val i = p.u16(2) / 1000.0
                listOf(MeterEvent.FastSample(v, i, v * i))
            } else emptyList()
            RX_GROUP_DATA -> if (p.size >= 17) listOf(
                MeterEvent.GroupData(
                    group = p[0].toInt() and 0xFF,
                    wattHours = p.u32(1) / 100_000.0,
                    ampHours = p.u32(5) / 100_000.0,
                    recordSeconds = p.u32(9),
                    onSeconds = p.u32(13),
                ),
            ) else emptyList()
            RX_TRIGGER_STATE -> if (p.isNotEmpty()) listOf(MeterEvent.TriggerState(p[0].toInt() and 0xFF)) else emptyList()
            RX_CAPACITY_RECORD -> if (p.size >= 9) listOf(
                MeterEvent.CapacityRecord(
                    index = p[0].toInt() and 0xFF,
                    rawA = p.u32(1),
                    rawB = p.u32(5),
                ),
            ) else emptyList()
            else -> listOf(MeterEvent.UnknownFrame(frame.type, p))
        }
    }

    fun describe(event: MeterEvent): String = when (event) {
        is MeterEvent.Ack -> "ACK 0x%02X (${commandName(event.command)})".format(event.command)
        is MeterEvent.DeviceInfo -> "${modelName(event.modelId)} · fw ${event.firmwareText} · SN ${event.serialText}"
        is MeterEvent.LiveReading -> "Live %.4f V · %.4f A · %.4f W".format(event.voltage, event.current, event.power)
        is MeterEvent.FastSample -> "Sample %.3f V · %.3f A · %.2f W".format(event.voltage, event.current, event.power)
        is MeterEvent.ResistanceTemperature -> "%.1f °C · %.4f Ω".format(event.temperatureC, event.resistanceOhm)
        is MeterEvent.TemperatureReading -> "%.1f °C".format(event.temperatureC)
        is MeterEvent.DataLines -> "D+ %.3f V · D− %.3f V".format(event.dPlus, event.dMinus)
        is MeterEvent.GroupData -> "Group ${event.group}: %.5f Wh · %.5f Ah".format(event.wattHours, event.ampHours)
        is MeterEvent.TriggerState -> "Trigger state: ${triggerStateName(event.code)}"
        is MeterEvent.CapacityRecord -> "Capacity record ${event.index}: ${event.rawA}, ${event.rawB}"
        is MeterEvent.UnknownFrame -> "Frame 0x%02X (${event.payload.size} bytes)".format(event.type)
    }

    /**
     * Compatibility parser for firmware that streams 33-byte notifications with three int32
     * values at offset 21 (reported by several community clients). Validation is strict so a
     * framed packet or noise is never mistaken for a measurement.
     */
    fun decodeLegacyNotification(chunk: ByteArray): MeterEvent.FastSample? {
        if (chunk.size < 33 || (chunk[0].toInt() and 0xFF) == SYNC) return null
        val vRaw = chunk.leInt(21)
        val iRaw = chunk.leInt(25)
        val pRaw = chunk.leInt(29)
        val v = vRaw / 10_000.0
        val i = iRaw / 10_000.0
        val p = pRaw / 10_000.0
        if (v < 0.0 || v > 150.0) return null
        if (abs(i) > 150.0 || abs(p) > 2000.0) return null
        val expected = v * i
        if (abs(p - expected) > max(1.0, 0.25 * abs(expected))) return null
        return MeterEvent.FastSample(v, i, p)
    }
}

sealed interface MeterEvent {
    data class Ack(val command: Int) : MeterEvent
    data class DeviceInfo(
        val modelId: Int,
        val firmwareRaw: Int,
        val serial: Long,
        val runSeconds: Long,
        val groupCount: Int,
        val activeGroup: Int,
    ) : MeterEvent {
        val modelName: String get() = Fnb58Protocol.modelName(modelId)
        val firmwareText: String get() = String.format(Locale.US, "V%.2f", firmwareRaw / 100.0)
        val serialText: String get() = "%06d".format(serial)
    }
    data class LiveReading(val voltage: Double, val current: Double, val power: Double) : MeterEvent
    data class FastSample(val voltage: Double, val current: Double, val power: Double) : MeterEvent
    data class ResistanceTemperature(val resistanceOhm: Double, val temperatureC: Double) : MeterEvent
    /** Temperature-only update (USB HID samples carry temp without resistance). */
    data class TemperatureReading(val temperatureC: Double) : MeterEvent
    data class DataLines(val dPlus: Double, val dMinus: Double, val protocolDp: Int, val protocolDm: Int) : MeterEvent
    data class GroupData(
        val group: Int,
        val wattHours: Double,
        val ampHours: Double,
        val recordSeconds: Long,
        val onSeconds: Long,
    ) : MeterEvent
    data class TriggerState(val code: Int) : MeterEvent
    data class CapacityRecord(val index: Int, val rawA: Long, val rawB: Long) : MeterEvent
    data class UnknownFrame(val type: Int, val payload: ByteArray) : MeterEvent
}

internal fun ByteArray.u16(offset: Int): Int =
    (this[offset].toInt() and 0xFF) or ((this[offset + 1].toInt() and 0xFF) shl 8)

internal fun ByteArray.u32(offset: Int): Long =
    (this[offset].toLong() and 0xFF) or
        ((this[offset + 1].toLong() and 0xFF) shl 8) or
        ((this[offset + 2].toLong() and 0xFF) shl 16) or
        ((this[offset + 3].toLong() and 0xFF) shl 24)

private fun ByteArray.leInt(offset: Int): Int =
    (this[offset].toInt() and 0xFF) or
        ((this[offset + 1].toInt() and 0xFF) shl 8) or
        ((this[offset + 2].toInt() and 0xFF) shl 16) or
        ((this[offset + 3].toInt() and 0xFF) shl 24)

fun ByteArray.toHexSpaced(): String = joinToString(" ") { "%02X".format(it) }
