package com.bandicam.android.rec

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.bandicam.android.Prefs
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** ساخت نام و مسیر فایل، دقیقاً به سبک Bandicam */
object Storage {

    private fun isQ() = Build.VERSION.SDK_INT >= 29

    /** نام فایل: bandicam 2026-01-05 14-32-10.mp4 */
    fun nextName(prefix: String, ext: String): String {
        val p = if (prefix.isBlank()) "bandicam" else prefix
        return when (Prefs.fileNameSuffix) {
            1 -> {
                // شمارهٔ ترتیبی: در پوشهٔ هدف بزرگ‌ترین عدد را پیدا می‌کنیم
                val base = "${p}_"
                "$base${(countExisting(p) + 1).toString().padStart(3, '0')}.$ext"
            }
            else -> "$p ${SimpleDateFormat("yyyy-MM-dd HH-mm-ss", Locale.US).format(Date())}.$ext"
        }
    }

    private fun countExisting(prefix: String): Int {
        val dir = publicDir("video") ?: return 0
        return dir.listFiles()?.count { it.name.startsWith("${prefix}_") } ?: 0
    }

    /** پوشهٔ عمومی: Movies/Bandicam، Music/Bandicam، Pictures/Bandicam */
    fun publicDir(kind: String): File? {
        val custom = Prefs.saveFolder
        if (custom.isNotBlank()) {
            val f = File(custom)
            if (f.exists() || f.mkdirs()) return f
        }
        val base = when (kind) {
            "audio" -> Environment.DIRECTORY_MUSIC
            "image" -> Environment.DIRECTORY_PICTURES
            else -> Environment.DIRECTORY_MOVIES
        }
        val dir = File(Environment.getExternalStoragePublicDirectory(base), "Bandicam")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun relativePath(kind: String): String {
        val base = when (kind) {
            "audio" -> Environment.DIRECTORY_MUSIC
            "image" -> Environment.DIRECTORY_PICTURES
            else -> Environment.DIRECTORY_MOVIES
        }
        val sub = when (Prefs.subfolderMode) {
            2 -> SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            1 -> when (kind) {
                "audio" -> "Audios"
                "image" -> "Images"
                else -> "Videos"
            }
            else -> ""
        }
        return if (sub.isEmpty()) "$base/Bandicam" else "$base/Bandicam/$sub"
    }

    /** ساخت فایل خروجی و برگرداندن Uri + نام نمایشی */
    fun createMedia(context: Context, kind: String, ext: String, mime: String): Pair<Uri, String> {
        val name = nextName(Prefs.fileNamePrefix, ext)
        if (isQ() && Prefs.saveFolder.isBlank()) {
            val collection = when (kind) {
                "audio" -> MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                "image" -> MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                else -> MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            }
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                put(MediaStore.MediaColumns.MIME_TYPE, mime)
                put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath(kind))
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val uri = context.contentResolver.insert(collection, values)!!
            return uri to name
        }
        val dir = publicDir(kind) ?: throw IllegalStateException("پوشهٔ ذخیره در دسترس نیست")
        val f = File(dir, name)
        return Uri.fromFile(f) to f.absolutePath
    }

    fun finalizeMedia(context: Context, uri: Uri) {
        if (!isQ() || uri.scheme != "content") return
        runCatching {
            context.contentResolver.update(uri, ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }, null, null)
        }
    }

    fun sizeText(bytes: Long): String = when {
        bytes >= 1024L * 1024 * 1024 -> String.format(Locale.US, "%.2f GB", bytes / 1073741824.0)
        bytes >= 1024L * 1024 -> String.format(Locale.US, "%.1f MB", bytes / 1048576.0)
        bytes >= 1024 -> String.format(Locale.US, "%.0f KB", bytes / 1024.0)
        else -> "$bytes B"
    }

    fun timeText(ms: Long): String {
        val t = ms / 1000
        return String.format(Locale.US, "%02d:%02d:%02d", t / 3600, (t % 3600) / 60, t % 60)
    }
}
