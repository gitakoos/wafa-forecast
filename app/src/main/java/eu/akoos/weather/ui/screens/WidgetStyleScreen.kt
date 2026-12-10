// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import eu.akoos.weather.CityWeather
import eu.akoos.weather.R
import eu.akoos.weather.data.DEFAULT_WIDGET_COLOR
import eu.akoos.weather.data.WidgetStyle
import eu.akoos.weather.data.hsvToRgb
import eu.akoos.weather.data.hexOf
import eu.akoos.weather.data.parseHex
import eu.akoos.weather.data.rgbToHsv
import eu.akoos.weather.ui.components.ColorPickerDialog
import eu.akoos.weather.ui.components.HexField
import eu.akoos.weather.ui.components.ListRow
import eu.akoos.weather.ui.theme.Tokens

private val UNSELECTED_BORDER = 1.dp

@Composable
fun WidgetStyleScreen(
    style: WidgetStyle,
    current: CityWeather?,
    city: String?,
    onChange: ((WidgetStyle) -> WidgetStyle) -> Unit,
    onClose: () -> Unit,
) {
    var hsv by remember { mutableStateOf(rgbToHsv(style.color)) }
    var picking by remember { mutableStateOf(false) }
    if (picking) ColorPickerDialog(style.color, onPick = { rgb -> onChange { it.copy(color = rgb) } }, onDismiss = { picking = false })
    fun pick(rgb: Int) {
        hsv = rgbToHsv(rgb)
        onChange { it.copy(color = rgb) }
    }

    SettingsPage(title = stringResource(R.string.widget_style_title), onClose = onClose) {
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Tokens.radiusCard))
                .background(Brush.linearGradient(listOf(Tokens.accent, Tokens.sunset)))
                .padding(Tokens.space4),
        ) { WidgetPreview(current, city, style) }

        Group(null) {
            ListRow(onClick = { onChange { it.copy(followTheme = !it.followTheme) } }) {
                Text(stringResource(R.string.widget_follow_theme), style = Tokens.body, color = Tokens.fgPrimary, modifier = Modifier.weight(1f))
                Switch(
                    checked = style.followTheme,
                    onCheckedChange = { checked -> onChange { it.copy(followTheme = checked) } },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Tokens.fgPrimary,
                        checkedTrackColor = Tokens.accent,
                        uncheckedThumbColor = Tokens.fgMuted,
                        uncheckedTrackColor = Tokens.line,
                        uncheckedBorderColor = Tokens.line,
                    ),
                )
            }
        }

        if (!style.followTheme) {
            Group(stringResource(R.string.widget_color)) {
                Row(
                    Modifier.fillMaxWidth().padding(Tokens.space4),
                    horizontalArrangement = Arrangement.spacedBy(Tokens.space4),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ColorCircle(style.color) { picking = true }
                    HexField(style.color) { pick(it) }
                }
            }
        }

        Group(stringResource(R.string.widget_opacity)) {
            SliderRow("${style.opacity}%", style.opacity / 100f) { value -> onChange { it.copy(opacity = (value * 100).toInt()) } }
        }

        Group(null) {
            ListRow(onClick = {
                hsv = rgbToHsv(DEFAULT_WIDGET_COLOR)
                onChange { WidgetStyle() }
            }) {
                Text(stringResource(R.string.reset_widget), style = Tokens.body, color = Tokens.accent)
            }
        }
    }
}

@Composable
private fun ColorCircle(rgb: Int, onClick: () -> Unit) {
    Box(
        Modifier
            .size(Tokens.swatch)
            .clip(CircleShape)
            .background(Color(0xFF000000.toInt() or rgb))
            .border(BorderStroke(UNSELECTED_BORDER, Tokens.line), CircleShape)
            .clickable(onClick = onClick),
    )
}

@Composable
private fun SliderRow(label: String, value: Float, onValue: (Float) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = Tokens.space4, vertical = Tokens.space2)) {
        Text(label, style = Tokens.label, color = Tokens.fgMuted)
        Slider(
            value = value.coerceIn(0f, 1f),
            onValueChange = onValue,
            colors = SliderDefaults.colors(
                thumbColor = Tokens.accent,
                activeTrackColor = Tokens.accent,
                inactiveTrackColor = Tokens.line,
            ),
        )
    }
}
