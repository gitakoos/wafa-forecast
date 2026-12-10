// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather

import eu.akoos.weather.data.CurrentDto
import eu.akoos.weather.data.DailyDto
import eu.akoos.weather.data.ForecastDto
import eu.akoos.weather.data.HourlyDto
import java.time.LocalDateTime

fun sampleForecast(now: String = "2026-12-10T09:42", firstHour: String = "2026-12-09T00:00", hours: Int = 8 * 24): ForecastDto {
    val start = LocalDateTime.parse(firstHour)
    val times = (0 until hours).map { start.plusHours(it.toLong()).toString().padEnd(16, '0').take(16) }
    return ForecastDto(
        current = CurrentDto(time = now, temperature = 5.0, apparentTemperature = 1.0, weatherCode = 3, isDay = 1),
        hourly = HourlyDto(
            time = times,
            temperature = times.indices.map { it.toDouble() },
            weatherCode = times.map { 3 },
            isDay = times.map { 1 },
            rainChance = times.indices.map { it % 100 },
        ),
        daily = DailyDto(
            time = listOf("2026-12-09", "2026-12-10", "2026-12-11"),
            weatherCode = listOf(3, 61, 0),
            max = listOf(6.0, 7.0, 8.0),
            min = listOf(1.0, 2.0, 3.0),
            rainChance = listOf(10, 80, 0),
            rainMm = listOf(0.0, 2.4, 0.0),
            sunrise = listOf("2026-12-09T07:05", "2026-12-10T07:06", "2026-12-11T07:07"),
            sunset = listOf("2026-12-09T15:55", "2026-12-10T15:54", "2026-12-11T15:54"),
        ),
    )
}
