// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui

import android.content.Context
import android.content.res.Configuration
import eu.akoos.weather.data.SETTINGS_FILE
import eu.akoos.weather.data.SettingsRepository
import java.io.File
import java.util.Locale

fun Context.withAppLanguage(): Context {
    val language = SettingsRepository(File(filesDir, SETTINGS_FILE)).state.value.effectiveLanguage
    val configuration = Configuration(resources.configuration).apply { setLocale(Locale.forLanguageTag(language)) }
    return createConfigurationContext(configuration)
}
