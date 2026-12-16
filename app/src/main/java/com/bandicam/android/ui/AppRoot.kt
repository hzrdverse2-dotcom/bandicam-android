package com.bandicam.android.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bandicam.android.Prefs
import com.bandicam.android.ui.theme.Bandi
import com.bandicam.android.ui.screens.HomeScreen
import com.bandicam.android.ui.screens.VideoSettingsScreen
import com.bandicam.android.ui.screens.AudioSettingsScreen
import com.bandicam.android.ui.screens.LogoSettingsScreen
import com.bandicam.android.ui.screens.GeneralSettingsScreen
import com.bandicam.android.ui.theme.BandiTheme
import com.bandicam.android.ui.theme.Skin
import kotlinx.coroutines.flow.StateFlow

/** ریشهٔ برنامه: نوار عنوان BANDICAM + پنج صفحهٔ پایین (مثل تب‌های Bandicam) */
@Composable
fun AppRoot(
    onRecordVideo: () -> Unit,
    onRecordAudio: () -> Unit,
    onCaptureImage: () -> Unit,
    onStop: () -> Unit,
    state: StateFlow<com.bandicam.android.rec.RecordService.RecState>? = null,
) {
    val rec = state ?: com.bandicam.android.rec.RecordService.state
    val s by rec.collectAsState()
    var page by remember { mutableStateOf(0) }

    Box(Modifier.fillMaxSize().background(Bandi.Bg)) {
        Column(Modifier.fillMaxSize()) {
            TitleBar(s)
            Box(Modifier.weight(1f)) {
                when (page) {
                    0 -> HomeScreen(s, onRecordVideo, onRecordAudio, onCaptureImage, onStop) { page = it }
                    1 -> VideoSettingsScreen()
                    2 -> AudioSettingsScreen()
                    3 -> LogoSettingsScreen()
                    4 -> GeneralSettingsScreen()
                }
            }
            BottomTabs(page) { page = it }
        }
    }
}

@Composable
private fun TitleBar(s: com.bandicam.android.rec.RecordService.RecState) {
    Column(Modifier.background(Bandi.TitleBar)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().height(44.dp).padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = androidx.compose.ui.res.painterResource(Skin.LOGO),
                contentDescription = "BANDICAM",
                modifier = Modifier.height(18.dp)
            )
            Spacer(Modifier.weight(1f))
            if (s.running) {
                Box(Modifier.size(9.dp).clip(RoundedCornerShape(50)).background(Bandi.Rec))
                Spacer(Modifier.width(6.dp))
                Text(
                    "REC  " + com.bandicam.android.rec.Storage.timeText(s.elapsedMs),
                    color = Bandi.TextPrimary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            } else {
                Text("Unregistered", color = Bandi.LogoRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        Divider(Modifier, color = Bandi.Outline)
    }
}

@Composable
private fun Divider(modifier: Modifier = Modifier, color: Color = Bandi.Divider) {
    Box(modifier.fillMaxWidth().height(1.dp).background(color))
}

@Composable
private fun BottomTabs(page: Int, onPage: (Int) -> Unit) {
    val tabs = listOf("Home", "Video", "Audio", "Logo", "General")
    Column(Modifier.background(Bandi.CardAlt)) {
        Divider(color = Bandi.Outline)
        Row(Modifier.fillMaxWidth().navigationBarsPadding().height(54.dp)) {
            tabs.forEachIndexed { i, t ->
                val sel = i == page
                Column(
                    Modifier.weight(1f).fillMaxHeight()
                        .background(if (sel) Bandi.Hover else Color.Transparent)
                        .clickable { onPage(i) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    SkinIcon(i, sel)
                    Spacer(Modifier.height(2.dp))
                    Text(t, fontSize = 10.sp, color = if (sel) Bandi.TextPrimary else Bandi.TextDim,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
    }
}

@Composable
private fun SkinIcon(index: Int, selected: Boolean) {
    val tint = if (selected) Bandi.TextPrimary else Bandi.TextDim
    val id = when (index) {
        0 -> android.R.drawable.ic_menu_view
        1 -> android.R.drawable.ic_media_play
        2 -> android.R.drawable.ic_btn_speak_now
        3 -> android.R.drawable.ic_menu_gallery
        else -> android.R.drawable.ic_menu_preferences
    }
    Icon(
        painter = androidx.compose.ui.res.painterResource(id),
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(19.dp)
    )
}
