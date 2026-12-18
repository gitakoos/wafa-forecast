// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object Tokens {
    val bg = Color(0xFF000000)
    val surface = Color(0xFF0F0F12)
    val line = Color(0xFF222228)
    val fgPrimary = Color(0xFFFFFFFF)
    val fgMuted = Color(0xFF8E8E98)
    val accent = Color(0xFF5AB0FF)
    val sunrise = Color(0xFFFFE066)
    val sunset = Color(0xFFFF8A3D)

    val space1 = 4.dp
    val space2 = 8.dp
    val space3 = 12.dp
    val space4 = 16.dp
    val space6 = 24.dp
    val space8 = 32.dp

    val radiusCard = 16.dp
    val dot = 6.dp
    val barButton = 44.dp
    val swatch = 36.dp
    val widgetPreviewHeight = 72.dp
    val hueBarHeight = 32.dp
    val hueThumb = 12.dp
    val hexFieldWidth = 72.dp
    val pickerSquareHeight = 200.dp
    val pickerThumb = 20.dp
    val rowHeight = 56.dp
    val barHeight = 72.dp
    val statusFade = 48.dp

    val spaceHalf = 2.dp
    val hairline = 1.dp
    val thumbBorder = 2.dp
    val glyphXs = 12.dp
    val glyphSm = 18.dp
    val glyphMd = 20.dp
    val glyphLg = 22.dp
    val glyphXl = 24.dp
    val glyph2xl = 32.dp
    val glyph3xl = 40.dp
    val pillHeight = 48.dp
    val pillElevation = 14.dp
    val eyeButton = 28.dp
    val dayNameWidth = 48.dp
    val dayTempWidth = 40.dp
    val radarCardHeight = 340.dp
    val skeletonTempWidth = 160.dp
    val skeletonTempHeight = 76.dp
    val skeletonLabelWidth = 120.dp
    val skeletonLabelHeight = 20.dp
    val skeletonHourlyHeight = 172.dp
    val skeletonDailyHeight = 388.dp
    val skeletonRadarHeight = 412.dp
    val skeletonTileHeight = 104.dp
    val widgetRadius = 20.dp
    val widgetIcon = 40.dp
    val widgetTempSize = 22.sp
    val widgetCitySize = 13.sp

    val display = TextStyle(fontSize = 72.sp, fontWeight = FontWeight.Light, lineHeight = 76.sp)
    val title = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Medium, lineHeight = 22.sp)
    val body = TextStyle(fontSize = 14.sp, lineHeight = 20.sp)
    val label = TextStyle(fontSize = 13.sp, lineHeight = 17.sp)
    val caption = TextStyle(fontSize = 11.sp, lineHeight = 15.sp)
}

@Composable
fun WeatherTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Tokens.bg,
            surface = Tokens.surface,
            onBackground = Tokens.fgPrimary,
            onSurface = Tokens.fgPrimary,
            onSurfaceVariant = Tokens.fgMuted,
            primary = Tokens.accent,
            outline = Tokens.line,
        ),
        content = content,
    )
}
