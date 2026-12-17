package com.lordreset.fnb58.protocol

/**
 * Reassembles the RFstar transparent-UART stream into validated frames.
 * Handles frames split across notifications and several frames in one notification.
 */
class FrameDecoder {
    private var buffer = ByteArray(0)
    private var frames = 0
    private var crcErrors = 0
    private var discardedBytes = 0

    val parsedFrames: Int get() = frames
    val checksumErrors: Int get() = crcErrors
    val droppedBytes: Int get() = discardedBytes

    fun reset() {
        buffer = ByteArray(0)
    }

    fun feed(chunk: ByteArray): List<Frame> {
        if (chunk.isEmpty()) return emptyList()
        buffer = if (buffer.isEmpty()) chunk.copyOf() else buffer + chunk
        val out = ArrayList<Frame>()
        var pos = 0
        while (pos < buffer.size) {
            if ((buffer[pos].toInt() and 0xFF) != Fnb58Protocol.SYNC) {
                pos++
                discardedBytes++
                continue
            }
            if (pos + 3 > buffer.size) break
            val type = buffer[pos + 1].toInt() and 0xFF
            val len = buffer[pos + 2].toInt() and 0xFF
            val limit = Fnb58Protocol.maxPayloadByType[type]
            if (limit == null || len > limit) {
                pos++
                discardedBytes++
                continue
            }
            val total = len + 4
            if (pos + total > buffer.size) break
            val expected = Fnb58Protocol.encode(type, buffer.copyOfRange(pos + 3, pos + 3 + len)).last()
            if (buffer[pos + total - 1] != expected) {
                crcErrors++
                pos++
                discardedBytes++
                continue
            }
            out += Frame(type, buffer.copyOfRange(pos + 3, pos + 3 + len))
            frames++
            pos += total
        }
        buffer = if (pos >= buffer.size) ByteArray(0) else buffer.copyOfRange(pos, buffer.size)
        if (buffer.size > MAX_BUFFER) {
            discardedBytes += buffer.size - MAX_BUFFER
            buffer = buffer.copyOfRange(buffer.size - MAX_BUFFER, buffer.size)
        }
        return out
    }

    private companion object {
        const val MAX_BUFFER = 512
    }
}
