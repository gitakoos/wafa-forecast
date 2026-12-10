// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.data

import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient

class OpenMeteoClient(
    private val http: OkHttpClient,
    private val forecastUrl: HttpUrl = "https://api.open-meteo.com/v1/forecast".toHttpUrl(),
    private val geocodingUrl: HttpUrl = "https://geocoding-api.open-meteo.com/v1/search".toHttpUrl(),
) {
    suspend fun forecast(latitude: Double, longitude: Double): ForecastDto {
        val url = forecastUrl.newBuilder()
            .addQueryParameter("latitude", latitude.toString())
            .addQueryParameter("longitude", longitude.toString())
            .addQueryParameter("current", CURRENT)
            .addQueryParameter("hourly", HOURLY)
            .addQueryParameter("daily", DAILY)
            .addQueryParameter("past_days", "1")
            .addQueryParameter("forecast_days", "7")
            .addQueryParameter("timezone", "auto")
            .build()
        return ApiJson.decodeFromString(ForecastDto.serializer(), http.fetchText(url))
    }

    suspend fun searchCities(query: String, language: String): List<City> {
        val url = geocodingUrl.newBuilder()
            .addQueryParameter("name", query.trim())
            .addQueryParameter("count", "8")
            .addQueryParameter("language", language)
            .build()
        val dto = ApiJson.decodeFromString(GeocodingDto.serializer(), http.fetchText(url))
        return dto.results
            .filter { it.isSettlement() }
            .map { City(it.id, it.name, it.country, it.admin1, it.latitude, it.longitude) }
            .distinctBy { Triple(it.name, it.region, it.country) }
    }

    private fun GeoResultDto.isSettlement() =
        featureCode == null || featureCode.startsWith("PPL") || featureCode.startsWith("ADM")

    private companion object {
        const val CURRENT = "temperature_2m,apparent_temperature,weather_code,is_day,relative_humidity_2m," +
            "wind_speed_10m,wind_direction_10m,wind_gusts_10m,pressure_msl,dew_point_2m,uv_index,visibility"
        const val HOURLY = "temperature_2m,weather_code,is_day,precipitation_probability"
        const val DAILY = "weather_code,temperature_2m_max,temperature_2m_min," +
            "precipitation_probability_max,precipitation_sum,sunrise,sunset"
    }
}
