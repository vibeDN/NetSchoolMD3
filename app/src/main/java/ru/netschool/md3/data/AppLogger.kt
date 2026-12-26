package ru.netschool.md3.data

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AppLogger {
    private const val FILE_NAME = "netschool_logs.txt"
    private const val MAX_BYTES = 256 * 1024L
    private val lock = Any()
    private val timeFmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)

    @Volatile
    private var crashHandlerInstalled = false

    fun installCrashHandler(context: Context) {
        if (crashHandlerInstalled) return
        crashHandlerInstalled = true
        val appCtx = context.applicationContext
        val prev = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            log(appCtx, "CRASH", "Thread=${thread.name}: ${throwable.stackTraceToString().take(2000)}")
            prev?.uncaughtException(thread, throwable)
        }
    }

    fun log(context: Context, tag: String, message: String) {
        runCatching {
            val file = File(context.applicationContext.filesDir, FILE_NAME)
            val line = "${timeFmt.format(Date())} [$tag] $message\n"
            synchronized(lock) {
                if (file.exists() && file.length() > MAX_BYTES) {
                    val tail = file.readText().takeLast(128 * 1024)
                    file.writeText("--- rotated ---\n$tail")
                }
                file.appendText(line)
            }
        }
    }

    fun read(context: Context): String = synchronized(lock) {
        val file = File(context.applicationContext.filesDir, FILE_NAME)
        if (!file.exists()) "Логов пока нет" else file.readText()
    }

    fun clear(context: Context) {
        synchronized(lock) {
            val file = File(context.applicationContext.filesDir, FILE_NAME)
            if (file.exists()) file.delete()
        }
    }
}
