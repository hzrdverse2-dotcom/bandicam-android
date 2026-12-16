package com.bandicam.android

import android.app.Application
import android.content.Context

class BandiApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: BandiApp
            private set
    }
}

/** تنظیمات سادهٔ برنامه، دقیقاً به سبک Bandicam (همان گزینه‌های پنجرهٔ Settings). */
object Prefs {
    private const val NAME = "bandicam_android"

    // ---- General
    var saveFolder: String
        get() = sp.getString("save_folder", "") ?: ""
        set(v) = sp.edit().putString("save_folder", v).apply()

    var startDelay: Int          // ثانیه، ۰ = بدون تأخیر
        get() = sp.getInt("start_delay", 0)
        set(v) = sp.edit().putInt("start_delay", v).apply()

    // ---- Video
    var videoQuality: String     // "1080p" | "720p" | "480p"
        get() = sp.getString("video_quality", "1080p") ?: "1080p"
        set(v) = sp.edit().putString("video_quality", v).apply()

    var bitrateMbps: Int
        get() = sp.getInt("bitrate", 12)
        set(v) = sp.edit().putInt("bitrate", v).apply()

    var fps: Int
        get() = sp.getInt("fps", 30)
        set(v) = sp.edit().putInt("fps", v).apply()

    var showFps: Boolean
        get() = sp.getBoolean("show_fps", true)
        set(v) = sp.edit().putBoolean("show_fps", v).apply()

    var showTimer: Boolean
        get() = sp.getBoolean("show_timer", true)
        set(v) = sp.edit().putBoolean("show_timer", v).apply()

    var watermark: Boolean
        get() = sp.getBoolean("watermark", true)
        set(v) = sp.edit().putBoolean("watermark", v).apply()

    var recordOverlay: Boolean
        get() = sp.getBoolean("record_overlay", true)
        set(v) = sp.edit().putBoolean("record_overlay", v).apply()

    // ---- Sound
    var micOn: Boolean
        get() = sp.getBoolean("mic_on", true)
        set(v) = sp.edit().putBoolean("mic_on", v).apply()

    var internalOn: Boolean
        get() = sp.getBoolean("internal_on", true)
        set(v) = sp.edit().putBoolean("internal_on", v).apply()

    var micGain: Float
        get() = sp.getFloat("mic_gain", 1f)
        set(v) = sp.edit().putFloat("mic_gain", v).apply()

    var internalGain: Float
        get() = sp.getFloat("internal_gain", 1f)
        set(v) = sp.edit().putFloat("internal_gain", v).apply()

    // ---- Audio (audio-only mode)
    var audioFormat: String      // "m4a" | "wav"
        get() = sp.getString("audio_format", "m4a") ?: "m4a"
        set(v) = sp.edit().putString("audio_format", v).apply()

    var audioBitrate: Int        // kbps
        get() = sp.getInt("audio_bitrate", 192)
        set(v) = sp.edit().putInt("audio_bitrate", v).apply()

    var audioSource: String      // "mic" | "internal"
        get() = sp.getString("audio_source", "mic") ?: "mic"
        set(v) = sp.edit().putString("audio_source", v).apply()

    // ---- Webcam
    var webcamSize: Int          // درصد اندازه روی ویدیو
        get() = sp.getInt("webcam_size", 22)
        set(v) = sp.edit().putInt("webcam_size", v).apply()

    var webcamCorner: Int        // 0=پایین راست 1=پایین چپ 2=بالا راست 3=بالا چپ
        get() = sp.getInt("webcam_corner", 0)
        set(v) = sp.edit().putInt("webcam_corner", v).apply()

    // ---- Image (عکس)
    var imageFormat: String      // "jpg" | "png"
        get() = sp.getString("image_format", "png") ?: "png"
        set(v) = sp.edit().putString("image_format", v).apply()

    val sp get() = BandiApp.instance.getSharedPreferences(NAME, Context.MODE_PRIVATE)
}
