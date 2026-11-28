package com.lawloader.app.data

import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CopyOnWriteArrayList

/**
 * In-memory ring buffer that backs the Logs screen.
 *
 * The previous build wrote a single unbounded text file to external storage and
 * never rotated it. This keeps a bounded window in memory and mirrors to logcat,
 * so the Logs screen shows real events rather than placeholder text.
 */
object AppLog {

    private const val MAX_ENTRIES = 500
    private const val TAG = "LawLoader"

    private val entries = CopyOnWriteArrayList<LogEntry>()
    private val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.US)

    fun info(tag: String, message: String) = add(LogLevel.INFO, tag, message)
    fun warn(tag: String, message: String) = add(LogLevel.WARN, tag, message)
    fun error(tag: String, message: String) = add(LogLevel.ERROR, tag, message)

    private fun add(level: LogLevel, tag: String, message: String) {
        when (level) {
            LogLevel.INFO -> Log.i(TAG, "[$tag] $message")
            LogLevel.WARN -> Log.w(TAG, "[$tag] $message")
            LogLevel.ERROR -> Log.e(TAG, "[$tag] $message")
        }
        entries.add(LogEntry(System.currentTimeMillis(), level, tag, message))
        while (entries.size > MAX_ENTRIES) {
            entries.removeAt(0)
        }
    }

    fun snapshot(): List<LogEntry> = entries.toList()

    fun clear() = entries.clear()

    fun formatTime(entry: LogEntry): String = timeFmt.format(Date(entry.timestamp))
}
