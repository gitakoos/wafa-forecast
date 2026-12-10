// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather

import android.app.Application
import org.osmdroid.config.Configuration
import java.io.File

class WeatherApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Configuration.getInstance().apply {
            userAgentValue = packageName
            osmdroidBasePath = File(cacheDir, "osmdroid")
            osmdroidTileCache = File(cacheDir, "osmdroid/tiles")
            expirationOverrideDuration = TILE_KEEP_MS
            expirationExtendedDuration = TILE_KEEP_MS
        }
    }

    private companion object {
        const val TILE_KEEP_MS = 7L * 24 * 60 * 60 * 1000
    }
}
