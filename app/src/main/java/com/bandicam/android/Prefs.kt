package com.bandicam.android

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * تنظیمات کامل برنامه — آینهٔ پنجرهٔ Settings بندیکم.
 * هر مقدار دقیقاً همان گزینه‌ای است که در نسخهٔ ویندوز وجود دارد.
 */
object Prefs {
    private const val NAME = "bandicam_android"

    private fun sp() = BandiApp.instance.getSharedPreferences(NAME, Context.MODE_PRIVATE)
    private fun put(key: String, v: Any) {
        val e = sp().edit()
        when (v) {
            is String -> e.putString(key, v)
            is Int -> e.putInt(key, v)
            is Boolean -> e.putBoolean(key, v)
            is Float -> e.putFloat(key, v)
            is Long -> e.putLong(key, v)
        }
        e.apply()
    }

    // ---------------- General ----------------
    var saveFolder: String
        get() = sp().getString("save_folder", "") ?: ""
        set(v) = put("save_folder", v)

    var subfolderMode: Int          // 0=هیچ 1=Videos/Images/Audios 2=تاریخ
        get() = sp().getInt("subfolder", 1)
        set(v) = put("subfolder", v)

    var fileNamePrefix: String
        get() = sp().getString("name_prefix", "bandicam") ?: "bandicam"
        set(v) = put("name_prefix", v)

    var fileNameSuffix: Int         // 0=تاریخ/ساعت 1=شماره
        get() = sp().getInt("name_suffix", 0)
        set(v) = put("name_suffix", v)

    var startDelay: Int
        get() = sp().getInt("start_delay", 0)
        set(v) = put("start_delay", v)

    var countdown: Boolean
        get() = sp().getBoolean("countdown", true)
        set(v) = put("countdown", v)

    var playSounds: Boolean
        get() = sp().getBoolean("play_sounds", true)
        set(v) = put("play_sounds", v)

    var hideWhileRecording: Boolean
        get() = sp().getBoolean("hide_while_rec", false)
        set(v) = put("hide_while_rec", v)

    var alwaysOnTop: Boolean
        get() = sp().getBoolean("always_on_top", true)
        set(v) = put("always_on_top", v)

    var showTipBar: Boolean
        get() = sp().getBoolean("tip_bar", true)
        set(v) = put("tip_bar", v)

    var language: String            // "fa" | "en"
        get() = sp().getString("language", "fa") ?: "fa"
        set(v) = put("language", v)

    // ---------------- Video ----------------
    var videoQuality: String        // "1080p" | "720p" | "480p" | "360p"
        get() = sp().getString("video_quality", "1080p") ?: "1080p"
        set(v) = put("video_quality", v)

    var bitrateMbps: Int
        get() = sp().getInt("bitrate", 12)
        set(v) = put("bitrate", v)

    var fps: Int
        get() = sp().getInt("fps", 30)
        set(v) = put("fps", v)

    var videoCodec: String          // H.264 | H.265 | HEVC
        get() = sp().getString("vcodec", "H.264") ?: "H.264"
        set(v) = put("vcodec", v)

    var audioCodec: String          // AAC | OPUS
        get() = sp().getString("acodec", "AAC") ?: "AAC"
        set(v) = put("acodec", v)

    var audioBitrate: Int           // kbps
        get() = sp().getInt("audio_bitrate", 192)
        set(v) = put("audio_bitrate", v)

    var audioChannels: Int          // 1 | 2
        get() = sp().getInt("audio_channels", 2)
        set(v) = put("audio_channels", v)

    var audioFreq: Int              // 44100 | 48000
        get() = sp().getInt("audio_freq", 44100)
        set(v) = put("audio_freq", v)

    var showFps: Boolean
        get() = sp().getBoolean("show_fps", true)
        set(v) = put("show_fps", v)

    var showTimer: Boolean
        get() = sp().getBoolean("show_timer", true)
        set(v) = put("show_timer", v)

    var watermark: Boolean
        get() = sp().getBoolean("watermark", true)
        set(v) = put("watermark", v)

    var recordOverlay: Boolean
        get() = sp().getBoolean("record_overlay", true)
        set(v) = put("record_overlay", v)

    // ---------------- Sound ----------------
    var recordSound: Boolean
        get() = sp().getBoolean("record_sound", true)
        set(v) = put("record_sound", v)

    var micOn: Boolean
        get() = sp().getBoolean("mic_on", true)
        set(v) = put("mic_on", v)

    var internalOn: Boolean
        get() = sp().getBoolean("internal_on", true)
        set(v) = put("internal_on", v)

    var micGain: Float
        get() = sp().getFloat("mic_gain", 1f)
        set(v) = put("mic_gain", v)

    var internalGain: Float
        get() = sp().getFloat("internal_gain", 1f)
        set(v) = put("internal_gain", v)

    var micMono: Boolean
        get() = sp().getBoolean("mic_mono", false)
        set(v) = put("mic_mono", v)

    var mixSound: Boolean           // Two Sound Mixing
        get() = sp().getBoolean("mix_sound", true)
        set(v) = put("mix_sound", v)

    var saveWavToo: Boolean
        get() = sp().getBoolean("save_wav", false)
        set(v) = put("save_wav", v)

    // ---------------- Audio only ----------------
    var audioFormat: String         // m4a | wav | mp3
        get() = sp().getString("audio_format", "m4a") ?: "m4a"
        set(v) = put("audio_format", v)

    var audioSource: String         // mic | internal | both
        get() = sp().getString("audio_source", "mic") ?: "mic"
        set(v) = put("audio_source", v)

    // ---------------- Image ----------------
    var imageFormat: String         // png | jpg
        get() = sp().getString("image_format", "png") ?: "png"
        set(v) = put("image_format", v)

    var imageQuality: Int
        get() = sp().getInt("image_quality", 95)
        set(v) = put("image_quality", v)

    // ---------------- Webcam ----------------
    var webcamOn: Boolean
        get() = sp().getBoolean("webcam_on", false)
        set(v) = put("webcam_on", v)

    var webcamSize: Int
        get() = sp().getInt("webcam_size", 22)
        set(v) = put("webcam_size", v)

    var webcamCorner: Int
        get() = sp().getInt("webcam_corner", 0)
        set(v) = put("webcam_corner", v)

    var webcamFlip: Int             // 0=بدون 1=افقی 2=عمودی
        get() = sp().getInt("webcam_flip", 0)
        set(v) = put("webcam_flip", v)

    // ---------------- Auto complete ----------------
    var autoStopMode: Int           // 0=خاموش 1=زمان 2=حجم 3=سکوت
        get() = sp().getInt("autostop_mode", 0)
        set(v) = put("autostop_mode", v)

    var autoStopMinutes: Int
        get() = sp().getInt("autostop_minutes", 10)
        set(v) = put("autostop_minutes", v)

    var autoStopMb: Int
        get() = sp().getInt("autostop_mb", 500)
        set(v) = put("autostop_mb", v)

    var autoStopSilenceSec: Int
        get() = sp().getInt("autostop_silence", 5)
        set(v) = put("autostop_silence", v)

    var autoStopAfter: Int          // 0=هیچ 1=ضبط جدید 2=خروج
        get() = sp().getInt("autostop_after", 0)
        set(v) = put("autostop_after", v)

    // ---------------- Timer recording ----------------
    var timerMinutes: Int
        get() = sp().getInt("timer_minutes", 0)
        set(v) = put("timer_minutes", v)

    // ---------------- Drawing ----------------
    var penColor: Int
        get() = sp().getInt("pen_color", 0xFFFF3B30.toInt())
        set(v) = put("pen_color", v)

    var penWidth: Int
        get() = sp().getInt("pen_width", 6)
        set(v) = put("pen_width", v)

    // ---------------- helpers ----------------
    fun stamp(): String = SimpleDateFormat("yyyy-MM-dd HH-mm-ss", Locale.US).format(Date())
}
