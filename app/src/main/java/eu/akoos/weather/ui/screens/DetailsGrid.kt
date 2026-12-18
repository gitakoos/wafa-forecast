// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import eu.akoos.weather.R
import eu.akoos.weather.data.Card
import eu.akoos.weather.domain.CurrentConditions
import eu.akoos.weather.ui.components.StatTile
import eu.akoos.weather.ui.compassIndex
import eu.akoos.weather.ui.degrees
import kotlin.math.roundToInt

@Composable
fun DetailTile(current: CurrentConditions, card: Card, modifier: Modifier = Modifier) {
    val none = stringResource(R.string.none)
    val compass = stringArrayResource(R.array.compass)
    val uv = current.uvIndex
    val wind = current.windSpeed
    val gusts = current.windGusts
    val tiles = mapOf(
        Card.Uv to Tile(
            stringResource(R.string.detail_uv),
            uv?.let { "%.1f".format(it) } ?: none,
            uv?.let { stringResource(uvLevel(it)) },
        ),
        Card.Wind to Tile(
            stringResource(R.string.detail_wind),
            wind?.let { stringResource(R.string.unit_kmh, it.roundToInt()) } ?: none,
            listOfNotNull(
                current.windDirection?.let { compass[compassIndex(it)] },
                gusts?.let { stringResource(R.string.gusts, it.roundToInt()) },
            ).joinToString(" · ").ifEmpty { null },
        ),
        Card.DewPoint to Tile(stringResource(R.string.detail_dew_point), current.dewPoint?.degrees() ?: none, null),
        Card.Pressure to Tile(
            stringResource(R.string.detail_pressure),
            current.pressure?.let { stringResource(R.string.unit_hpa, it.roundToInt()) } ?: none,
            null,
        ),
        Card.Visibility to Tile(
            stringResource(R.string.detail_visibility),
            current.visibilityMeters?.let { stringResource(R.string.unit_km, it / METERS_PER_KM) } ?: none,
            null,
        ),
        Card.Humidity to Tile(
            stringResource(R.string.detail_humidity),
            current.humidity?.let { "${it.roundToInt()}%" } ?: none,
            null,
        ),
    )
    tiles[card]?.let { StatTile(it.label, it.value, it.sub, modifier) }
}

private data class Tile(val label: String, val value: String, val sub: String?)

private const val METERS_PER_KM = 1000.0

private fun uvLevel(uv: Double): Int = when {
    uv < 3 -> R.string.uv_low
    uv < 6 -> R.string.uv_moderate
    uv < 8 -> R.string.uv_high
    uv < 11 -> R.string.uv_very_high
    else -> R.string.uv_extreme
}
