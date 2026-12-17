package com.bandicam.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bandicam.android.Prefs
import com.bandicam.android.ui.components.*
import com.bandicam.android.ui.theme.Bandi
import com.bandicam.android.ui.theme.Skin

/* ================================================================ VIDEO */
@Composable
fun VideoSettingsScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(10.dp)) {
        SkinSection("Format settings")
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
            FieldBox("File Type", "MP4", Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            FieldBox("Codec", Prefs.videoCodec, Modifier.weight(1f)) { }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
            FieldBox("Size", Prefs.videoQuality, Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            FieldBox("FPS", "${Prefs.fps}", Modifier.weight(1f))
        }
        SkinSection("Quality")
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
            FieldBox("Bitrate", "${Prefs.bitrateMbps} Mbps", Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            FieldBox("Audio", "${Prefs.audioBitrate} kbps", Modifier.weight(1f))
        }

        SkinSection("Resolution")
        listOf("2160p", "1440p", "1080p", "720p", "480p").forEach { q ->
            SkinRadio(Prefs.videoQuality == q, q) { Prefs.videoQuality = q }
        }

        SkinSection("Frame rate")
        listOf(60, 30, 24, 15).forEach { f ->
            SkinRadio(Prefs.fps == f, "$f FPS") { Prefs.fps = f }
        }

        SkinSection("Codec")
        SkinRadio(Prefs.videoCodec == "H.264", "H.264 (AVC) — سازگاری بالا") { Prefs.videoCodec = "H.264" }
        SkinRadio(Prefs.videoCodec == "H.265", "H.265 (HEVC) — حجم کمتر") { Prefs.videoCodec = "H.265" }

        SkinSection("Bitrate (Mbps)")
        listOf(4, 8, 12, 20, 30, 50).forEach { b ->
            SkinRadio(Prefs.bitrateMbps == b, "$b Mbps") { Prefs.bitrateMbps = b }
        }

        SkinSection("Options")
        SkinCheck(Prefs.showFps, "Show FPS in captured video") { Prefs.showFps = it }
        SkinCheck(Prefs.showTimer, "Show recording timer on video") { Prefs.showTimer = it }
        SkinCheck(Prefs.watermark, "Add BANDICAM watermark") { Prefs.watermark = it }
        SkinCheck(Prefs.recordOverlay, "Show floating REC overlay while recording") { Prefs.recordOverlay = it }
        SkinCheck(Prefs.countdown, "Show countdown timer before recording begins") { Prefs.countdown = it }

        SkinSection("Auto Complete Recording")
        SkinRadio(Prefs.autoStopMode == 0, "Disable") { Prefs.autoStopMode = 0 }
        SkinRadio(Prefs.autoStopMode == 1, "By recording time — ${Prefs.autoStopMinutes} min") {
            Prefs.autoStopMode = 1
        }
        SkinRadio(Prefs.autoStopMode == 2, "By recorded file size — ${Prefs.autoStopMb} MB") {
            Prefs.autoStopMode = 2
        }
        Spacer(Modifier.height(20.dp))
    }
}

/* ================================================================ AUDIO */
@Composable
fun AudioSettingsScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(10.dp)) {
        SkinSection("Recording settings")
        SkinCheck(Prefs.recordSound, "Record sound") { Prefs.recordSound = it }

        SkinSection("Primary Sound Device")
        SkinRadio(Prefs.audioSource == "mic", "Microphone (میکروفن)") { Prefs.audioSource = "mic" }
        SkinRadio(Prefs.audioSource == "internal", "Internal sound (صدای داخل گوشی)") {
            Prefs.audioSource = "internal"
        }
        SkinRadio(Prefs.audioSource == "both", "Two Sound Mixing (میکروفن + صدا)") {
            Prefs.audioSource = "both"
        }
        SkinCheck(Prefs.micMono, "Mono") { Prefs.micMono = it }
        SkinCheck(Prefs.mixSound, "Two Sound Mixing (Primary+Secondary into one audio track)") {
            Prefs.mixSound = it
        }

        SkinSection("Audio output format")
        SkinRadio(Prefs.audioFormat == "m4a", "M4A — AAC (کیفیت بالا، حجم کم)") { Prefs.audioFormat = "m4a" }
        SkinRadio(Prefs.audioFormat == "wav", "WAV — بدون فشرده‌سازی") { Prefs.audioFormat = "wav" }
        SkinRadio(Prefs.audioFormat == "mp3", "MP3 — سازگار با همهٔ پخش‌کننده‌ها (M4A ذخیره می‌شود)") {
            Prefs.audioFormat = "mp3"
        }

        SkinSection("Frequency")
        listOf(44100, 48000).forEach { f ->
            SkinRadio(Prefs.audioFreq == f, "$f Hz") { Prefs.audioFreq = f }
        }

        SkinSection("Channels")
        SkinRadio(Prefs.audioChannels == 2, "Stereo (2ch)") { Prefs.audioChannels = 2; Prefs.micMono = false }
        SkinRadio(Prefs.audioChannels == 1, "Mono (1ch)") { Prefs.audioChannels = 1; Prefs.micMono = true }

        SkinSection("Bitrate")
        listOf(64, 128, 192, 256, 320).forEach { b ->
            SkinRadio(Prefs.audioBitrate == b, "$b kbps") { Prefs.audioBitrate = b }
        }

        SkinSection("Volume")
        Text("Microphone", color = Bandi.TextSecondary, fontSize = 11.sp)
        SkinSlider(Prefs.micGain, { Prefs.micGain = it }, mic = true)
        Spacer(Modifier.height(8.dp))
        Text("Internal sound", color = Bandi.TextSecondary, fontSize = 11.sp)
        SkinSlider(Prefs.internalGain, { Prefs.internalGain = it })
        Spacer(Modifier.height(20.dp))
    }
}

/* ================================================================ IMAGE */
@Composable
fun ImageSettingsScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(10.dp)) {
        SkinSection("Image capture settings")
        SkinRadio(Prefs.imageFormat == "png", "PNG — بدون افت کیفیت") { Prefs.imageFormat = "png" }
        SkinRadio(Prefs.imageFormat == "jpg", "JPG — حجم کمتر") { Prefs.imageFormat = "jpg" }
        SkinSection("JPEG quality")
        listOf(70, 85, 95, 100).forEach { q ->
            SkinRadio(Prefs.imageQuality == q, "$q %") { Prefs.imageQuality = q }
        }
        SkinSection("Options")
        SkinCheck(Prefs.watermark, "Add logo to image") { Prefs.watermark = it }
        Spacer(Modifier.height(20.dp))
    }
}

/* ================================================================ GENERAL */
@Composable
fun GeneralSettingsScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(10.dp)) {
        SkinSection("Output folder")
        MenuRow("Output folder", Prefs.saveFolder.ifBlank { "Movies/Bandicam" }) { }
        SkinCheck(Prefs.subfolderMode == 1, "Autocreate subfolder (Videos/Images/Audios)") {
            Prefs.subfolderMode = if (it) 1 else 0
        }
        SkinCheck(Prefs.subfolderMode == 2, "Date format subfolder (YYYY-MM-DD)") {
            Prefs.subfolderMode = if (it) 2 else 0
        }
        SkinSection("File naming")
        MenuRow("File name prefix", Prefs.fileNamePrefix) { }
        SkinRadio(Prefs.fileNameSuffix == 0, "Date and time  (bandicam 2026-01-05 14-32-10.mp4)") {
            Prefs.fileNameSuffix = 0
        }
        SkinRadio(Prefs.fileNameSuffix == 1, "Sequential number  (bandicam_001.mp4)") {
            Prefs.fileNameSuffix = 1
        }

        SkinSection("General")
        SkinCheck(Prefs.alwaysOnTop, "Bandicam window always on top") { Prefs.alwaysOnTop = it }
        SkinCheck(Prefs.showTipBar, "Show tip/information bar") { Prefs.showTipBar = it }
        SkinCheck(Prefs.hideWhileRecording, "Hide main window during recording") { Prefs.hideWhileRecording = it }
        SkinCheck(Prefs.playSounds, "Play sound effects when recording starts or stops") { Prefs.playSounds = it }

        SkinSection("Timer Recording")
        MenuRow("Auto start recording", if (Prefs.timerMinutes == 0) "Off" else "${Prefs.timerMinutes} min") { }
        listOf(0, 1, 3, 5, 10).forEach { m ->
            SkinRadio(Prefs.timerMinutes == m, if (m == 0) "Disable" else "Start in $m minutes") {
                Prefs.timerMinutes = m
            }
        }

        SkinSection("Language")
        SkinRadio(Prefs.language == "fa", "فارسی") { Prefs.language = "fa" }
        SkinRadio(Prefs.language == "en", "English") { Prefs.language = "en" }
        Spacer(Modifier.height(20.dp))
    }
}

/* ================================================================ INFO */
@Composable
fun InfoScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
        SkinSection("About")
        Text(
            "Bandicam for Android",
            color = Bandi.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold
        )
        Text("نسخهٔ ۲.۰ — بازسازی کامل رابط کاربری Bandicam", color = Bandi.TextSecondary, fontSize = 11.sp)
        Spacer(Modifier.height(10.dp))
        Text(
            "این برنامه با اسکین رسمی Bandicam ساخته شده است: همهٔ رنگ‌ها، آیکن‌ها، " +
                "کرنومتر دیجیتال، چک‌باکس‌ها، اسلایدرها و دکمه‌ها مستقیماً از فایل skin.dat " +
                "نسخهٔ ویندوز استخراج شده‌اند.",
            color = Bandi.TextDim, fontSize = 10.sp
        )
        SkinSection("Features")
        listOf(
            "ضبط صفحه در قالب MP4 (H.264 / H.265)",
            "ضبط صدا در قالب M4A / WAV / MP3",
            "ضبط هم‌زمان میکروفن و صدای داخلی گوشی",
            "عکس‌برداری PNG / JPG",
            "واترمارک BANDICAM، کرنومتر و FPS روی ویدیو",
            "حالت‌های ضبط: ناحیه، تمام صفحه، دور ماوس، فقط صدا، دوربین، پنجرهٔ قفل",
            "توقف خودکار بر اساس زمان، حجم یا سکوت",
            "ذخیره در Movies/Bandicam · Music/Bandicam · Pictures/Bandicam",
        ).forEach {
            Row(Modifier.padding(vertical = 3.dp)) {
                Text("•", color = Bandi.ModeButton, fontSize = 11.sp)
                Spacer(Modifier.width(6.dp))
                Text(it, color = Bandi.TextSecondary, fontSize = 10.sp)
            }
        }
        SkinSection("Legal")
        Text(
            "Bandicam علامت تجاری شرکت Bandicam Company است. این برنامه یک پروژهٔ " +
                "شخصی برای آشنایی با رابط کاربری است.",
            color = Bandi.TextDim, fontSize = 9.sp
        )
        Spacer(Modifier.height(20.dp))
    }
}

/* ================================================================ helpers */
@Composable
private fun FieldBox(label: String, value: String, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Column(
        modifier
            .height(46.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Bandi.Card)
            .border(1.dp, Bandi.Outline, RoundedCornerShape(2.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Text(label, color = Bandi.TextDim, fontSize = 9.sp)
        Text(
            value, color = Bandi.TimerBlue, fontSize = 12.sp,
            fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold
        )
    }
}
