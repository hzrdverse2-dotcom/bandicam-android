package com.bandicam.android.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * پالت رنگ دقیقاً از اسکین رسمی Bandicam استخراج شده
 * (data/skin.dat → body_bg.png / btn_record.png / num_*.png)
 */
object Bandi {
    val Bg = Color(0xFF3E4C5F)          // پس‌زمینهٔ پنجرهٔ اصلی
    val Bg2 = Color(0xFF46566B)         // پس‌زمینهٔ روشن‌تر (کارت)
    val TitleBar = Color(0xFF35414F)    // نوار عنوان
    val StatusBar = Color(0xFF262C34)   // نوار وضعیت پایین (تیره)
    val Card = Color(0xFF374671)        // ردیف منو (popup/btn_menu)
    val CardAlt = Color(0xFF2F3B4C)
    val Outline = Color(0xFF53617A)
    val Divider = Color(0xFF2A323C)

    val ModeButton = Color(0xFF5692EC)  // آبی دکمه‌های حالت ضبط
    val ModeButtonDim = Color(0xFF3F6FC0)
    val TimerBlue = Color(0xFF74ACFF)   // رنگ کرنومتر
    val FpsGreen = Color(0xFF4CE04C)    // رنگ FPS
    val Rec = Color(0xFFD93535)         // قرمز دکمهٔ REC
    val RecDark = Color(0xFF9E2020)
    val LogoRed = Color(0xFFEF3A3A)
    val MicOrange = Color(0xFFFF7E00)   // اسلایدر میکروفن

    val TextPrimary = Color(0xFFE8EDF5)
    val TextSecondary = Color(0xFFB9C4D4)
    val TextDim = Color(0xFF8894A6)
    val Hover = Color(0xFF4A5B73)
    val Black = Color(0xFF16191D)
    val White = Color(0xFFFFFFFF)
}
