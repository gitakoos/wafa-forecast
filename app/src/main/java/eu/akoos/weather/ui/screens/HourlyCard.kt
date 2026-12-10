// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import eu.akoos.weather.R
import eu.akoos.weather.domain.Forecast
import eu.akoos.weather.domain.HourlyEntry
import eu.akoos.weather.ui.components.Glyph
import eu.akoos.weather.ui.components.WeatherCard
import eu.akoos.weather.ui.components.WeatherGlyph
import eu.akoos.weather.ui.components.glyphFor
import eu.akoos.weather.ui.degrees
import eu.akoos.weather.ui.hourMinute
import eu.akoos.weather.ui.summarySentence
import eu.akoos.weather.ui.theme.Tokens

private const val RAIN_HIGHLIGHT_PERCENT = 30

@Composable
fun HourlyCard(forecast: Forecast, modifier: Modifier = Modifier) {
    WeatherCard(modifier) {
        forecast.today?.let { today ->
            Text(
                summarySentence(today.condition, today.max, today.min, today.rainMm),
                style = Tokens.body,
                color = Tokens.fgPrimary,
            )
            Spacer(Modifier.height(Tokens.space4))
        }
        val listState = rememberLazyListState()
        BoxWithConstraints {
            val gap = Tokens.space2
            val itemWidth = maxWidth / VISIBLE_ITEMS - gap
            LazyRow(
                state = listState,
                modifier = Modifier.horizontalFade(listState),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                items(forecast.hourly, key = { it.time.toString() + it::class.simpleName }) { entry ->
                    when (entry) {
                        is HourlyEntry.Hour -> HourColumn(entry, itemWidth)
                        is HourlyEntry.Sun -> SunColumn(entry, itemWidth)
                    }
                }
            }
        }
    }
}

private const val VISIBLE_ITEMS = 6.45f

@Composable
private fun HourColumn(hour: HourlyEntry.Hour, width: Dp) {
    Column(Modifier.width(width), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(hour.time.hourMinute(), style = Tokens.caption, color = Tokens.fgMuted)
        Spacer(Modifier.height(Tokens.space2))
        WeatherGlyph(glyphFor(hour.condition, hour.isDay), size = 22.dp)
        Spacer(Modifier.height(Tokens.space2))
        Text(hour.temperature.degrees(), style = Tokens.body, color = Tokens.fgPrimary)
        Spacer(Modifier.height(Tokens.space2))
        Row(verticalAlignment = Alignment.CenterVertically) {
            WeatherGlyph(Glyph.Umbrella, size = 12.dp)
            Spacer(Modifier.width(2.dp))
            Text(
                "${hour.rainChance}%",
                style = Tokens.caption,
                maxLines = 1,
                softWrap = false,
                color = if (hour.rainChance >= RAIN_HIGHLIGHT_PERCENT) Tokens.accent else Tokens.fgMuted,
            )
        }
    }
}

@Composable
private fun SunColumn(sun: HourlyEntry.Sun, width: Dp) {
    Column(Modifier.width(width), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(sun.time.hourMinute(), style = Tokens.caption, color = Tokens.fgMuted)
        Spacer(Modifier.height(Tokens.space2))
        val tint = if (sun.rising) Tokens.sunrise else Tokens.sunset
        WeatherGlyph(if (sun.rising) Glyph.Sunrise else Glyph.Sunset, size = 22.dp, color = tint)
        Spacer(Modifier.height(Tokens.space2))
        Text(
            stringResource(if (sun.rising) R.string.sunrise else R.string.sunset),
            style = Tokens.caption,
            color = tint,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.wrapContentWidth(unbounded = true),
        )
    }
}

private val FadeWidth = 24.dp

private fun Modifier.horizontalFade(state: LazyListState): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val width = FadeWidth.toPx()
        if (state.canScrollForward) {
            drawRect(
                brush = Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), startX = size.width - width, endX = size.width),
                topLeft = Offset(size.width - width, 0f),
                size = Size(width, size.height),
                blendMode = BlendMode.DstIn,
            )
        }
        if (state.canScrollBackward) {
            drawRect(
                brush = Brush.horizontalGradient(listOf(Color.Transparent, Color.Black), startX = 0f, endX = width),
                size = Size(width, size.height),
                blendMode = BlendMode.DstIn,
            )
        }
    }
