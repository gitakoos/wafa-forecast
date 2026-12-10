// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import eu.akoos.weather.domain.Condition
import eu.akoos.weather.ui.theme.Tokens

enum class Glyph {
    Sun, Moon, PartlyDay, PartlyNight, Cloud, Fog, Drizzle, Rain, Snow, Thunder,
    Sunrise, Sunset, Umbrella, Close, Plus, List, Sliders, Check, Chevron, Grip, Eye, EyeOff, Coffee,
}

fun glyphFor(condition: Condition, isDay: Boolean): Glyph = when (condition) {
    Condition.Clear -> if (isDay) Glyph.Sun else Glyph.Moon
    Condition.PartlyCloudy -> if (isDay) Glyph.PartlyDay else Glyph.PartlyNight
    Condition.Cloudy -> Glyph.Cloud
    Condition.Fog -> Glyph.Fog
    Condition.Drizzle -> Glyph.Drizzle
    Condition.Rain -> Glyph.Rain
    Condition.Snow -> Glyph.Snow
    Condition.Thunder -> Glyph.Thunder
}

private fun path(data: String): Path = PathParser().parsePathString(data).toPath()

private object Paths {
    val cloudFull = path("M18 10h-1.26A8 8 0 1 0 9 20h9a5 5 0 0 0 0-10z")
    val cloudOpenRain = path("M20 16.58A5 5 0 0 0 18 8h-1.26A8 8 0 1 0 4 16.25")
    val cloudOpenSnow = path("M20 17.58A5 5 0 0 0 18 8h-1.26A8 8 0 1 0 4 16.25")
    val cloudOpenBolt = path("M19 16.9A5 5 0 0 0 18 7h-1.26a8 8 0 1 0-11.62 9")
    val bolt = path("M13 11l-4 6h6l-4 6")
    val moon = path("M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z")
    val moonSmall = path("M14 8.6A5.2 5.2 0 1 1 7.4 2 4 4 0 0 0 14 8.6z")
    val rain = path("M9 14l-1.6 5 M13 16l-1.6 5 M17 14l-1.6 5")
    val drizzle = path("M9 15l-1 3 M13 17l-1 3 M17 15l-1 3")
    val fog = path("M4 8h16 M4 12h16 M7 16h10 M10 20h4")
    val sunrise = path("M17 18a5 5 0 0 0-10 0 M12 2v7 M4.22 10.22l1.42 1.42 M1 18h2 M21 18h2 M18.36 11.64l1.42-1.42 M23 22H1 M8 6l4-4 4 4")
    val sunset = path("M17 18a5 5 0 0 0-10 0 M12 9v-7 M4.22 10.22l1.42 1.42 M1 18h2 M21 18h2 M18.36 11.64l1.42-1.42 M23 22H1 M16 5l-4 4-4-4")
    val umbrella = path("M22 12a10.06 10.06 1 0 0-20 0z M12 12v8a2 2 0 0 0 4 0 M12 2v1")
    val close = path("M18 6L6 18 M6 6l12 12")
    val plus = path("M12 5v14 M5 12h14")
    val chevron = path("M7 10l5 5 5-5")
    val grip = path("M6 9h12 M6 15h12")
    val coffee = path("M18 8h1a4 4 0 0 1 0 8h-1 M2 8h16v9a4 4 0 0 1-4 4H6a4 4 0 0 1-4-4V8z M6 1v3 M10 1v3 M14 1v3")
    val eye = path("M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z M12 9a3 3 0 1 0 0 6 3 3 0 0 0 0-6z")
    val eyeOff = path("M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94 M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19 M14.12 14.12a3 3 0 1 1-4.24-4.24 M1 1l22 22")
    val check = path("M5 12.5l4.5 4.5L19 7.5")
    val list = path("M9 6h11 M9 12h11 M9 18h11 M4 6h.01 M4 12h.01 M4 18h.01")
    val sliders = path("M4 7h9 M17 7h3 M4 17h3 M11 17h9 M15 4.5v5 M9 14.5v5")
    val sun = path("M12 7.6a4.4 4.4 0 1 0 0 8.8a4.4 4.4 0 1 0 0-8.8z M19.20 12.00L21.40 12.00 M17.09 17.09L18.65 18.65 M12.00 19.20L12.00 21.40 M6.91 17.09L5.35 18.65 M4.80 12.00L2.60 12.00 M6.91 6.91L5.35 5.35 M12.00 4.80L12.00 2.60 M17.09 6.91L18.65 5.35")
}

@Composable
fun WeatherGlyph(
    glyph: Glyph,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    color: Color = Tokens.fgPrimary,
    accent: Color = Tokens.accent,
) {
    Canvas(modifier.size(size)) {
        val scale = this.size.minDimension / 24f
        withTransform({ scale(scale, scale, Offset.Zero) }) {
            drawGlyph(glyph, color, accent)
        }
    }
}

private val stroke = Stroke(width = 1.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)

private fun DrawScope.line(path: Path, color: Color) = drawPath(path, color, style = stroke)

private fun DrawScope.filledCloud(color: Color) {
    drawPath(Paths.cloudFull, Tokens.bg, style = Fill)
    line(Paths.cloudFull, color)
}

private fun DrawScope.drawGlyph(glyph: Glyph, color: Color, accent: Color) {
    when (glyph) {
        Glyph.Sun -> {
            line(Paths.sun, color)
        }
        Glyph.Moon -> line(Paths.moon, color)
        Glyph.PartlyDay -> {
            withTransform({ translate(0.8f, 0.8f); scale(0.6f, 0.6f, Offset.Zero) }) { drawGlyph(Glyph.Sun, color, accent) }
            withTransform({ translate(7f, 8f); scale(0.72f, 0.72f, Offset.Zero) }) { filledCloud(color) }
        }
        Glyph.PartlyNight -> {
            line(Paths.moonSmall, color)
            withTransform({ translate(7f, 8f); scale(0.72f, 0.72f, Offset.Zero) }) { filledCloud(color) }
        }
        Glyph.Cloud -> filledCloud(color)
        Glyph.Fog -> line(Paths.fog, color)
        Glyph.Drizzle -> {
            line(Paths.cloudOpenRain, color)
            line(Paths.drizzle, accent)
        }
        Glyph.Rain -> {
            line(Paths.cloudOpenRain, color)
            line(Paths.rain, accent)
        }
        Glyph.Snow -> {
            line(Paths.cloudOpenSnow, color)
            listOf(8f to 16f, 8f to 20f, 12f to 18f, 12f to 22f, 16f to 16f, 16f to 20f).forEach { (x, y) ->
                drawLine(color, Offset(x, y), Offset(x + 0.01f, y), strokeWidth = 2f, cap = StrokeCap.Round)
            }
        }
        Glyph.Thunder -> {
            line(Paths.cloudOpenBolt, color)
            line(Paths.bolt, color)
        }
        Glyph.Sunrise -> line(Paths.sunrise, color)
        Glyph.Sunset -> line(Paths.sunset, color)
        Glyph.Umbrella -> line(Paths.umbrella, accent)
        Glyph.Close -> line(Paths.close, color)
        Glyph.Plus -> line(Paths.plus, color)
        Glyph.List -> line(Paths.list, color)
        Glyph.Sliders -> line(Paths.sliders, color)
        Glyph.Check -> line(Paths.check, color)
        Glyph.Chevron -> line(Paths.chevron, color)
        Glyph.Grip -> line(Paths.grip, color)
        Glyph.Eye -> line(Paths.eye, color)
        Glyph.EyeOff -> line(Paths.eyeOff, color)
        Glyph.Coffee -> line(Paths.coffee, color)
    }
}
