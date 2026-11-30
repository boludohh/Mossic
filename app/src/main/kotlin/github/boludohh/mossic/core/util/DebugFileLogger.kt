package github.boludohh.mossic.core.util

import android.content.Context
import android.os.Build
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Temporary debug logger that mirrors trace lines into a plain text file
 * inside the app-specific external directory, so the trace can be read with
 * a file manager while the app is running.
 *
 * ## Why a file
 * A logcat capture depends on the reader app, its filters and on the build
 * not stripping log calls. A file write depends on none of that, which makes
 * it a reliable channel for on-device diagnostics.
 *
 * ## Location
 * `getExternalFilesDir("logs")`, i.e.
 * `/storage/emulated/0/Android/data/<applicationId>/files/logs/`.
 * No storage permission is required for this app-specific directory.
 *
 * ## Behavior
 * - [init] resolves the directory and appends an app-start marker carrying
 *   [INSTRUMENTATION_VERSION]. The marker proves that the installed APK
 *   contains this instrumentation, which versionName/versionCode cannot do
 *   because they are static.
 * - [log] enqueues one line. All I/O happens on a single background thread,
 *   never on the caller thread.
 * - Each line is appended with open-write-close so the file is always
 *   complete and readable from outside the process.
 * - Files rotate at [MAX_FILE_BYTES], keeping one `.old` backup.
 * - I/O failures are swallowed: diagnostics must never break playback.
 *
 * This object holds no playback state and is not part of the playback
 * pipeline. Remove it together with the temporary instrumentation once the
 * position bug is verified fixed.
 */
// TODO(position-fix): remove temporary debug file logging.
object DebugFileLogger {

    /** Tag used only to report logger problems to logcat. */
    private const val TAG = "DebugFileLogger"

    /**
     * Fingerprint of the current instrumentation delivery. Written in the
     * app-start marker and in the adapter/controller init and connection
     * lines so a trace can prove which build produced it.
     */
    const val INSTRUMENTATION_VERSION = "pos-debug-3"

    /** Trace file receiving the interleaved adapter and controller lines. */
    const val POSITION_TRACE_FILE = "position_trace.txt"

    /** Rotate a trace file once it grows beyond this size (~2 MB). */
    private const val MAX_FILE_BYTES = 2L * 1024L * 1024L

    /** Subdirectory of the app-specific external files directory. */
    private const val LOGS_DIR_NAME = "logs"

    @Volatile
    private var logsDir: File? = null

    @Volatile
    private var writer: ExecutorService? = null

    /** Confined to the single writer thread (assigned before the first task). */
    private var timestampFormat: SimpleDateFormat? = null

    /** Confined to the single writer thread. */
    private var failureReported: Boolean = false

    /**
     * Resolves the log directory and appends an app-start marker. Called once
     * from the Application; calling it again does nothing.
     */
    fun init(context: Context) {
        if (writer != null) return

        val dir = try {
            context.getExternalFilesDir(LOGS_DIR_NAME)
        } catch (t: Throwable) {
            Log.e(TAG, "getExternalFilesDir failed", t)
            null
        }
        if (dir == null) {
            Log.e(TAG, "External files dir unavailable; file logging disabled")
            return
        }
        if (!dir.exists() && !dir.mkdirs()) {
            Log.e(TAG, "Cannot create log directory: ${dir.absolutePath}")
            return
        }

        logsDir = dir
        timestampFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)
        val executor = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "mossic-file-logger").apply { isDaemon = true }
        }
        writer = executor

        executor.execute {
            appendLine(
                POSITION_TRACE_FILE,
                "=== app start === fingerprint=$INSTRUMENTATION_VERSION " +
                    "device=${Build.MANUFACTURER} ${Build.MODEL} " +
                    "android=${Build.VERSION.RELEASE} sdk=${Build.VERSION.SDK_INT} " +
                    "dir=${dir.absolutePath}"
            )
        }
        Log.i(TAG, "File logging at ${dir.absolutePath}")
    }

    /**
     * Appends one line to [fileName] on the writer thread. Returns
     * immediately and never performs I/O on the caller thread. Does nothing
     * when [init] has not run or the directory is unavailable.
     */
    fun log(fileName: String, message: String) {
        val executor = writer ?: return
        executor.execute { appendLine(fileName, message) }
    }

    /** Writer thread only: rotates if needed and appends one timestamped line. */
    private fun appendLine(fileName: String, message: String) {
        val dir = logsDir ?: return
        try {
            val file = File(dir, fileName)
            if (file.length() > MAX_FILE_BYTES) {
                val backup = File(dir, "$fileName.old")
                backup.delete()
                if (!file.renameTo(backup)) file.delete()
            }
            val stamp = timestampFormat?.format(Date()) ?: ""
            file.appendText("$stamp $message\n")
            failureReported = false
        } catch (t: Throwable) {
            // Diagnostics must never break playback. Report the first
            // failure only; the trace file is the primary channel anyway.
            if (!failureReported) {
                failureReported = true
                Log.w(TAG, "Cannot write $fileName: ${t.message}")
            }
        }
    }
}