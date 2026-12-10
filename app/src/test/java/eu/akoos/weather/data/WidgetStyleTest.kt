// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.data

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class WidgetStyleTest {
    @get:Rule val folder = TemporaryFolder()

    private fun file() = folder.root.resolve("widget_style.json")

    @Test fun defaultsToDarkGrayAtEightyFivePercent() {
        val style = WidgetStyleRepository(file()).state.value
        assertEquals(0x2C2C31, style.color)
        assertEquals(85, style.opacity)
        assertFalse(style.followTheme)
    }

    @Test fun opacityBecomesTheAlphaByte() {
        assertEquals(0xFF000000.toInt(), withOpacity(0x000000, 100))
        assertEquals(0x00FFFFFF, withOpacity(0xFFFFFF, 0))
        assertEquals(0x80112233.toInt(), withOpacity(0x112233, 50))
    }

    @Test fun darkBackgroundsGetLightTextAndLightOnesDarkText() {
        assertEquals(0xFFFFFFFF.toInt(), WidgetStyle(color = 0x000000).textArgb)
        assertEquals(0xFF111114.toInt(), WidgetStyle(color = 0xFFFFFF).textArgb)
    }

    @Test fun hsvConversionRoundTripsPrimaryColors() {
        assertEquals(0xFF0000, hsvToRgb(0f, 1f, 1f))
        assertEquals(0x00FF00, hsvToRgb(120f, 1f, 1f))
        assertEquals(0x0000FF, hsvToRgb(240f, 1f, 1f))
        assertArrayEquals(floatArrayOf(120f, 1f, 1f), rgbToHsv(0x00FF00), 0.001f)
    }

    @Test fun styleSurvivesRestart() {
        WidgetStyleRepository(file()).update { it.copy(color = 0x1F3A5F, opacity = 40, followTheme = true) }
        val loaded = WidgetStyleRepository(file()).state.value
        assertEquals(WidgetStyle(color = 0x1F3A5F, opacity = 40, followTheme = true), loaded)
    }

    @Test fun opacityIsClampedToZeroToHundred() {
        val repo = WidgetStyleRepository(file())
        repo.update { it.copy(opacity = 180) }
        assertEquals(100, repo.state.value.opacity)
        repo.update { it.copy(opacity = -5) }
        assertEquals(0, repo.state.value.opacity)
    }

    @Test fun brokenFileFallsBackToDefaults() {
        file().writeText("not json")
        assertTrue(WidgetStyleRepository(file()).state.value == WidgetStyle())
    }

    @Test fun hexIsParsedWithOrWithoutHash() {
        assertEquals(0x1F3A5F, parseHex("1F3A5F"))
        assertEquals(0x1F3A5F, parseHex("#1f3a5f"))
    }

    @Test fun incompleteOrInvalidHexIsRejected() {
        assertNull(parseHex("1F3A5"))
        assertNull(parseHex("GGGGGG"))
    }

    @Test fun hexIsPaddedToSixDigits() {
        assertEquals("00FF0A", hexOf(0x00FF0A))
    }
}
