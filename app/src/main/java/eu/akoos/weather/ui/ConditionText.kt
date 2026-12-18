// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import eu.akoos.weather.R
import eu.akoos.weather.domain.Condition
import kotlin.math.roundToInt

@Composable
fun conditionLabel(condition: Condition, isDay: Boolean): String = stringResource(
    when (condition) {
        Condition.Clear -> if (isDay) R.string.cond_clear_day else R.string.cond_clear_night
        Condition.PartlyCloudy -> R.string.cond_partly
        Condition.Cloudy -> R.string.cond_cloudy
        Condition.Fog -> R.string.cond_fog
        Condition.Drizzle -> R.string.cond_drizzle
        Condition.Rain -> R.string.cond_rain
        Condition.Snow -> R.string.cond_snow
        Condition.Thunder -> R.string.cond_thunder
    },
)

@Composable
fun summarySentence(condition: Condition, max: Double, min: Double, rainMm: Double): String {
    val start = stringResource(
        when (condition) {
            Condition.Clear -> R.string.sentence_clear
            Condition.PartlyCloudy -> R.string.sentence_partly
            Condition.Cloudy -> R.string.sentence_cloudy
            Condition.Fog -> R.string.sentence_fog
            Condition.Drizzle -> R.string.sentence_drizzle
            Condition.Rain -> R.string.sentence_rain
            Condition.Snow -> R.string.sentence_snow
            Condition.Thunder -> R.string.sentence_thunder
        },
    )
    val range = start + " " + stringResource(R.string.sentence_range, max.roundToInt(), min.roundToInt())
    val wet = condition == Condition.Drizzle || condition == Condition.Rain || condition == Condition.Snow || condition == Condition.Thunder
    if (!wet || rainMm < MIN_SHOWN_MM) return range
    val amount = String.format(LocalConfiguration.current.locales[0], "%.1f", rainMm)
    return range + " " + stringResource(R.string.sentence_amount, amount)
}

private const val MIN_SHOWN_MM = 0.1
