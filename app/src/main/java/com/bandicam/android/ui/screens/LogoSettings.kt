package com.bandicam.android.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings as AndroidSettings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bandicam.android.Prefs
import com.bandicam.android.rec.Storage
import com.bandicam.android.ui.components.*
import com.bandicam.android.ui.theme.Bandi
import com.bandicam.android.ui.theme.Skin

/** صفحهٔ Logo — همان جایی که در Bandicam واترمارک و نام برنامه تنظیم می‌شود */
@Composable
fun LogoSettingsScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
        Text("Logo", color = Bandi.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text("واترمارک و نام برنامه", color = Bandi.TextDim, fontSize = 11.sp)

        SectionTitle("Watermark")
        var wm by remember { mutableStateOf(Prefs.watermark) }
        SettingRow("نمایش واترمارک", "BANDICAM در گوشهٔ پایین") { BandiSwitch(wm) { wm = it; Prefs.watermark = it } }

        Box(
            Modifier.fillMaxWidth().height(70.dp).clip(RoundedCornerShape(2.dp))
                .background(Bandi.StatusBar),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(Skin.LOGO),
                contentDescription = null,
                modifier = Modifier.height(22.dp)
            )
        }

        SectionTitle("Watermark Type")
        var type by remember { mutableStateOf(if (Prefs.watermark) "متن" else "بدون واترمارک") }
        ChipRow(listOf("متن", "بدون واترمارک"), type) {
            type = it
            Prefs.watermark = it == "متن"
            wm = Prefs.watermark
        }

        SectionTitle("Text")
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("BANDICAM", color = Bandi.TextPrimary, fontSize = 13.sp, fontFamily = FontFamily.Monospace,
                modifier = Modifier.weight(1f))
            Text("رنگ: #EF3A3A", color = Bandi.LogoRed, fontSize = 11.sp)
        }

        Spacer(Modifier.height(16.dp))
        Box(Modifier.fillMaxWidth().background(Bandi.Card).padding(10.dp)) {
            Column {
                Text("یادآوری", color = Bandi.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(
                    "واترمارک را در همان لحظهٔ ضبط به تصویر می‌کشد؛ خاموش کردن آن ویدیوی تمیز می‌دهد.",
                    color = Bandi.TextDim, fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun GeneralSettingsScreen() {
    val ctx = LocalContext.current
    var folder by remember { mutableStateOf(Prefs.saveFolder) }
    var delay by remember { mutableStateOf(Prefs.startDelay) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
        Text("General Settings", color = Bandi.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text("تنظیمات عمومی — خروجی، پوشهٔ ذخیره و میانبر", color = Bandi.TextDim, fontSize = 11.sp)

        SectionTitle("Output Folder")
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(2.dp))
                .background(Bandi.Card).clickable {
                    runCatching { ctx.startActivity(Intent(AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:${ctx.packageName}"))) }
                }.padding(10.dp)
        ) {
            Text("پوشهٔ ذخیره", color = Bandi.TextDim, fontSize = 10.sp)
            Text(
                if (folder.isBlank()) "Movies/Bandicam (پیش‌فرض)" else folder,
                color = Bandi.TextPrimary, fontSize = 12.sp, fontFamily = FontFamily.Monospace
            )
        }

        SectionTitle("Start Delay")
        ChipRow(listOf("0", "3", "5", "10"), delay.toString()) { delay = it.toInt(); Prefs.startDelay = delay }
        Text("ثانیه تأخیر قبل از شروع ضبط", color = Bandi.TextDim, fontSize = 10.sp)

        SectionTitle("Image")
        var fmt by remember { mutableStateOf(Prefs.imageFormat) }
        ChipRow(listOf("PNG", "JPG"), fmt.uppercase()) { fmt = it.lowercase(); Prefs.imageFormat = fmt }

        SectionTitle("About")
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(2.dp)).background(Bandi.Card).padding(10.dp)) {
            Column {
                Text("BANDICAM for Android", color = Bandi.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("نسخهٔ ۱٫۰ — ضبط ویدیو، صدا و عکس از صفحهٔ گوشی",
                    color = Bandi.TextDim, fontSize = 11.sp)
                Text("ساخته‌شده با تم و رنگ‌بندی نسخهٔ ویندوز",
                    color = Bandi.TextDim, fontSize = 11.sp)
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}
