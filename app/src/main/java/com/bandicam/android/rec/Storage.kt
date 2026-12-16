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

/** ساخت نام فایل به سبک Bandicam: bandicam 2026-01-05 14-32-10-123 */
object Storage {

    private val stamp: String
        get() = SimpleDateFormat("yyyy-MM-dd HH-mm-ss-SSS", Locale.US).format(Date())

    fun baseName(prefix: String): String = "$prefix $stamp"

    private fun isQ() = Build.VERSION.SDK_INT >= 29

    /** پوشهٔ ذخیره: انتخاب کاربر، وگرنه Movies/Bandicam */
    fun targetDir(context: Context, kind: String): File? {
        val custom = Prefs.saveFolder
        if (custom.isNotBlank()) {
            val f = File(custom)
            if (f.exists() || f.mkdirs()) return f
        }
        val dir = File(Environment.getExternalStoragePublicDirectory(
            if (kind == "audio") Environment.DIRECTORY_MUSIC else Environment.DIRECTORY_MOVIES
        ), "Bandicam")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    /**
     * فایل خروجی را می‌سازد و Uri آن را برمی‌گرداند.
     * روی اندروید ۱۰+ از MediaStore استفاده می‌شود تا بدون اجازهٔ حافظه هم کار کند.
     */
    fun createMedia(context: Context, kind: String, prefix: String, ext: String, mime: String): Pair<Uri, String> {
        val name = "${baseName(prefix)}.$ext"
        val custom = Prefs.saveFolder
        if (isQ() && custom.isBlank()) {
            val collection = when (kind) {
                "audio" -> MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                "image" -> MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                else -> MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            }
            val rel = when (kind) {
                "audio" -> "${Environment.DIRECTORY_MUSIC}/Bandicam"
                "image" -> "${Environment.DIRECTORY_PICTURES}/Bandicam"
                else -> "${Environment.DIRECTORY_MOVIES}/Bandicam"
            }
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                put(MediaStore.MediaColumns.MIME_TYPE, mime)
                put(MediaStore.MediaColumns.RELATIVE_PATH, rel)
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val uri = context.contentResolver.insert(collection, values)!!
            return uri to name
        }
        val dir = targetDir(context, kind) ?: throw IllegalStateException("پوشهٔ ذخیره در دسترس نیست")
        val f = File(dir, name)
        return Uri.fromFile(f) to f.absolutePath
    }

    /** بعد از پایان ضبط، فایل را در گالری ثبت می‌کند. */
    fun finalizeMedia(context: Context, uri: Uri) {
        if (!isQ() || uri.scheme != "content") return
        val values = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
        runCatching { context.contentResolver.update(uri, values, null, null) }
    }

    fun sizeText(bytes: Long): String = when {
        bytes >= 1024L * 1024 * 1024 -> String.format(Locale.US, "%.2f GB", bytes / 1073741824.0)
        bytes >= 1024L * 1024 -> String.format(Locale.US, "%.1f MB", bytes / 1048576.0)
        bytes >= 1024 -> String.format(Locale.US, "%.0f KB", bytes / 1024.0)
        else -> "$bytes B"
    }

    fun timeText(ms: Long): String {
        val total = ms / 1000
        return String.format(Locale.US, "%02d:%02d:%02d", total / 3600, (total % 3600) / 60, total % 60)
    }
}
