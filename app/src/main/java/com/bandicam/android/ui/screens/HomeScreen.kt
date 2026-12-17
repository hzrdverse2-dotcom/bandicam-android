package com.bandicam.android.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bandicam.android.Prefs
import com.bandicam.android.rec.RecordService
import com.bandicam.android.rec.Storage
import com.bandicam.android.ui.components.SkinDivider
import com.bandicam.android.ui.components.SkinImage
import com.bandicam.android.ui.theme.Bandi
import com.bandicam.android.ui.theme.Skin

/**
 * صفحهٔ اصلی — همان چیدمان پنجرهٔ Bandicam:
 * ستون چپ: ناحیهٔ هدف | ستون راست: ۶ حالت ضبط | پایین: دکمهٔ REC
 */
@Composable
fun HomeScreen(
    s: RecordService.RecState,
    onRecordVideo: () -> Unit,
    onRecordAudio: () -> Unit,
    onCaptureImage: () -> Unit,
    onStop: () -> Unit,
    onPage: (Int) -> Unit
) {
    var mode by remember { mutableIntStateOf(0) }   // 0=rectangle 1=fullscreen 2=mouse 3=audio 4=device 5=lock
    val modeRes = listOf(
        Skin.MODE_RECT to "Rectangle",
        Skin.MODE_FULL to "Fullscreen",
        Skin.MODE_MOUSE to "Around mouse",
        Skin.MODE_AUDIO to "Audio only",
        Skin.MODE_DEVICE to "Device",
        Skin.MODE_LOCK to "Locked window",
    )
    val modeFa = listOf(
        "ناحیهٔ انتخابی", "تمام صفحه", "دور ماوس", "فقط صدا", "دستگاه/دوربین", "پنجرهٔ قفل"
    )

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {

        /* ---------------- نوار انتخاب نوع خروجی ---------------- */
        Row(
            Modifier.fillMaxWidth().height(40.dp).background(Bandi.StatusBar),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TabChip("Video", Skin.TAB_VIDEO, Skin.TAB_VIDEO_ON, true)
            TabChip("Image", Skin.TAB_IMAGE, Skin.TAB_IMAGE_ON, false)
            TabChip("Audio", Skin.TAB_AUDIO, Skin.TAB_AUDIO_ON, false)
            Spacer(Modifier.weight(1f))
            SkinImage(Skin.BADGE_VIP, 15, Modifier.padding(end = 8.dp))
        }
        SkinDivider(Bandi.Divider)

        /* ---------------- بخش اصلی ---------------- */
        Row(Modifier.fillMaxWidth().padding(8.dp)) {

            /* ستون چپ: پنجرهٔ هدف */
            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                Box(
                    Modifier.fillMaxWidth().height(120.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Bandi.Black)
                        .border(1.dp, Bandi.Outline, RoundedCornerShape(2.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(Skin.T_RECT), null,
                            Modifier.size(34.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            modeFa[mode],
                            color = Bandi.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold
                        )
                        Text(
                            when (mode) {
                                0 -> "1920 × 1080"
                                1 -> "Full screen"
                                2 -> "Follow cursor"
                                3 -> "No video"
                                4 -> "Camera"
                                else -> "Window"
                            },
                            color = Bandi.TextDim, fontSize = 9.sp, fontFamily = FontFamily.Monospace
                        )
                    }
                    // گوشه‌ها
                    Box(Modifier.fillMaxSize().padding(6.dp)) {
                        Corner(Alignment.TopStart); Corner(Alignment.TopEnd)
                        Corner(Alignment.BottomStart); Corner(Alignment.BottomEnd)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth()) {
                    SmallBtn(Skin.T_SIZE, "Size") { onPage(1) }
                    Spacer(Modifier.width(4.dp))
                    SmallBtn(Skin.T_PIN_OFF, "Pin") { }
                    Spacer(Modifier.width(4.dp))
                    SmallBtn(Skin.FOLDER, "Open") { }
                }
            }

            /* ستون راست: حالت‌های ضبط */
            Column(Modifier.width(150.dp)) {
                modeRes.forEachIndexed { i, (res, label) ->
                    ModeButton(
                        res = res,
                        label = if (Prefs.language == "fa") modeFa[i] else label,
                        selected = mode == i
                    ) { mode = i }
                    Spacer(Modifier.height(4.dp))
                }
            }
        }

        /* ---------------- نوار صدا ---------------- */
        Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            SkinDivider(Bandi.Outline)
            Row(
                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VolumeRow(Skin.MIC_OFF, "Microphone", Prefs.micOn) { Prefs.micOn = it }
                Spacer(Modifier.width(10.dp))
                VolumeRow(Skin.SPK_OFF, "Speakers", Prefs.internalOn) { Prefs.internalOn = it }
            }
            SkinDivider(Bandi.Outline)
        }

        /* ---------------- دکمهٔ REC / STOP ---------------- */
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (s.running) {
                BigButton(Skin.REC_ON, "STOP  ${Storage.timeText(s.elapsedMs)}", Bandi.Rec) { onStop() }
                Spacer(Modifier.width(10.dp))
                BigButton(Skin.CAPTURE, "IMAGE", Bandi.ModeButton) { onCaptureImage() }
            } else {
                BigButton(Skin.REC, "REC", Bandi.Rec) {
                    when (mode) {
                        3 -> onRecordAudio()
                        else -> onRecordVideo()
                    }
                }
                Spacer(Modifier.width(10.dp))
                BigButton(Skin.CAPTURE, "IMAGE", Bandi.ModeButton) { onCaptureImage() }
            }
        }

        /* ---------------- نوار اطلاعات پایین ---------------- */
        if (Prefs.showTipBar) {
            Row(
                Modifier.fillMaxWidth().background(Bandi.StatusBar).padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SkinImage(Skin.INFO, 34)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Bandicam for Android — ضبط صفحه، صدا و عکس با کیفیت بالا.\n" +
                        "خروجی: MP4 · M4A/WAV · PNG/JPG",
                    color = Bandi.TextDim, fontSize = 9.sp
                )
            }
        }
    }
}

/* ---------------------------------------------------------------- اجزا */
@Composable
private fun TabChip(label: String, off: Int, on: Int, selected: Boolean) {
    Row(
        Modifier.fillMaxHeight()
            .background(if (selected) Bandi.ModeButton else Color.Transparent)
            .clickable { }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            color = if (selected) Color.White else Bandi.TextSecondary,
            fontSize = 11.sp, fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ModeButton(res: Int, label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(38.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(if (selected) Bandi.ModeButton else Bandi.ModeButtonDim)
            .border(1.dp, if (selected) Color.White else Color.Transparent, RoundedCornerShape(2.dp))
            .clickable { onClick() }
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(res), null,
            Modifier.size(22.dp),
            alpha = if (selected) 1f else 0.85f
        )
        Spacer(Modifier.width(5.dp))
        Text(
            label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold,
            maxLines = 1, modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun RowScope.VolumeRow(icon: Int, label: String, on: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.weight(1f).height(34.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Bandi.Card)
            .clickable { onChange(!on) }
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(if (on) icon else Skin.SPK_OFF), null,
            Modifier.size(20.dp), alpha = if (on) 1f else 0.45f
        )
        Spacer(Modifier.width(6.dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = Bandi.TextSecondary, fontSize = 9.sp)
            Box(Modifier.fillMaxWidth().height(4.dp).background(Bandi.StatusBar)) {
                Box(
                    Modifier.fillMaxHeight()
                        .fillMaxWidth(if (on) 0.8f else 0.0f)
                        .background(if (label == "Microphone") Bandi.MicOrange else Bandi.ModeButton)
                )
            }
        }
    }
}

@Composable
private fun BigButton(res: Int, label: String, color: Color, onClick: () -> Unit) {
    Row(
        Modifier.height(46.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(color)
            .clickable { onClick() }
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(painter = painterResource(res), null, Modifier.height(26.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SmallBtn(icon: Int, label: String, onClick: () -> Unit) {
    Row(
        Modifier.height(28.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Bandi.Card)
            .clickable { onClick() }
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(painter = painterResource(icon), null, Modifier.height(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, color = Bandi.TextSecondary, fontSize = 9.sp)
    }
}

@Composable
private fun BoxScope.Corner(align: Alignment) {
    Box(
        Modifier.align(align).size(10.dp)
            .border(2.dp, Bandi.ModeButton)
    )
}
