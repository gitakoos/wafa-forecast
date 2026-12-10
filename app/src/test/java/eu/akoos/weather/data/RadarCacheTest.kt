// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class RadarCacheTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun readsBackWhatWasWritten() {
        val cache = RadarCache(folder.root.resolve("radar.json"))
        val value = CachedRadar(1000L, RadarFrames("https://h", listOf(RadarFrame(5L, "/v2/radar/5"))))

        cache.write(value)

        assertEquals(value, cache.read())
    }

    @Test
    fun readsNothingWhenNoFileExists() {
        assertNull(RadarCache(folder.root.resolve("missing.json")).read())
    }
}
