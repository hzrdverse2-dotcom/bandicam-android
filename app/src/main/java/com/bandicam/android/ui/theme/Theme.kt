package com.bandicam.android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val scheme = darkColorScheme(
    primary = Bandi.ModeButton,
    onPrimary = Bandi.OnMode,
    secondary = Bandi.Rec,
    onSecondary = Bandi.OnMode,
    background = Bandi.Bg,
    onBackground = Bandi.TextPrimary,
    surface = Bandi.Card,
    onSurface = Bandi.TextPrimary,
    surfaceVariant = Bandi.CardAlt,
    onSurfaceVariant = Bandi.TextSecondary,
    outline = Bandi.Outline,
    error = Bandi.Rec,
)

@Composable
fun BandiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = scheme,
        typography = MaterialTheme.typography.copy(
            bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 14.sp, color = Bandi.TextPrimary),
            bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 13.sp, color = Bandi.TextPrimary),
            bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 11.sp, color = Bandi.TextSecondary),
            titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Bandi.TextPrimary),
            titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Bandi.TextPrimary),
            titleSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Bandi.TextSecondary),
            labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 13.sp),
            labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
        ),
        content = content
    )
}
