// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.data

import kotlinx.serialization.Serializable
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient

@Serializable
data class RadarFrame(val epochSeconds: Long, val path: String)

@Serializable
data class RadarFrames(val host: String, val frames: List<RadarFrame>)

class RainViewerClient(
    private val http: OkHttpClient,
    private val indexUrl: HttpUrl = "https://api.rainviewer.com/public/weather-maps.json".toHttpUrl(),
) {
    suspend fun frames(): RadarFrames {
        val dto = ApiJson.decodeFromString(RadarIndexDto.serializer(), http.fetchText(indexUrl))
        val frames = (dto.radar.past + dto.radar.nowcast)
            .sortedBy { it.time }
            .takeLast(MAX_FRAMES)
            .map { RadarFrame(it.time, it.path) }
        return RadarFrames(dto.host, frames)
    }

    private companion object {
        const val MAX_FRAMES = 8
    }
}
