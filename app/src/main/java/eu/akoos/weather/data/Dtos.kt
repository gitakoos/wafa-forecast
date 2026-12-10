// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ForecastDto(
    val current: CurrentDto,
    val hourly: HourlyDto,
    val daily: DailyDto,
)

@Serializable
data class CurrentDto(
    val time: String,
    @SerialName("temperature_2m") val temperature: Double,
    @SerialName("apparent_temperature") val apparentTemperature: Double,
    @SerialName("weather_code") val weatherCode: Int,
    @SerialName("is_day") val isDay: Int = 1,
    @SerialName("relative_humidity_2m") val humidity: Double? = null,
    @SerialName("wind_speed_10m") val windSpeed: Double? = null,
    @SerialName("wind_direction_10m") val windDirection: Double? = null,
    @SerialName("wind_gusts_10m") val windGusts: Double? = null,
    @SerialName("pressure_msl") val pressure: Double? = null,
    @SerialName("dew_point_2m") val dewPoint: Double? = null,
    @SerialName("uv_index") val uvIndex: Double? = null,
    val visibility: Double? = null,
)

@Serializable
data class HourlyDto(
    val time: List<String> = emptyList(),
    @SerialName("temperature_2m") val temperature: List<Double?> = emptyList(),
    @SerialName("weather_code") val weatherCode: List<Int?> = emptyList(),
    @SerialName("is_day") val isDay: List<Int?> = emptyList(),
    @SerialName("precipitation_probability") val rainChance: List<Int?> = emptyList(),
)

@Serializable
data class DailyDto(
    val time: List<String> = emptyList(),
    @SerialName("weather_code") val weatherCode: List<Int?> = emptyList(),
    @SerialName("temperature_2m_max") val max: List<Double?> = emptyList(),
    @SerialName("temperature_2m_min") val min: List<Double?> = emptyList(),
    @SerialName("precipitation_probability_max") val rainChance: List<Int?> = emptyList(),
    @SerialName("precipitation_sum") val rainMm: List<Double?> = emptyList(),
    val sunrise: List<String?> = emptyList(),
    val sunset: List<String?> = emptyList(),
)

@Serializable
data class City(
    val id: Long,
    val name: String,
    val country: String? = null,
    val region: String? = null,
    val latitude: Double,
    val longitude: Double,
)

@Serializable
internal data class GeocodingDto(val results: List<GeoResultDto> = emptyList())

@Serializable
internal data class GeoResultDto(
    val id: Long,
    val name: String,
    val country: String? = null,
    val admin1: String? = null,
    @SerialName("feature_code") val featureCode: String? = null,
    val latitude: Double,
    val longitude: Double,
)

@Serializable
internal data class RadarIndexDto(val host: String, val radar: RadarDto = RadarDto())

@Serializable
internal data class RadarDto(
    val past: List<RadarFrameDto> = emptyList(),
    val nowcast: List<RadarFrameDto> = emptyList(),
)

@Serializable
internal data class RadarFrameDto(val time: Long, val path: String)
