// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.data

import eu.akoos.weather.sampleForecast
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class WeatherCacheTest {
    @get:Rule val folder = TemporaryFolder()

    private fun cache() = WeatherCache(File(folder.root, "forecasts"))

    @Test fun roundTripKeepsForecastAndFetchTime() {
        val cache = cache()
        val dto = sampleForecast()
        cache.write(7, CachedForecast(1234L, dto))
        val read = cache.read(7)!!
        assertEquals(1234L, read.fetchedAtMillis)
        assertEquals(dto, read.forecast)
    }

    @Test fun missingCityReadsAsNull() = assertNull(cache().read(1))

    @Test fun citiesAreCachedSeparately() {
        val cache = cache()
        cache.write(1, CachedForecast(1L, sampleForecast()))
        assertNull(cache.read(2))
    }

    @Test fun deleteRemovesTheEntry() {
        val cache = cache()
        cache.write(1, CachedForecast(1L, sampleForecast()))
        cache.delete(1)
        assertNull(cache.read(1))
    }

    @Test fun corruptEntryReadsAsNull() {
        val dir = File(folder.root, "forecasts").apply { mkdirs() }
        File(dir, "forecast_1.json").writeText("garbage")
        assertNull(cache().read(1))
    }
}
