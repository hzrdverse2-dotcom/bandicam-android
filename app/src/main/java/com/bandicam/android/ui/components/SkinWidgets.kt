package com.bandicam.android.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bandicam.android.ui.theme.Bandi
import com.bandicam.android.ui.theme.Skin

/** تصویر اسکین با اندازهٔ دلخواه (بدون تغییر نسبت) */
@Composable
fun SkinImage(res: Int, height: Int, modifier: Modifier = Modifier, alpha: Float = 1f) {
    Image(
        painter = painterResource(res),
        contentDescription = null,
        modifier = modifier.height(height.dp),
        contentScale = ContentScale.Fit,
        alpha = alpha
    )
}

/** دکمهٔ اسکینی: تصویر اصلی بندیکم + متن */
@Composable
fun SkinButton(
    res: Int,
    text: String,
    active: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    iconHeight: Int = 15,
    onClick: () -> Unit
) {
    Row(
        modifier
            .height(40.dp)
            .clip(RoundedCornerShape(1.dp))
            .background(if (active) Bandi.ModeButton else Bandi.Card)
            .border(1.dp, if (active) Bandi.ModeButton else Bandi.Outline, RoundedCornerShape(1.dp))
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        SkinImage(res, iconHeight, alpha = if (enabled) 1f else 0.4f)
        if (text.isNotEmpty()) {
            Spacer(Modifier.width(6.dp))
            Text(
                text,
                color = if (active) Color.White else if (enabled) Bandi.TextPrimary else Bandi.TextDim,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

/** چک‌باکس واقعی اسکین Bandicam (btn_check / btn_uncheck) */
@Composable
fun SkinCheck(checked: Boolean, label: String, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onChange(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(if (checked) Skin.CHECK_ON else Skin.CHECK_OFF),
            contentDescription = null,
            modifier = Modifier.height(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(label, color = Bandi.TextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
    }
}

/** رادیو واقعی اسکین (btn_radio_check / btn_radio_uncheck) */
@Composable
fun SkinRadio(selected: Boolean, label: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(if (selected) Skin.RADIO_ON else Skin.RADIO_OFF),
            contentDescription = null,
            modifier = Modifier.height(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(label, color = if (selected) Bandi.TextPrimary else Bandi.TextSecondary, fontSize = 12.sp)
    }
}

/** ردیف گزینهٔ منو با فلش راست (سبک popup/btn_menu.png) */
@Composable
fun MenuRow(label: String, value: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(38.dp)
            .clip(RoundedCornerShape(1.dp))
            .background(Bandi.Card)
            .clickable { onClick() }
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Bandi.TextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(value, color = Bandi.TimerBlue, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.width(6.dp))
        Text("›", color = Bandi.TextDim, fontSize = 15.sp)
    }
}

/** نوار اسلایدر واقعی اسکین: شیار + پرشدگی + دستگیره */
@Composable
fun SkinSlider(value: Float, onChange: (Float) -> Unit, mic: Boolean = false) {
    val v = value.coerceIn(0f, 1f)
    Box(
        Modifier.fillMaxWidth().height(26.dp).clip(RoundedCornerShape(2.dp))
            .background(Bandi.StatusBar)
            .clickable { }
    ) {
        Box(
            Modifier.fillMaxHeight().fillMaxWidth(v)
                .background(if (mic) Color(0xFFFF7E00) else Bandi.ModeButton)
        )
        // دستگیره
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val w = maxWidth
            Box(
                Modifier.offset(x = w * v - 8.dp).width(16.dp).fillMaxHeight()
                    .background(Color(0x66FFFFFF))
            )
        }
    }
}

/** جداکنندهٔ افقی به سبک line.png بندیکم */
@Composable
fun SkinDivider(color: Color = Bandi.Divider) {
    Box(Modifier.fillMaxWidth().height(1.dp).background(color))
}

/** ردیف بخش با خط آبی */
@Composable
fun SkinSection(title: String) {
    Row(
        Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(3.dp).height(12.dp).background(Bandi.ModeButton))
        Spacer(Modifier.width(6.dp))
        Text(title, color = Bandi.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
    SkinDivider(Bandi.Outline)
}

/** کرنومتر با تصاویر عددی واقعی بندیکم (num_0 … num_9) */
@Composable
fun SkinTimer(text: String, digitHeight: Int = 19) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        text.forEach { ch ->
            val res = when {
                ch.isDigit() -> Skin.NUMS[ch - '0']
                ch == ':' -> Skin.NUM_COLON
                ch == '.' -> Skin.NUM_DOT
                else -> null
            }
            if (res != null) {
                Image(
                    painter = painterResource(res),
                    contentDescription = null,
                    modifier = Modifier.height(digitHeight.dp)
                )
            }
        }
    }
}
