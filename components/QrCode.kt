package com.lordreset.fnb58.ui.components

import com.lordreset.fnb58.ui.theme.StudioShape

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/*
 * A small, dependency-free QR encoder: byte mode, error correction M,
 * versions 1 to 10 (up to 213 bytes). Tested by decoding its output with ZXing.
 */

/** Per version 1..10 at level M: error-correction bytes per block, then (blocks, data bytes) groups. */
private val QrBlocks = arrayOf(
    intArrayOf(10, 1, 16), intArrayOf(16, 1, 28), intArrayOf(26, 1, 44), intArrayOf(18, 2, 32), intArrayOf(24, 2, 43),
    intArrayOf(16, 4, 27), intArrayOf(18, 4, 31), intArrayOf(22, 2, 38, 2, 39), intArrayOf(22, 3, 36, 2, 37), intArrayOf(26, 4, 43, 1, 44),
)
private val QrAlign = arrayOf(
    intArrayOf(), intArrayOf(6, 18), intArrayOf(6, 22), intArrayOf(6, 26), intArrayOf(6, 30), intArrayOf(6, 34),
    intArrayOf(6, 22, 38), intArrayOf(6, 24, 42), intArrayOf(6, 26, 46), intArrayOf(6, 28, 50),
)

private fun dataBytes(v: Int): Int = QrBlocks[v - 1].let { b -> (1 until b.size step 2).sumOf { b[it] * b[it + 1] } }

private object Gf {
    val exp = IntArray(512)
    val log = IntArray(256)
    init {
        var x = 1
        for (i in 0 until 255) { exp[i] = x; log[x] = i; x = x shl 1; if (x and 0x100 != 0) x = x xor 0x11D }
        for (i in 255 until 512) exp[i] = exp[i - 255]
    }
    fun mul(a: Int, b: Int) = if (a == 0 || b == 0) 0 else exp[log[a] + log[b]]
}

private fun errorBytes(data: IntArray, n: Int) : IntArray = errorBytesBackend(data = data, n = n)

/** The dark modules of a QR code for [text], as rows; null when it does not fit in version 10. */
fun qrMatrix(text: String) : List<BooleanArray>? = qrMatrixBackend(text = text)

/** A scannable code. Always dark on white with its quiet zone, in either theme: scanners need both. */
@Composable
fun QrCode(text: String, label: String, modifier: Modifier = Modifier) = QrCodeBackend(text = text, label = label, modifier = modifier)

// Backends: the bodies behind the one-line presets above.

@Composable
fun QrCodeBackend(text: String, label: String, modifier: Modifier) {
    val m = remember(text) { qrMatrix(text) } ?: return
    Canvas(
        modifier.aspectRatio(1f).clip(RoundedCornerShape(StudioShape.Large)).background(Color.White).padding(Space.Wide)
            .semantics { contentDescription = label },
    ) {
        val s = size.width / m.size
        m.forEachIndexed { r, row -> row.forEachIndexed { c, on -> if (on) drawRect(Art.QrInk, Offset(c * s, r * s), Size(s + 0.5f, s + 0.5f)) } }
    }
}

// Backends: the bodies behind the one-line presets above.

private fun errorBytesBackend(data: IntArray, n: Int) : IntArray {
    var gen = intArrayOf(1)
    for (i in 0 until n) {
        val next = IntArray(gen.size + 1)
        gen.forEachIndexed { k, g -> next[k] = next[k] xor g; next[k + 1] = next[k + 1] xor Gf.mul(g, Gf.exp[i]) }
        gen = next
    }
    val rem = IntArray(n)
    data.forEach { d ->
        val f = d xor rem[0]
        for (i in 0 until n - 1) rem[i] = rem[i + 1]
        rem[n - 1] = 0
        for (i in 0 until n) rem[i] = rem[i] xor Gf.mul(gen[i + 1], f)
    }
    return rem
}

fun qrMatrixBackend(text: String) : List<BooleanArray>? {
    val bytes = text.encodeToByteArray()
    val version = (1..10).firstOrNull { 4 + (if (it < 10) 8 else 16) + bytes.size * 8 <= dataBytes(it) * 8 } ?: return null
    val capacity = dataBytes(version)
    val bits = ArrayList<Boolean>(capacity * 8)
    fun put(v: Int, n: Int) { for (i in n - 1 downTo 0) bits += (v shr i and 1) == 1 }
    put(4, 4)
    put(bytes.size, if (version < 10) 8 else 16)
    bytes.forEach { put(it.toInt() and 0xFF, 8) }
    put(0, minOf(4, capacity * 8 - bits.size))
    while (bits.size % 8 != 0) bits += false
    var pad = 0xEC
    while (bits.size < capacity * 8) { put(pad, 8); pad = pad xor (0xEC xor 0x11) }
    val data = IntArray(capacity) { i -> (0 until 8).fold(0) { a, k -> a shl 1 or if (bits[i * 8 + k]) 1 else 0 } }

    val spec = QrBlocks[version - 1]
    val blocks = ArrayList<IntArray>()
    var at = 0
    for (g in 1 until spec.size step 2) repeat(spec[g]) { blocks += data.copyOfRange(at, at + spec[g + 1]); at += spec[g + 1] }
    val ec = blocks.map { errorBytes(it, spec[0]) }
    val out = ArrayList<Int>()
    for (i in 0 until blocks.maxOf { it.size }) blocks.forEach { if (i < it.size) out += it[i] }
    for (i in 0 until spec[0]) ec.forEach { out += it[i] }

    val n = 17 + 4 * version
    val dark = List(n) { BooleanArray(n) }
    val fixed = List(n) { BooleanArray(n) }
    fun set(r: Int, c: Int, on: Boolean) { if (r in 0 until n && c in 0 until n) { dark[r][c] = on; fixed[r][c] = true } }
    fun finder(r: Int, c: Int) {
        for (y in -1..7) for (x in -1..7) set(r + y, c + x, y in 0..6 && x in 0..6 && (y == 0 || y == 6 || x == 0 || x == 6 || (y in 2..4 && x in 2..4)))
    }
    finder(0, 0); finder(0, n - 7); finder(n - 7, 0)
    val align = QrAlign[version - 1]
    align.forEach { r ->
        align.forEach { c ->
            if (!fixed[r][c]) for (y in -2..2) for (x in -2..2) set(r + y, c + x, maxOf(kotlin.math.abs(x), kotlin.math.abs(y)) != 1)
        }
    }
    for (i in 8 until n - 8) { if (!fixed[6][i]) set(6, i, i % 2 == 0); if (!fixed[i][6]) set(i, 6, i % 2 == 0) }
    fun format(mask: Int) {
        // Level M is 00, so the five data bits are the mask alone.
        var rem = mask
        repeat(10) { rem = rem shl 1 xor (if (rem shr 9 and 1 == 1) 0x537 else 0) }
        val f = (mask shl 10 or rem) xor 0x5412
        fun b(i: Int) = f shr i and 1 == 1
        for (i in 0..5) set(i, 8, b(i))
        set(7, 8, b(6)); set(8, 8, b(7)); set(8, 7, b(8))
        for (i in 9..14) set(8, 14 - i, b(i))
        for (i in 0..7) set(8, n - 1 - i, b(i))
        for (i in 8..14) set(n - 15 + i, 8, b(i))
        set(n - 8, 8, true)
    }
    format(0)
    if (version >= 7) {
        var rem = version
        repeat(12) { rem = rem shl 1 xor (if (rem shr 11 and 1 == 1) 0x1F25 else 0) }
        val v = version shl 12 or rem
        for (i in 0 until 18) { val on = v shr i and 1 == 1; set(i / 3, n - 11 + i % 3, on); set(n - 11 + i % 3, i / 3, on) }
    }
    var bit = 0
    var col = n - 1
    var up = true
    while (col > 0) {
        if (col == 6) col--
        for (k in 0 until n) {
            val r = if (up) n - 1 - k else k
            for (c in intArrayOf(col, col - 1)) if (!fixed[r][c]) {
                dark[r][c] = bit < out.size * 8 && out[bit / 8] shr (7 - bit % 8) and 1 == 1
                bit++
            }
        }
        up = !up
        col -= 2
    }
    fun masks(m: Int, r: Int, c: Int) = when (m) {
        0 -> (r + c) % 2 == 0
        1 -> r % 2 == 0
        2 -> c % 3 == 0
        3 -> (r + c) % 3 == 0
        4 -> (r / 2 + c / 3) % 2 == 0
        5 -> r * c % 2 + r * c % 3 == 0
        6 -> (r * c % 2 + r * c % 3) % 2 == 0
        else -> ((r + c) % 2 + r * c % 3) % 2 == 0
    }
    fun flip(m: Int) { for (r in 0 until n) for (c in 0 until n) if (!fixed[r][c] && masks(m, r, c)) dark[r][c] = !dark[r][c] }
    fun penalty(): Int {
        var p = 0
        for (swap in 0..1) for (a in 0 until n) {
            var run = 1
            for (b in 1 until n) {
                val same = if (swap == 0) dark[a][b] == dark[a][b - 1] else dark[b][a] == dark[b - 1][a]
                if (same) { run++; if (run == 5) p += 3 else if (run > 5) p++ } else run = 1
            }
        }
        for (r in 0 until n - 1) for (c in 0 until n - 1) if (dark[r][c] == dark[r][c + 1] && dark[r][c] == dark[r + 1][c] && dark[r][c] == dark[r + 1][c + 1]) p += 3
        val share = dark.sumOf { row -> row.count { it } } * 100 / (n * n)
        return p + kotlin.math.abs(share - 50) / 5 * 10
    }
    val best = (0..7).minBy { m -> flip(m); format(m); val p = penalty(); flip(m); p }
    flip(best)
    format(best)
    return dark
}
