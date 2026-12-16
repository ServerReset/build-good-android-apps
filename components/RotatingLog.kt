package com.lordreset.fnb58.data

import android.content.Context
import java.io.File
import java.io.FileWriter
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Append-only diagnostics log in the app's private files (BLOO RotatingLog,
 * condensed): survives process death, rotates once past [maxBytes] keeping
 * one previous generation, appends are quiet on failure — a log must never
 * break the app. Lines are written on one background thread, in order, a
 * batch at a time: an append only queues the line (a caller-side open/write/
 * close per line blocked the main thread ~200 ms in BLOO's Pixel evidence).
 * [readAll] flushes the queue first, so an export is complete. The
 * file-taking constructor exists for unit tests.
 */
class RotatingLog(private val maxBytes: Long = DEFAULT_MAX_BYTES) {
    @Volatile private var file: File? = null
    private val pending = ConcurrentLinkedQueue<String>()
    private val drainQueued = AtomicBoolean(false)

    constructor(dir: File, fileName: String, maxBytes: Long = DEFAULT_MAX_BYTES) : this(maxBytes) {
        file = File(dir, fileName)
    }

    fun init(context: Context) {
        file = File(File(context.filesDir, "diagnostics").apply { mkdirs() }, "fnb-studio.log")
    }

    fun append(line: String) {
        if (file == null) return
        pending.add(line)
        if (drainQueued.compareAndSet(false, true)) {
            writer.execute {
                drainQueued.set(false)
                drain()
            }
        }
    }

    /** Writes every queued line in one go (on [writer], or under [readAll]'s wait). */
    @Synchronized
    private fun drain() {
        val f = file ?: return
        if (pending.isEmpty()) return
        runCatching {
            if (f.exists() && f.length() > maxBytes) {
                val old = File(f.parentFile, f.name + ".1")
                old.delete()
                f.renameTo(old)
            }
            FileWriter(f, true).buffered().use { out ->
                while (true) {
                    val line = pending.poll() ?: break
                    out.append(line).append('\n')
                }
            }
        }
    }

    /** Every line still kept, oldest first: the previous generation, then the current one. */
    fun readAll(): String {
        runCatching { writer.submit { drain() }.get(2, TimeUnit.SECONDS) }
        return synchronized(this) {
            val f = file ?: return ""
            val old = File(f.parentFile, f.name + ".1")
            buildString {
                if (old.exists()) append(runCatching { old.readText() }.getOrDefault(""))
                if (f.exists()) append(runCatching { f.readText() }.getOrDefault(""))
            }
        }
    }

    companion object {
        const val DEFAULT_MAX_BYTES = 1024L * 1024L

        /** One quiet background thread for every log's writes. */
        private val writer = Executors.newSingleThreadExecutor { r ->
            Thread(r, "fnb-log-writer").apply {
                isDaemon = true
                priority = Thread.MIN_PRIORITY + 1
            }
        }
    }
}
