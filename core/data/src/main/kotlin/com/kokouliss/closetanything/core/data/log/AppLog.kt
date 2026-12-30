package com.kokouliss.closetanything.core.data.log

import android.content.Context
import android.os.Build
import android.util.Log
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Everything the app did and every error, appended to a text file on the phone, so that whoever
 * tests the app can send it back when something went wrong. Each line also goes to logcat.
 *
 * The file is `Android/data/<app id>/files/logs/closet-anything.log` on the phone's storage: open
 * it over USB, or share it from Settings > Logs. Past [MAX_BYTES] it becomes
 * `closet-anything.previous.log` and a new one starts, so the folder never holds more than two.
 *
 * Never pass a key, a token, an email or a password. [redact] cleans a URL.
 */
object AppLog {
    private const val FILE = "closet-anything.log"
    private const val PREVIOUS = "closet-anything.previous.log"
    private const val MAX_BYTES = 2L * 1024 * 1024

    private val timeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.ROOT)

    /** One thread writes, in order, so no screen ever waits for the disk. */
    private val writer = Executors.newSingleThreadExecutor()
    private val lock = Any()

    @Volatile
    private var dir: File? = null

    /** The current log file, or null before [init]. */
    val file: File?
        get() = dir?.let { File(it, FILE) }

    /** Starts the log and records crashes. Once, from Application.onCreate. */
    fun init(context: Context) {
        start(context.getExternalFilesDir("logs") ?: File(context.filesDir, "logs"))
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, e ->
            // Through the writer, so the lines queued before the crash land first. The process is
            // about to die, so after two seconds the line is written directly instead.
            val crash = line('E', "Crash", "Uncaught exception on thread ${thread.name}", e)
            try {
                writer.submit { append(crash) }.get(2, TimeUnit.SECONDS)
            } catch (waited: Exception) {
                append(crash)
            }
            previous?.uncaughtException(thread, e)
        }
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        i(
            "App",
            "Started ${info.versionName} (build ${info.longVersionCode}) on Android ${Build.VERSION.RELEASE} " +
                "(API ${Build.VERSION.SDK_INT}), ${Build.MANUFACTURER} ${Build.MODEL}",
        )
    }

    fun d(tag: String, message: String) = log('D', tag, message, null)
    fun i(tag: String, message: String) = log('I', tag, message, null)
    fun w(tag: String, message: String, e: Throwable? = null) = log('W', tag, message, e)
    fun e(tag: String, message: String, e: Throwable? = null) = log('E', tag, message, e)

    /** The end of the log, at most [maxChars] and whole lines, for the Logs screen. */
    fun tail(maxChars: Int = 60_000): String = synchronized(lock) {
        val text = file?.takeIf { it.exists() }?.readText() ?: return ""
        if (text.length <= maxChars) text else text.takeLast(maxChars).substringAfter('\n')
    }

    /** Deletes both files. The next line starts a new one. */
    fun clear() {
        synchronized(lock) {
            file?.delete()
            dir?.let { File(it, PREVIOUS).delete() }
        }
    }

    /** Hides the value of a key or token in a URL's query, so the URL can be logged. */
    fun redact(url: String): String =
        url.replace(Regex("([?&])(api_key|key|token)=[^&]*", RegexOption.IGNORE_CASE), "$1$2=***")

    /** The folder to write in. [init] picks it; tests pass a temporary one. */
    internal fun start(folder: File) {
        dir = folder.apply { mkdirs() }
    }

    /** Writes one line now, on this thread. */
    internal fun write(level: Char, tag: String, message: String, e: Throwable?) = append(line(level, tag, message, e))

    private fun log(level: Char, tag: String, message: String, e: Throwable?) {
        val priority = when (level) {
            'D' -> Log.DEBUG
            'I' -> Log.INFO
            'W' -> Log.WARN
            else -> Log.ERROR
        }
        Log.println(priority, "ClosetAnything$tag", if (e == null) message else "$message\n${e.stackTraceToString()}")
        val text = line(level, tag, message, e)
        writer.execute { append(text) }
    }

    private fun line(level: Char, tag: String, message: String, e: Throwable?): String {
        val time = synchronized(timeFormat) { timeFormat.format(Date()) }
        val trace = if (e == null) "" else "\n" + e.stackTraceToString().trimEnd()
        return "$time $level/$tag: $message$trace\n"
    }

    private fun append(text: String) {
        synchronized(lock) {
            val f = file ?: return
            if (f.length() > MAX_BYTES) f.renameTo(File(f.parentFile, PREVIOUS))
            try {
                f.appendText(text)
            } catch (e: IOException) {
                Log.w("ClosetAnythingLog", "Could not write the log", e)
            }
        }
    }
}
