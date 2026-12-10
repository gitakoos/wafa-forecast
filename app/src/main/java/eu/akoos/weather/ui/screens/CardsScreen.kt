// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import eu.akoos.weather.R
import eu.akoos.weather.data.Card
import eu.akoos.weather.data.CardLayout
import eu.akoos.weather.ui.theme.Tokens

@Composable
fun CardsScreen(
    cityName: String,
    layout: CardLayout,
    onMove: (Card, Int) -> Unit,
    onSetHidden: (Card, Boolean) -> Unit,
    onClose: () -> Unit,
) {
    SettingsPage(title = cityName, onClose = onClose) {
        Group(stringResource(R.string.customize_cards)) {
            ReorderableColumn(
                items = layout.normalized().order,
                key = { it },
                onMove = onMove,
            ) { card, handle ->
                val shown = card !in layout.hidden
                GripHandle(handle)
                Text(
                    stringResource(cardLabel(card)),
                    style = Tokens.body,
                    color = if (shown) Tokens.fgPrimary else Tokens.fgMuted,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = shown,
                    onCheckedChange = { onSetHidden(card, !it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Tokens.fgPrimary,
                        checkedTrackColor = Tokens.accent,
                        uncheckedThumbColor = Tokens.fgMuted,
                        uncheckedTrackColor = Tokens.line,
                        uncheckedBorderColor = Tokens.line,
                    ),
                    modifier = Modifier.padding(end = Tokens.space4),
                )
            }
        }
    }
}

internal fun cardLabel(card: Card): Int = when (card) {
    Card.Hourly -> R.string.card_hourly
    Card.Daily -> R.string.daily_title
    Card.Radar -> R.string.radar_title
    Card.Uv -> R.string.detail_uv
    Card.Wind -> R.string.detail_wind
    Card.DewPoint -> R.string.detail_dew_point
    Card.Pressure -> R.string.detail_pressure
    Card.Visibility -> R.string.detail_visibility
    Card.Humidity -> R.string.detail_humidity
}
