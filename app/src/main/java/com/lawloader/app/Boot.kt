package com.lawloader.app

import android.content.Context
import android.util.Log
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Startup telemetry.
 *
 * Every boot stage is recorded with a timestamp and a duration, and the record
 * is flushed to disk as it happens rather than at the end. If the process dies
 * mid-boot the file still contains the last stage that was reached, which is
 * the single most useful fact when there is no logcat.
 *
 * This exists because the 5.0.0 build crashed before the first frame and left
 * nothing behind: the engine threw from a static initialiser, the exception
 * escaped every handler, and the only evidence was "the app closed".
 */
object Boot {

    private const val TAG = "LawLoaderBoot"
    private const val FILE_NAME = "boot.log"
    private const val MAX_BYTES = 64 * 1024

    enum class Stage(val label: String) {
        PROCESS_START("process start"),
        PREFS_READY("preferences ready"),
        CRASH_HANDLER("crash handler installed"),
        ENGINE_ATTACH("engine attachBaseContext"),
        ENGINE_CREATE("engine doCreate"),
        ACTIVITY_CREATE("activity created"),
        UI_FIRST_FRAME("ui composed"),
        READY("ready")
    }

    data class Record(
        val stage: Stage,
        val ok: Boolean,
        val millis: Long,
        val detail: String
    )

    private val records = mutableListOf<Record>()
    private val startedAt = System.currentTimeMillis()
    private val timeFmt = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

    @Volatile
    private var logFile: File? = null

    /** Called once, as early as possible, with a directory we can write to. */
    fun attach(context: Context) {
        try {
            logFile = File(context.filesDir, FILE_NAME)
            // Keep the file bounded: a boot log that grows forever is a leak.
            if ((logFile?.length() ?: 0L) > MAX_BYTES) {
                logFile?.delete()
            }
        } catch (t: Throwable) {
            Log.w(TAG, "could not open boot log: ${t.message}")
        }
    }

    /**
     * Runs [block] as a named stage.
     *
     * A failure is recorded and swallowed: one broken subsystem must not take
     * the whole app down. The caller decides what to do with the boolean.
     *
     * Deliberately NOT inline: an inline function cannot touch the private
     * TAG, and the try/catch has to live here rather than at the call site.
     */
    fun stage(stage: Stage, block: () -> Unit): Boolean {
        val t0 = System.currentTimeMillis()
        return try {
            block()
            record(stage, true, System.currentTimeMillis() - t0, "")
            true
        } catch (t: Throwable) {
            // Throwable, not Exception: ExceptionInInitializerError and
            // NoClassDefFoundError are Errors and would otherwise escape.
            record(stage, false, System.currentTimeMillis() - t0, describe(t))
            Log.e(TAG, "stage ${stage.label} failed", t)
            false
        }
    }

    fun record(stage: Stage, ok: Boolean, millis: Long, detail: String) {
        val rec = Record(stage, ok, millis, detail)
        synchronized(records) { records += rec }
        val line = buildString {
            append(timeFmt.format(Date()))
            append("  ")
            append(if (ok) "OK  " else "FAIL")
            append("  ")
            append(stage.label)
            append("  ")
            append(millis)
            append("ms")
            if (detail.isNotEmpty()) {
                append("  ")
                append(detail)
            }
        }
        Log.println(if (ok) Log.INFO else Log.ERROR, TAG, line)
        append(line)
    }

    private fun append(line: String) {
        try {
            logFile?.appendText(line + "\n")
        } catch (t: Throwable) {
            Log.w(TAG, "boot log write failed: ${t.message}")
        }
    }

    fun snapshot(): List<Record> = synchronized(records) { records.toList() }

    fun elapsedMs(): Long = System.currentTimeMillis() - startedAt

    /** True when every stage that ran succeeded. */
    fun healthy(): Boolean = synchronized(records) { records.all { it.ok } }

    fun firstFailure(): Record? = synchronized(records) { records.firstOrNull { !it.ok } }

    fun describe(t: Throwable): String {
        val sw = StringWriter()
        t.printStackTrace(PrintWriter(sw))
        val full = sw.toString()
        // One line for the boot log; the full trace goes to the crash file.
        val head = full.lineSequence().take(3).joinToString(" | ")
        return head.take(300)
    }

    /** Persists a full stack trace next to the boot log. */
    fun persistCrash(context: Context?, t: Throwable) {
        try {
            val dir = context?.filesDir ?: return
            val f = File(dir, "last_crash.txt")
            val sw = StringWriter()
            t.printStackTrace(PrintWriter(sw))
            f.writeText(
                buildString {
                    append("time: ")
                    append(Date().toString())
                    append("\n\n")
                    append("boot stages:\n")
                    snapshot().forEach {
                        append("  ")
                        append(if (it.ok) "OK   " else "FAIL ")
                        append(it.stage.label)
                        append("  ")
                        append(it.millis)
                        append("ms  ")
                        append(it.detail)
                        append("\n")
                    }
                    append("\nstack trace:\n")
                    append(sw.toString())
                }
            )
        } catch (ignored: Throwable) {
            Log.w(TAG, "could not persist crash: ${ignored.message}")
        }
    }
}
