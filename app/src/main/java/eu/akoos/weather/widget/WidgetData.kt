// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.widget

import android.content.Context
import eu.akoos.weather.data.CachedForecast
import eu.akoos.weather.data.CityRepository
import eu.akoos.weather.data.OpenMeteoClient
import eu.akoos.weather.data.WeatherCache
import eu.akoos.weather.data.isStale
import eu.akoos.weather.domain.Forecast
import eu.akoos.weather.domain.ForecastMapper
import kotlinx.coroutines.CancellationException
import okhttp3.OkHttpClient
import java.io.File

data class WidgetSnapshot(val cityName: String, val forecast: Forecast)

object WidgetData {
    private const val STALE_MS = 15 * 60 * 1000L

    suspend fun load(context: Context): WidgetSnapshot? {
        val city = CityRepository(File(context.filesDir, "cities.json")).state.value.selected ?: return null
        val cache = WeatherCache(File(context.filesDir, "forecasts"))
        var cached = cache.read(city.id)
        val stale = isStale(cached?.fetchedAtMillis, System.currentTimeMillis(), STALE_MS)
        if (stale) {
            try {
                val dto = OpenMeteoClient(OkHttpClient()).forecast(city.latitude, city.longitude)
                cached = CachedForecast(System.currentTimeMillis(), dto)
                cache.write(city.id, cached)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
        val forecast = cached?.let { runCatching { ForecastMapper.map(it.forecast) }.getOrNull() } ?: return null
        return WidgetSnapshot(city.name, forecast)
    }
}
