// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.domain

import java.time.LocalDate
import java.time.LocalDateTime

enum class Condition { Clear, PartlyCloudy, Cloudy, Fog, Drizzle, Rain, Snow, Thunder }

fun conditionOf(wmoCode: Int): Condition = when (wmoCode) {
    0, 1 -> Condition.Clear
    2 -> Condition.PartlyCloudy
    3 -> Condition.Cloudy
    45, 48 -> Condition.Fog
    51, 53, 55, 56, 57 -> Condition.Drizzle
    61, 63, 65, 66, 67, 80, 81, 82 -> Condition.Rain
    71, 73, 75, 77, 85, 86 -> Condition.Snow
    95, 96, 99 -> Condition.Thunder
    else -> Condition.Cloudy
}

data class CurrentConditions(
    val time: LocalDateTime,
    val temperature: Double,
    val feelsLike: Double,
    val condition: Condition,
    val isDay: Boolean,
    val humidity: Double?,
    val windSpeed: Double?,
    val windDirection: Double?,
    val windGusts: Double?,
    val pressure: Double?,
    val dewPoint: Double?,
    val uvIndex: Double?,
    val visibilityMeters: Double?,
)

sealed interface HourlyEntry {
    val time: LocalDateTime

    data class Hour(
        override val time: LocalDateTime,
        val temperature: Double,
        val condition: Condition,
        val isDay: Boolean,
        val rainChance: Int,
    ) : HourlyEntry

    data class Sun(override val time: LocalDateTime, val rising: Boolean) : HourlyEntry
}

data class DailyEntry(
    val date: LocalDate,
    val condition: Condition,
    val max: Double,
    val min: Double,
    val rainChance: Int,
    val rainMm: Double,
    val sunrise: LocalDateTime?,
    val sunset: LocalDateTime?,
)

data class Forecast(
    val current: CurrentConditions,
    val hourly: List<HourlyEntry>,
    val daily: List<DailyEntry>,
) {
    val today: DailyEntry? get() = daily.firstOrNull { it.date == current.time.toLocalDate() }
}
