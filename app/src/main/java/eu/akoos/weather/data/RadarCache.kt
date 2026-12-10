// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.data

import kotlinx.serialization.Serializable
import java.io.File

@Serializable
data class CachedRadar(val fetchedAtMillis: Long, val frames: RadarFrames)

class RadarCache(private val file: File) {
    fun read(): CachedRadar? = runCatching {
        ApiJson.decodeFromString(CachedRadar.serializer(), file.readText())
    }.getOrNull()

    fun write(value: CachedRadar) {
        file.parentFile?.mkdirs()
        file.writeText(ApiJson.encodeToString(CachedRadar.serializer(), value))
    }
}
