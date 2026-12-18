// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.domain

import eu.akoos.weather.sampleForecast
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class ForecastMapperTest {
    private val forecast = ForecastMapper.map(sampleForecast())

    @Test fun hourlyStartsAtNextFullHour() {
        val first = forecast.hourly.first()
        assertEquals(LocalDateTime.parse("2026-12-10T10:00"), first.time)
    }

    @Test fun hourlySkipsTheCurrentHour() {
        assertTrue(forecast.hourly.none { it.time == LocalDateTime.parse("2026-12-10T09:00") })
    }

    @Test fun hourlyShowsTwentyFourHours() {
        assertEquals(24, forecast.hourly.count { it is HourlyEntry.Hour })
    }

    @Test fun exactHourBoundaryIsExcludedFromTheList() {
        val onTheHour = ForecastMapper.map(sampleForecast(now = "2026-12-10T10:00"))
        assertEquals(LocalDateTime.parse("2026-12-10T11:00"), onTheHour.hourly.first().time)
    }

    @Test fun sunsetAppearsBetweenTheSurroundingHours() {
        val order = forecast.hourly.map { it.time.toString() + if (it is HourlyEntry.Sun) "*" else "" }
        val sunset = order.indexOf("2026-12-10T15:54*")
        assertEquals("2026-12-10T15:00", order[sunset - 1])
        assertEquals("2026-12-10T16:00", order[sunset + 1])
    }

    @Test fun sunriseOfTomorrowIsMarkedAsRising() {
        val sun = forecast.hourly.filterIsInstance<HourlyEntry.Sun>().first { it.time.dayOfMonth == 11 }
        assertTrue(sun.rising)
    }

    @Test fun sunEventsOutsideTheWindowAreLeftOut() {
        val times = forecast.hourly.filterIsInstance<HourlyEntry.Sun>().map { it.time }
        assertTrue(times.none { it.dayOfMonth == 9 })
    }

    @Test fun todayIsFoundByCurrentDate() {
        assertEquals(LocalDate.parse("2026-12-10"), forecast.today?.date)
        assertEquals(Condition.Rain, forecast.today?.condition)
    }

    @Test fun dailyRainAmountIsCopied() {
        assertEquals(2.4, forecast.today?.rainMm ?: -1.0, 0.0)
    }

    @Test fun dailyKeepsYesterdayFirst() {
        assertEquals(LocalDate.parse("2026-12-09"), forecast.daily.first().date)
    }

    @Test fun currentConditionsAreCopied() {
        assertEquals(5.0, forecast.current.temperature, 0.0)
        assertEquals(Condition.Cloudy, forecast.current.condition)
    }

    @Test fun missingTemperatureHoursAreDropped() {
        val dto = sampleForecast()
        val broken = dto.copy(hourly = dto.hourly.copy(temperature = dto.hourly.temperature.mapIndexed { i, t -> if (i == 34) null else t }))
        val mapped = ForecastMapper.map(broken)
        assertTrue(mapped.hourly.none { it.time == LocalDateTime.parse("2026-12-10T10:00") })
    }

    @Test fun emptyHourlyGivesEmptyList() {
        val dto = sampleForecast(hours = 0)
        assertTrue(ForecastMapper.map(dto).hourly.isEmpty())
    }
}
