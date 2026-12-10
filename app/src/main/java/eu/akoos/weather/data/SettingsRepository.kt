// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable
import java.io.File
import java.util.Locale

const val SETTINGS_FILE = "settings.json"
val SupportedLanguages = listOf("en", "es", "hu", "de", "fr", "nl")

@Serializable
data class AppSettings(val language: String? = null) {
    val effectiveLanguage: String
        get() = language?.takeIf { it in SupportedLanguages } ?: deviceLanguage()
}

private fun deviceLanguage(): String = Locale.getDefault().language.takeIf { it in SupportedLanguages } ?: "en"

class SettingsRepository(private val file: File) {
    private val _state = MutableStateFlow(load())
    val state: StateFlow<AppSettings> = _state

    @Synchronized
    fun setLanguage(code: String) {
        require(code in SupportedLanguages) { "Unsupported language $code" }
        val settings = AppSettings(code)
        _state.value = settings
        file.parentFile?.mkdirs()
        file.writeText(ApiJson.encodeToString(AppSettings.serializer(), settings))
    }

    private fun load(): AppSettings = runCatching {
        ApiJson.decodeFromString(AppSettings.serializer(), file.readText())
    }.getOrDefault(AppSettings())
}
