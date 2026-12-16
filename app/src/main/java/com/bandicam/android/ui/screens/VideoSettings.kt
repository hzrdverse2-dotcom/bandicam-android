package com.bandicam.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bandicam.android.Prefs
import com.bandicam.android.ui.components.*
import com.bandicam.android.ui.theme.Bandi

@Composable
fun VideoSettingsScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
        Text("Video Settings", color = Bandi.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text("تنظیمات ویدیوی ضبط‌شده — همان گزینه‌های پنجرهٔ Bandicam",
            color = Bandi.TextDim, fontSize = 11.sp)

        SectionTitle("Output Format")
        SettingRow("فرمت خروجی", "MP4 (H.264 + AAC)") { Text("MP4", color = Bandi.TimerBlue, fontSize = 12.sp) }

        SectionTitle("Size")
        var q by remember { mutableStateOf(Prefs.videoQuality) }
        ChipRow(listOf("1080p", "720p", "480p"), q) { q = it; Prefs.videoQuality = it }

        SectionTitle("Frame Rate")
        var fps by remember { mutableStateOf(Prefs.fps) }
        ChipRow(listOf("24", "30", "60"), fps.toString()) { fps = it.toInt(); Prefs.fps = fps }
        Text("نرخ فریم فعلی: $fps", color = Bandi.TextDim, fontSize = 10.sp)

        SectionTitle("Bitrate")
        var br by remember { mutableStateOf(Prefs.bitrateMbps) }
        SliderRow(value = br.toFloat(), range = 2f..40f, onChange = { br = it.toInt(); Prefs.bitrateMbps = br }, label = "کیفیت تصویر", valueText = "$br Mbps")

        SectionTitle("Watermark")
        var wm by remember { mutableStateOf(Prefs.watermark) }
        SettingRow("واترمارک BANDICAM", "نام برنامه گوشهٔ پایین ویدیو") { BandiSwitch(wm) { wm = it; Prefs.watermark = it } }

        var timer by remember { mutableStateOf(Prefs.showTimer) }
        SettingRow("نمایش زمان ضبط", "کرنومتر آبی بالای ویدیو") { BandiSwitch(timer) { timer = it; Prefs.showTimer = it } }

        var f by remember { mutableStateOf(Prefs.showFps) }
        SettingRow("نمایش FPS", "شمارندهٔ سبز نرخ فریم") { BandiSwitch(f) { f = it; Prefs.showFps = it } }

        var ov by remember { mutableStateOf(Prefs.recordOverlay) }
        SettingRow("کشیدن واترمارک روی تصویر", "خاموش = ویدیوی تمیز") { BandiSwitch(ov) { ov = it; Prefs.recordOverlay = it } }

        SectionTitle("Sound")
        var mic by remember { mutableStateOf(Prefs.micOn) }
        SettingRow("میکروفن", "صدای محیط و صحبت") { BandiSwitch(mic) { mic = it; Prefs.micOn = it } }

        var internal by remember { mutableStateOf(Prefs.internalOn) }
        SettingRow("صدای داخلی گوشی", "صدای بازی/فیلم/آهنگ (اندروید ۱۰+)") { BandiSwitch(internal) { internal = it; Prefs.internalOn = it } }

        var mg by remember { mutableStateOf(Prefs.micGain) }
        SliderRow(value = mg, range = 0f..2f, onChange = { mg = it; Prefs.micGain = it }, label = "بلندی میکروفن", valueText = "${(mg * 100).toInt()}%")
        var ig by remember { mutableStateOf(Prefs.internalGain) }
        SliderRow(value = ig, range = 0f..2f, onChange = { ig = it; Prefs.internalGain = it }, label = "بلندی صدای داخلی", valueText = "${(ig * 100).toInt()}%")

        SectionTitle("Webcam")
        var ws by remember { mutableStateOf(Prefs.webcamSize) }
        SliderRow(value = ws.toFloat(), range = 10f..45f, onChange = { ws = it.toInt(); Prefs.webcamSize = ws }, label = "اندازهٔ دوربین روی ویدیو", valueText = "$ws%")
        var wc by remember { mutableStateOf(Prefs.webcamCorner) }
        ChipRow(listOf("پایین راست", "پایین چپ", "بالا راست", "بالا چپ"), listOf("پایین راست", "پایین چپ", "بالا راست", "بالا چپ")[wc]) { sel ->
            wc = listOf("پایین راست", "پایین چپ", "بالا راست", "بالا چپ").indexOf(sel); Prefs.webcamCorner = wc
        }

        Spacer(Modifier.height(20.dp))
        Box(Modifier.fillMaxWidth().background(Bandi.Card).padding(10.dp)) {
            Text(
                "این تنظیمات بلافاصله در ضبط بعدی اعمال می‌شوند.",
                color = Bandi.TextDim, fontSize = 11.sp
            )
        }
    }
}

@Composable
fun AudioSettingsScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
        Text("Audio Settings", color = Bandi.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text("تنظیمات ضبط آهنگ و صدا", color = Bandi.TextDim, fontSize = 11.sp)

        SectionTitle("Format")
        var fmt by remember { mutableStateOf(Prefs.audioFormat) }
        ChipRow(listOf("M4A", "WAV"), fmt.uppercase()) { fmt = it.lowercase(); Prefs.audioFormat = fmt }

        var br by remember { mutableStateOf(Prefs.audioBitrate) }
        SliderRow(value = br.toFloat(), range = 64f..320f, onChange = { br = it.toInt(); Prefs.audioBitrate = br }, label = "بیتریت (M4A)", valueText = "$br kbps")

        SectionTitle("Source")
        var src by remember { mutableStateOf(Prefs.audioSource) }
        ChipRow(listOf("میکروفن", "صدای داخلی"), if (src == "mic") "میکروفن" else "صدای داخلی") {
            src = if (it == "میکروفن") "mic" else "internal"; Prefs.audioSource = src
        }
        Text(
            if (src == "mic") "صدای میکروفن ضبط می‌شود." else "صدای در حال پخش گوشی ضبط می‌شود (اندروید ۱۰+).",
            color = Bandi.TextDim, fontSize = 10.sp
        )

        SectionTitle("Gain")
        var g by remember { mutableStateOf(Prefs.micGain) }
        SliderRow(value = g, range = 0f..2f, onChange = { g = it; Prefs.micGain = it }, label = "بلندی ضبط", valueText = "${(g * 100).toInt()}%")

        Spacer(Modifier.height(16.dp))
        Box(Modifier.fillMaxWidth().background(Bandi.Card).padding(10.dp)) {
            Column {
                Text("نکته", color = Bandi.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(
                    "برای ضبط آهنگ از یک اپ دیگر، پس از زدن REC فایل خود را پخش کنید؛ " +
                        "با انتخاب «صدای داخلی» صدا از بازپخش گوشی گرفته می‌شود و " +
                        "با «میکروفن» از بلندگو.",
                    color = Bandi.TextDim, fontSize = 11.sp
                )
            }
        }
    }
}
