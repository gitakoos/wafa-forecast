// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import eu.akoos.weather.R
import eu.akoos.weather.domain.DailyEntry
import eu.akoos.weather.ui.components.WeatherCard
import eu.akoos.weather.ui.components.WeatherGlyph
import eu.akoos.weather.ui.components.glyphFor
import eu.akoos.weather.ui.degrees
import eu.akoos.weather.ui.theme.Tokens
import java.time.LocalDate
import java.time.format.TextStyle

@Composable
fun DailyCard(days: List<DailyEntry>, today: LocalDate, modifier: Modifier = Modifier) {
    WeatherCard(modifier, label = stringResource(R.string.daily_title)) {
        Column(verticalArrangement = Arrangement.spacedBy(Tokens.space3)) {
            days.take(CARD_DAYS).forEach { day -> DayRow(day, today) }
        }
    }
}

private const val CARD_DAYS = 8

@Composable
private fun DayRow(day: DailyEntry, today: LocalDate) {
    val locale = LocalConfiguration.current.locales[0]
    val past = day.date.isBefore(today)
    val name = when (day.date) {
        today.minusDays(1) -> stringResource(R.string.yesterday)
        today -> stringResource(R.string.today)
        else -> day.date.dayOfWeek.getDisplayName(TextStyle.FULL, locale).replaceFirstChar { it.uppercase(locale) }
    }
    val nameColor = if (past) Tokens.fgMuted else Tokens.fgPrimary
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(name, style = Tokens.body, color = nameColor, modifier = Modifier.weight(1f))
        WeatherGlyph(glyphFor(day.condition, isDay = true), size = Tokens.glyphMd)
        Text(
            if (day.rainChance > 0) "${day.rainChance}%" else "",
            style = Tokens.label,
            color = Tokens.accent,
            textAlign = TextAlign.End,
            modifier = Modifier.width(Tokens.dayNameWidth).padding(end = Tokens.space2),
        )
        Text(day.min.degrees(), style = Tokens.body, color = Tokens.fgMuted, textAlign = TextAlign.End, modifier = Modifier.width(Tokens.dayTempWidth))
        Text(day.max.degrees(), style = Tokens.body, color = nameColor, textAlign = TextAlign.End, modifier = Modifier.width(Tokens.dayTempWidth))
    }
}
