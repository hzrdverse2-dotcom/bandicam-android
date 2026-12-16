package com.bandicam.android.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bandicam.android.Prefs
import com.bandicam.android.rec.RecordService
import com.bandicam.android.rec.Storage
import com.bandicam.android.ui.components.*
import com.bandicam.android.ui.theme.Bandi

@Composable
fun HomeScreen(
    s: RecordService.RecState,
    onRecordVideo: () -> Unit,
    onRecordAudio: () -> Unit,
    onCaptureImage: () -> Unit,
    onStop: () -> Unit,
    onPage: (Int) -> Unit
) {
    var mode by remember { mutableStateOf(AppMode.AUDIO) }   // مثل Bandicam: حالت آهنگ پیش‌فرض
    var showStopped by remember { mutableStateOf(false) }
    val running = s.running

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(10.dp)) {

        // ---- نوار وضعیت تیره (body_bg): همان ۳۸,۴۴,۵۲ وسط پنجرهٔ Bandicam
        Column(
            Modifier.fillMaxWidth().height(58.dp).clip(RoundedCornerShape(2.dp))
                .background(Bandi.StatusBar).padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    when {
                        s.kind == "AUDIO" -> "Audio only mode"
                        s.kind == "IMAGE" -> "Image capture"
                        s.kind == "VIDEO" -> "Screen Recording Mode"
                        else -> "Ready"
                    },
                    color = Bandi.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.weight(1f))
                if (Prefs.showFps) {
                    Text("${s.fps} FPS", color = Bandi.FpsGreen, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (running) "● Recording" else "○ Ready",
                    color = if (running) Bandi.Rec else Bandi.TextDim, fontSize = 11.sp
                )
                Spacer(Modifier.weight(1f))
                Text(
                    Storage.timeText(s.elapsedMs) + "   " + Storage.sizeText(s.bytes),
                    color = Bandi.TimerBlue, fontSize = 12.sp, fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // ---- گزینه‌های حالت ضبط، دقیقاً مثل ردیف mode_*.png
        ModeRow(mode) { mode = it }
        Spacer(Modifier.height(8.dp))

        // ---- پنل اصلی: دکمهٔ بزرگ REC / STOP
        Box(
            Modifier.fillMaxWidth().height(96.dp).clip(RoundedCornerShape(2.dp))
                .background(Bandi.StatusBar.copy(alpha = 0.55f))
                .border(BorderStroke(1.dp, Bandi.Outline)),
            contentAlignment = Alignment.Center
        ) {
            RecButton(running) {
                if (running) onStop()
                else when (mode) {
                    AppMode.AUDIO -> onRecordAudio()
                    AppMode.SCREEN -> onRecordVideo()
                    AppMode.IMAGE -> onCaptureImage()
                }
            }
            if (running) {
                Text(
                    Storage.timeText(s.elapsedMs),
                    color = Bandi.TimerBlue, fontSize = 30.sp, fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 22.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // ---- توضیح حالت انتخاب‌شده
        Text(
            when (mode) {
                AppMode.AUDIO -> "Audio only mode — فقط صدا (آهنگ) ضبط می‌شود، بدون تصویر."
                AppMode.SCREEN -> "Screen Recording Mode — ضبط کامل صفحهٔ گوشی با صدا و ویدیو."
                AppMode.IMAGE -> "Image capture — یک عکس از صفحهٔ گوشی گرفته می‌شود."
            },
            color = Bandi.TextSecondary, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(Modifier.height(12.dp))

        // ---- آخرین فایل ضبط‌شده
        if (s.lastFile.isNotBlank()) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(2.dp))
                    .background(Bandi.Card).padding(10.dp)
            ) {
                Text("آخرین فایل", color = Bandi.TextDim, fontSize = 10.sp)
                Text(s.lastFile, color = Bandi.TextPrimary, fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace)
            }
            Spacer(Modifier.height(8.dp))
        }

        // ---- سه دکمهٔ میانبر مثل نوار کنار پنجرهٔ Bandicam
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallAction("🎥", "ویدیو", Modifier.weight(1f)) { onPage(1) }
            SmallAction("🎵", "صدا", Modifier.weight(1f)) { onPage(2) }
            SmallAction("📁", "پوشه", Modifier.weight(1f)) { onPage(4) }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            "خانه: ${if (Prefs.saveFolder.isBlank()) "Movies/Bandicam" else Prefs.saveFolder}",
            color = Bandi.TextDim, fontSize = 10.sp, fontFamily = FontFamily.Monospace
        )
    }
}

enum class AppMode { SCREEN, AUDIO, IMAGE }

@Composable
private fun ModeRow(selected: AppMode, onSelect: (AppMode) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ModeButton(
                icon = "🖥", label = "Screen",
                active = selected == AppMode.SCREEN, Modifier.weight(1f)
            ) { onSelect(AppMode.SCREEN) }
            ModeButton(
                icon = "🎵", label = "Audio",
                active = selected == AppMode.AUDIO, Modifier.weight(1f)
            ) { onSelect(AppMode.AUDIO) }
            ModeButton(
                icon = "📷", label = "Image",
                active = selected == AppMode.IMAGE, Modifier.weight(1f)
            ) { onSelect(AppMode.IMAGE) }
        }
    }
}

@Composable
private fun ModeButton(icon: String, label: String, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.height(52.dp).clip(RoundedCornerShape(2.dp))
            .background(if (active) Bandi.ModeButton else Bandi.Hover)
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(icon, fontSize = 17.sp, color = Bandi.OnMode)
        Text(label, fontSize = 10.sp, color = Bandi.OnMode, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SmallAction(icon: String, label: String, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier.height(38.dp).clip(RoundedCornerShape(2.dp))
            .background(Bandi.Card).clickable { onClick() }.padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(icon, fontSize = 13.sp)
        Spacer(Modifier.width(5.dp))
        Text(label, fontSize = 11.sp, color = Bandi.TextSecondary, fontWeight = FontWeight.Bold)
    }
}

/** دکمهٔ گرد قرمز REC / STOP — عیناً مثل btn_record.png */
@Composable
private fun RecButton(running: Boolean, onClick: () -> Unit) {
    Box(contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(66.dp).clip(RoundedCornerShape(50))
                .background(if (running) Bandi.Rec else Bandi.Rec)
                .border(BorderStroke(1.dp, Color(0x55FFFFFF)), RoundedCornerShape(50))
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            if (running) {
                Box(Modifier.size(20.dp).clip(RoundedCornerShape(3.dp)).background(Color.White))
            } else {
                Text("REC", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp)
            }
        }
    }
}
