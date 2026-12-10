// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.data

import kotlinx.serialization.Serializable
import java.io.File

@Serializable
data class CachedForecast(val fetchedAtMillis: Long, val forecast: ForecastDto)

class WeatherCache(private val dir: File) {
    fun read(cityId: Long): CachedForecast? = runCatching {
        ApiJson.decodeFromString(CachedForecast.serializer(), fileFor(cityId).readText())
    }.getOrNull()

    fun write(cityId: Long, value: CachedForecast) {
        dir.mkdirs()
        fileFor(cityId).writeText(ApiJson.encodeToString(CachedForecast.serializer(), value))
    }

    fun delete(cityId: Long) {
        fileFor(cityId).delete()
    }

    private fun fileFor(cityId: Long) = File(dir, "forecast_$cityId.json")
}
