package com.bandicam.android.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bandicam.android.Prefs
import com.bandicam.android.rec.RecordService
import com.bandicam.android.rec.Storage
import com.bandicam.android.ui.components.SkinTimer
import com.bandicam.android.ui.screens.HomeScreen
import com.bandicam.android.ui.screens.VideoSettingsScreen
import com.bandicam.android.ui.screens.AudioSettingsScreen
import com.bandicam.android.ui.screens.ImageSettingsScreen
import com.bandicam.android.ui.screens.GeneralSettingsScreen
import com.bandicam.android.ui.screens.InfoScreen
import com.bandicam.android.ui.theme.Bandi
import com.bandicam.android.ui.theme.Skin
import kotlinx.coroutines.flow.StateFlow

/**
 * ریشهٔ برنامه — ساختار پنجرهٔ Bandicam:
 * نوار عنوان + نوار وضعیت + صفحه + تب‌های پایین
 */
@Composable
fun AppRoot(
    onRecordVideo: () -> Unit,
    onRecordAudio: () -> Unit,
    onCaptureImage: () -> Unit,
    onStop: () -> Unit,
    state: StateFlow<RecordService.RecState>? = null,
) {
    val rec = state ?: RecordService.state
    val s by rec.collectAsState()
    var page by remember { mutableStateOf(0) }

    Column(Modifier.fillMaxSize().background(Bandi.Bg)) {
        TitleBar()
        StatusBar(s)
        Box(Modifier.weight(1f)) {
            when (page) {
                0 -> HomeScreen(s, onRecordVideo, onRecordAudio, onCaptureImage, onStop) { page = it }
                1 -> VideoSettingsScreen()
                2 -> AudioSettingsScreen()
                3 -> ImageSettingsScreen()
                4 -> GeneralSettingsScreen()
                5 -> InfoScreen()
            }
        }
        BottomTabs(page) { page = it }
    }
}

/* ------------------------------------------------------------------ نوار عنوان */
@Composable
private fun TitleBar() {
    Column(Modifier.background(Bandi.TitleBar)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().height(46.dp).padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(Skin.LOGO),
                contentDescription = "BANDICAM",
                modifier = Modifier.height(19.dp)
            )
            Spacer(Modifier.width(8.dp))
            Image(
                painter = painterResource(Skin.BADGE_UNREG),
                contentDescription = null,
                modifier = Modifier.height(15.dp)
            )
            Spacer(Modifier.weight(1f))
            Image(painter = painterResource(Skin.MINIMIZE), null, Modifier.height(16.dp))
            Spacer(Modifier.width(10.dp))
            Image(painter = painterResource(Skin.HELP), null, Modifier.height(16.dp))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Bandi.Divider))
    }
}

/* ------------------------------------------------------------------ نوار وضعیت */
@Composable
private fun StatusBar(s: RecordService.RecState) {
    Row(
        Modifier.fillMaxWidth().height(50.dp)
            .background(Bandi.StatusBar)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (s.running) {
            SkinTimer(Storage.timeText(s.elapsedMs), 20)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    Storage.sizeText(s.bytes),
                    color = Bandi.TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace
                )
                if (s.fps > 0) Text(
                    "${s.fps} FPS",
                    color = Bandi.FpsGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace
                )
            }
        } else {
            Image(painter = painterResource(Skin.REC_BG), null, Modifier.height(30.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    "Ready to record",
                    color = Bandi.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold
                )
                Text(
                    Prefs.saveFolder.ifBlank { "Movies/Bandicam" },
                    color = Bandi.TextDim, fontSize = 9.sp, maxLines = 1
                )
            }
        }
        Spacer(Modifier.weight(1f))
        if (s.running) {
            Box(Modifier.size(9.dp).clip(RoundedCornerShape(50)).background(Bandi.Rec))
            Spacer(Modifier.width(5.dp))
            Text(
                if (s.kind == "audio") "AUDIO" else if (s.kind == "image") "IMAGE" else "REC",
                color = Bandi.Rec, fontSize = 11.sp, fontWeight = FontWeight.Bold
            )
        }
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(Bandi.Divider))
}

/* ------------------------------------------------------------------ تب‌های پایین */
@Composable
private fun BottomTabs(page: Int, onPage: (Int) -> Unit) {
    val tabs = listOf(
        Triple(Skin.IC_HOME_ON, Skin.IC_HOME, "Home"),
        Triple(Skin.IC_VIDEO_ON, Skin.IC_VIDEO, "Video"),
        Triple(Skin.IC_AUDIO_ON, Skin.IC_AUDIO, "Audio"),
        Triple(Skin.IC_IMAGE_ON, Skin.IC_IMAGE, "Image"),
        Triple(Skin.IC_GENERAL_ON, Skin.IC_GENERAL, "General"),
        Triple(Skin.IC_INFO_ON, Skin.IC_INFO, "Info"),
    )
    Column(Modifier.background(Bandi.CardAlt)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Bandi.Outline))
        Row(Modifier.fillMaxWidth().navigationBarsPadding().height(56.dp)) {
            tabs.forEachIndexed { i, t ->
                val sel = i == page
                Column(
                    Modifier.weight(1f).fillMaxHeight()
                        .background(if (sel) Bandi.Hover else Color.Transparent)
                        .clickable { onPage(i) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(if (sel) t.first else t.second),
                        contentDescription = t.third,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        t.third, fontSize = 9.sp,
                        color = if (sel) Bandi.TextPrimary else Bandi.TextDim,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
