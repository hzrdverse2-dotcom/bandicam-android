package com.bandicam.android.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bandicam.android.ui.theme.Bandi

/** تیتر کوچک یک بخش — شبیه سرگروه‌های پنجرهٔ Settings بندیکم */
@Composable
fun SectionTitle(text: String) {
    Row(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(3.dp).height(13.dp).background(Bandi.ModeButton))
        Spacer(Modifier.width(6.dp))
        Text(text, color = Bandi.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

/** ردیف تنظیمات: عنوان راست‌چین و مقدار/سوییچ چپ‌چین */
@Composable
fun SettingRow(title: String, subtitle: String? = null, trailing: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Bandi.TextPrimary, fontSize = 13.sp)
            if (subtitle != null) Text(subtitle, color = Bandi.TextDim, fontSize = 10.sp)
        }
        trailing()
    }
}

@Composable
fun BandiSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = Bandi.SwitchOn,
            uncheckedThumbColor = Color(0xFFD5DBE3),
            uncheckedTrackColor = Bandi.SwitchOff,
        )
    )
}

@Composable
fun ChipRow(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        options.forEach { o ->
            val on = o == selected
            Box(
                Modifier.weight(1f).height(32.dp).clip(RoundedCornerShape(2.dp))
                    .background(if (on) Bandi.ModeButton else Bandi.Card)
                    .border(BorderStroke(1.dp, if (on) Bandi.ModeButton else Bandi.Outline), RoundedCornerShape(2.dp))
                    .clickable { onSelect(o) },
                contentAlignment = Alignment.Center
            ) {
                Text(o, color = if (on) Color.White else Bandi.TextSecondary, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SliderRow(value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit,
              label: String, valueText: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row {
            Text(label, color = Bandi.TextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
            Text(valueText, color = Bandi.TimerBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaultsColors()
        )
    }
}

@Composable
private fun SliderDefaultsColors() = androidx.compose.material3.SliderDefaults.colors(
    thumbColor = Color(0xFFD5DBE3),
    activeTrackColor = Bandi.ModeButton,
    inactiveTrackColor = Bandi.Outline,
)
