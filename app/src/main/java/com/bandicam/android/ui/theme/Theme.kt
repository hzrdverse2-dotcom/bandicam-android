package com.bandicam.android.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Scheme = darkColorScheme(
    primary = Bandi.ModeButton,
    onPrimary = Bandi.White,
    secondary = Bandi.TimerBlue,
    background = Bandi.Bg,
    onBackground = Bandi.TextPrimary,
    surface = Bandi.Bg,
    onSurface = Bandi.TextPrimary,
    surfaceVariant = Bandi.Card,
    onSurfaceVariant = Bandi.TextSecondary,
    error = Bandi.Rec,
)

private val Typo = Typography(
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 13.sp, color = Bandi.TextPrimary),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 12.sp, color = Bandi.TextSecondary),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 10.sp, color = Bandi.TextDim),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Bandi.TextPrimary),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Bandi.TextPrimary),
    labelSmall = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = Bandi.TextDim),
)

@Composable
fun BandiTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, typography = Typo, content = content)
}
