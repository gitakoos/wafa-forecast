// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import eu.akoos.weather.R
import eu.akoos.weather.data.hexOf
import eu.akoos.weather.data.hsvToRgb
import eu.akoos.weather.data.parseHex
import eu.akoos.weather.data.rgbToHsv
import eu.akoos.weather.ui.theme.Tokens

private const val FULL_HUE = 360f
private const val HEX_LENGTH = 6
private val THUMB_BORDER = 2.dp
private val HUE_STOPS = listOf(0f, 60f, 120f, 180f, 240f, 300f, 360f).map { rgbColor(hsvToRgb(it, 1f, 1f)) }

private fun rgbColor(rgb: Int) = Color(0xFF000000.toInt() or rgb)

@Composable
fun ColorPickerDialog(initial: Int, onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    var hsv by remember { mutableStateOf(rgbToHsv(initial)) }
    fun set(next: FloatArray) {
        hsv = next
        onPick(hsvToRgb(next[0], next[1], next[2]))
    }
    val rgb = hsvToRgb(hsv[0], hsv[1], hsv[2])

    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .clip(RoundedCornerShape(Tokens.radiusCard))
                .background(Tokens.surface)
                .padding(Tokens.space4),
            verticalArrangement = Arrangement.spacedBy(Tokens.space4),
        ) {
            SaturationValueSquare(hsv) { s, v -> set(floatArrayOf(hsv[0], s, v)) }
            HueBar(hsv[0]) { set(floatArrayOf(it, hsv[1], hsv[2])) }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Tokens.space3)) {
                Box(Modifier.size(Tokens.swatch).clip(CircleShape).background(rgbColor(rgb)).border(1.dp, Tokens.line, CircleShape))
                HexField(rgb) { set(rgbToHsv(it)) }
                Box(Modifier.weight(1f))
                Text(
                    stringResource(R.string.done),
                    style = Tokens.body,
                    color = Tokens.accent,
                    modifier = Modifier.clickable(onClick = onDismiss).padding(Tokens.space2),
                )
            }
        }
    }
}

@Composable
private fun SaturationValueSquare(hsv: FloatArray, onChange: (Float, Float) -> Unit) {
    var size by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    val latest by rememberUpdatedState(onChange)
    val density = LocalDensity.current
    fun pick(x: Float, y: Float) = latest(
        (x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f),
        1f - (y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f),
    )
    Box(
        Modifier
            .fillMaxWidth()
            .height(Tokens.pickerSquareHeight)
            .clip(RoundedCornerShape(Tokens.radiusCard))
            .background(Brush.horizontalGradient(listOf(Color.White, rgbColor(hsvToRgb(hsv[0], 1f, 1f)))))
            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
            .onSizeChanged { size = it }
            .pointerInput(Unit) { detectTapGestures { pick(it.x, it.y) } }
            .pointerInput(Unit) { detectDragGestures { change, _ -> pick(change.position.x, change.position.y) } },
    ) {
        val thumb = Tokens.pickerThumb
        with(density) {
            Box(
                Modifier
                    .offset(x = (size.width * hsv[1]).toDp() - thumb / 2, y = (size.height * (1f - hsv[2])).toDp() - thumb / 2)
                    .size(thumb)
                    .border(THUMB_BORDER, Color.White, CircleShape),
            )
        }
    }
}

@Composable
private fun HueBar(hue: Float, onHue: (Float) -> Unit) {
    var width by remember { mutableIntStateOf(0) }
    val latest by rememberUpdatedState(onHue)
    val thumb = Tokens.hueThumb
    val density = LocalDensity.current
    fun at(x: Float) = (x / width.coerceAtLeast(1)).coerceIn(0f, 1f) * FULL_HUE
    Box(
        Modifier
            .fillMaxWidth()
            .height(Tokens.hueBarHeight)
            .clip(RoundedCornerShape(Tokens.radiusCard))
            .background(Brush.horizontalGradient(HUE_STOPS))
            .onSizeChanged { width = it.width }
            .pointerInput(Unit) { detectTapGestures { latest(at(it.x)) } }
            .pointerInput(Unit) { detectHorizontalDragGestures { change, _ -> latest(at(change.position.x)) } },
    ) {
        val barWidth: Dp = with(density) { width.toDp() }
        val x = (barWidth * (hue / FULL_HUE) - thumb / 2).coerceIn(0.dp, maxOf(0.dp, barWidth - thumb))
        Box(
            Modifier
                .offset(x = x)
                .width(thumb)
                .fillMaxHeight()
                .border(THUMB_BORDER, Color.White, RoundedCornerShape(Tokens.radiusCard)),
        )
    }
}

@Composable
fun HexField(rgb: Int, onPick: (Int) -> Unit) {
    var text by remember(rgb) { mutableStateOf(hexOf(rgb)) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("#", style = Tokens.body, color = Tokens.fgMuted)
        BasicTextField(
            value = text,
            onValueChange = { raw ->
                val clean = raw.filter { it.isDigit() || it.lowercaseChar() in 'a'..'f' }.take(HEX_LENGTH).uppercase()
                text = clean
                parseHex(clean)?.let(onPick)
            },
            singleLine = true,
            textStyle = Tokens.body.copy(color = Tokens.fgPrimary),
            cursorBrush = SolidColor(Tokens.accent),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
            modifier = Modifier.width(Tokens.hexFieldWidth),
        )
    }
}
