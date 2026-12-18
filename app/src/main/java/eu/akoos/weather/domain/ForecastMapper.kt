// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.domain

import eu.akoos.weather.data.ForecastDto
import java.time.LocalDate
import java.time.LocalDateTime

object ForecastMapper {
    const val HOURS = 24

    fun map(dto: ForecastDto): Forecast {
        val c = dto.current
        val now = LocalDateTime.parse(c.time)
        val current = CurrentConditions(
            time = now,
            temperature = c.temperature,
            feelsLike = c.apparentTemperature,
            condition = conditionOf(c.weatherCode),
            isDay = c.isDay == 1,
            humidity = c.humidity,
            windSpeed = c.windSpeed,
            windDirection = c.windDirection,
            windGusts = c.windGusts,
            pressure = c.pressure,
            dewPoint = c.dewPoint,
            uvIndex = c.uvIndex,
            visibilityMeters = c.visibility,
        )
        val daily = mapDaily(dto)
        return Forecast(current, mapHourly(dto, now, daily), daily)
    }

    private fun mapDaily(dto: ForecastDto): List<DailyEntry> {
        val d = dto.daily
        return d.time.indices.mapNotNull { i ->
            val max = d.max.getOrNull(i) ?: return@mapNotNull null
            val min = d.min.getOrNull(i) ?: return@mapNotNull null
            DailyEntry(
                date = LocalDate.parse(d.time[i]),
                condition = conditionOf(d.weatherCode.getOrNull(i) ?: 3),
                max = max,
                min = min,
                rainChance = d.rainChance.getOrNull(i) ?: 0,
                rainMm = d.rainMm.getOrNull(i) ?: 0.0,
                sunrise = d.sunrise.getOrNull(i)?.let(LocalDateTime::parse),
                sunset = d.sunset.getOrNull(i)?.let(LocalDateTime::parse),
            )
        }
    }

    private fun mapHourly(dto: ForecastDto, now: LocalDateTime, daily: List<DailyEntry>): List<HourlyEntry> {
        val h = dto.hourly
        val hours = h.time.indices.mapNotNull { i ->
            val time = LocalDateTime.parse(h.time[i])
            if (!time.isAfter(now)) return@mapNotNull null
            val temperature = h.temperature.getOrNull(i) ?: return@mapNotNull null
            HourlyEntry.Hour(
                time = time,
                temperature = temperature,
                condition = conditionOf(h.weatherCode.getOrNull(i) ?: 3),
                isDay = (h.isDay.getOrNull(i) ?: 1) == 1,
                rainChance = h.rainChance.getOrNull(i) ?: 0,
            )
        }.take(HOURS)
        val last = hours.lastOrNull()?.time ?: return emptyList()
        val sunEvents = daily.flatMap { day ->
            listOfNotNull(
                day.sunrise?.let { HourlyEntry.Sun(it, rising = true) },
                day.sunset?.let { HourlyEntry.Sun(it, rising = false) },
            )
        }.filter { it.time.isAfter(now) && !it.time.isAfter(last) }
        return (hours + sunEvents).sortedBy { it.time }
    }
}
