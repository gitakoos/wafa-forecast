// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingsRepositoryTest {
    @get:Rule val folder = TemporaryFolder()

    private fun file() = folder.root.resolve("settings.json")

    @Test fun savedLanguageSurvivesAReload() {
        SettingsRepository(file()).setLanguage("en")
        assertEquals("en", SettingsRepository(file()).state.value.effectiveLanguage)
    }

    @Test fun unknownLanguageIsRejected() {
        assertThrows(IllegalArgumentException::class.java) { SettingsRepository(file()).setLanguage("ja") }
    }

    @Test fun corruptFileFallsBackToTheDeviceLanguage() {
        file().writeText("not json")
        assertEquals(true, SettingsRepository(file()).state.value.effectiveLanguage in SupportedLanguages)
    }

    @Test fun storedUnsupportedLanguageFallsBackToASupportedOne() {
        file().writeText("""{"language":"ja"}""")
        assertEquals(true, SettingsRepository(file()).state.value.effectiveLanguage in SupportedLanguages)
    }
}
