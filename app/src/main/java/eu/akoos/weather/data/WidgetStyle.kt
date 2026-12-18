// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable
import java.io.File
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

const val WIDGET_STYLE_FILE = "widget_style.json"
const val DEFAULT_WIDGET_COLOR = 0x2C2C31
const val DEFAULT_WIDGET_OPACITY = 85

const val LIGHT_TEXT = 0xFFFFFFFF.toInt()
const val DARK_TEXT = 0xFF111114.toInt()
const val THEME_LIGHT_COLOR = 0xE9E9EE
const val THEME_DARK_COLOR = 0x1C1C1F
private const val MUTED_ALPHA = 0xB3

fun mutedOf(text: Int): Int = (text and 0xFFFFFF) or (MUTED_ALPHA shl 24)
private const val LIGHT_LUMINANCE = 0.55f

@Serializable
data class WidgetStyle(
    val color: Int = DEFAULT_WIDGET_COLOR,
    val opacity: Int = DEFAULT_WIDGET_OPACITY,
    val followTheme: Boolean = false,
) {
    val backgroundArgb: Int get() = withOpacity(color, opacity)
    val textArgb: Int get() = if (isLight(color)) DARK_TEXT else LIGHT_TEXT
    val mutedArgb: Int get() = mutedOf(textArgb)
}

fun withOpacity(rgb: Int, percent: Int): Int {
    val alpha = (percent.coerceIn(0, 100) * 255 / 100.0).roundToInt()
    return (alpha shl 24) or (rgb and 0xFFFFFF)
}

fun isLight(rgb: Int): Boolean {
    val r = (rgb shr 16) and 0xFF
    val g = (rgb shr 8) and 0xFF
    val b = rgb and 0xFF
    return (0.2126f * r + 0.7152f * g + 0.0722f * b) / 255f > LIGHT_LUMINANCE
}

fun hsvToRgb(hue: Float, saturation: Float, value: Float): Int {
    val h = ((hue % 360f) + 360f) % 360f
    val c = value * saturation
    val x = c * (1 - abs((h / 60f) % 2 - 1))
    val m = value - c
    val (r, g, b) = when {
        h < 60 -> Triple(c, x, 0f)
        h < 120 -> Triple(x, c, 0f)
        h < 180 -> Triple(0f, c, x)
        h < 240 -> Triple(0f, x, c)
        h < 300 -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    fun channel(v: Float) = ((v + m) * 255f).roundToInt().coerceIn(0, 255)
    return (channel(r) shl 16) or (channel(g) shl 8) or channel(b)
}

fun hexOf(rgb: Int): String = "%06X".format(rgb and 0xFFFFFF)

fun parseHex(text: String): Int? = text.removePrefix("#").takeIf { it.length == 6 }?.toIntOrNull(16)

fun rgbToHsv(rgb: Int): FloatArray {
    val r = ((rgb shr 16) and 0xFF) / 255f
    val g = ((rgb shr 8) and 0xFF) / 255f
    val b = (rgb and 0xFF) / 255f
    val top = max(r, max(g, b))
    val delta = top - min(r, min(g, b))
    val hue = when {
        delta == 0f -> 0f
        top == r -> 60f * (((g - b) / delta) % 6)
        top == g -> 60f * ((b - r) / delta + 2)
        else -> 60f * ((r - g) / delta + 4)
    }
    return floatArrayOf((hue + 360f) % 360f, if (top == 0f) 0f else delta / top, top)
}

class WidgetStyleRepository(private val file: File) {
    private val _state = MutableStateFlow(load())
    val state: StateFlow<WidgetStyle> = _state

    @Synchronized
    fun update(change: (WidgetStyle) -> WidgetStyle) {
        val style = change(_state.value).let { it.copy(opacity = it.opacity.coerceIn(0, 100), color = it.color and 0xFFFFFF) }
        _state.value = style
        file.parentFile?.mkdirs()
        file.writeText(ApiJson.encodeToString(WidgetStyle.serializer(), style))
    }

    private fun load(): WidgetStyle = runCatching {
        ApiJson.decodeFromString(WidgetStyle.serializer(), file.readText())
    }.getOrDefault(WidgetStyle())
}
