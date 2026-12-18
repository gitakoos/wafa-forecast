// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.screens

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceAppWidgetManager
import eu.akoos.weather.R
import eu.akoos.weather.data.City
import eu.akoos.weather.data.DARK_TEXT
import eu.akoos.weather.data.LIGHT_TEXT
import eu.akoos.weather.data.SupportedLanguages
import eu.akoos.weather.data.THEME_DARK_COLOR
import eu.akoos.weather.data.THEME_LIGHT_COLOR
import eu.akoos.weather.data.WidgetStyle
import eu.akoos.weather.data.withOpacity
import androidx.compose.foundation.isSystemInDarkTheme
import java.util.Locale
import java.time.format.DateTimeFormatter
import java.time.LocalDateTime
import eu.akoos.weather.ui.degrees
import eu.akoos.weather.ui.components.glyphFor
import eu.akoos.weather.CityWeather
import androidx.compose.ui.draw.rotate
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.ui.unit.DpOffset
import eu.akoos.weather.ui.components.Glyph
import eu.akoos.weather.ui.components.ListRow
import eu.akoos.weather.ui.components.PredictiveBack
import eu.akoos.weather.ui.components.SectionLabel
import eu.akoos.weather.ui.components.WeatherGlyph
import eu.akoos.weather.ui.theme.Tokens
import eu.akoos.weather.widget.WeatherWidgetReceiver
import kotlinx.coroutines.launch

private const val WEBSITE_URL = "https://akoos.eu"
private const val APP_SITE_URL = "https://wafa-forecast.vercel.app"
private const val SUPPORT_URL = "https://buymeacoffee.com/akoos"
private const val SOURCE_URL = "https://github.com/gitakoos/wafa-forecast"
private const val TRANSLATION_URL = "https://github.com/gitakoos/wafa-forecast#translations"

@Composable
fun SettingsScreen(
    cities: List<City>,
    language: String,
    onLanguage: (String) -> Unit,
    onRemoveCity: (Long) -> Unit,
    onMoveCity: (Long, Int) -> Unit,
    onAddCity: () -> Unit,
    onAllCities: () -> Unit,
    onCards: () -> Unit,
    onWidgetStyle: () -> Unit,
    widgetStyle: WidgetStyle,
    current: CityWeather?,
    currentCity: String?,
    onLicenses: () -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val canPinWidget = AppWidgetManager.getInstance(context).isRequestPinAppWidgetSupported

    SettingsPage(title = stringResource(R.string.settings), onClose = onClose) {
        Group(null) {
            LanguageDropdown(language) { code ->
                if (code != language) {
                    onLanguage(code)
                    context.findActivity()?.recreate()
                }
            }
            RowDivider()
            ListRow(onClick = { uriHandler.openUri(TRANSLATION_URL) }) {
                Text(stringResource(R.string.translation_help), style = Tokens.body, color = Tokens.fgPrimary, modifier = Modifier.weight(1f))
                WeatherGlyph(Glyph.Chevron, size = Tokens.glyphMd, color = Tokens.fgMuted, modifier = Modifier.rotate(-90f))
            }
        }

        Group(stringResource(R.string.settings_cities)) {
            CityRows(cities.take(MAX_LISTED_CITIES), selectedId = null, onSelect = null, onMove = onMoveCity, onRemove = onRemoveCity)
            NewCityRow(onAddCity)
        }
        if (cities.size > MAX_LISTED_CITIES) AllCitiesGroup(cities.size, onAllCities)
        if (currentCity != null) {
            Group(null) {
                ListRow(onClick = onCards) {
                    Text(stringResource(R.string.customize_cards), style = Tokens.body, color = Tokens.fgPrimary, modifier = Modifier.weight(1f))
                    Text(currentCity, style = Tokens.body, color = Tokens.fgMuted)
                    Spacer(Modifier.size(Tokens.space1))
                    WeatherGlyph(Glyph.Chevron, size = Tokens.glyphMd, color = Tokens.fgMuted, modifier = Modifier.rotate(-90f))
                }
            }
        }

        if (canPinWidget) {
            Group(stringResource(R.string.settings_widget)) {
                WidgetPreview(current, currentCity, widgetStyle)
                RowDivider()
                ListRow(onClick = onWidgetStyle) {
                    Text(stringResource(R.string.customize_widget), style = Tokens.body, color = Tokens.fgPrimary, modifier = Modifier.weight(1f))
                    WeatherGlyph(Glyph.Chevron, size = Tokens.glyphMd, color = Tokens.fgMuted, modifier = Modifier.rotate(-90f))
                }
                RowDivider()
                ListRow(onClick = {
                    scope.launch {
                        GlanceAppWidgetManager(context).requestPinGlanceAppWidget(WeatherWidgetReceiver::class.java)
                    }
                }) {
                    WeatherGlyph(Glyph.Plus, size = Tokens.glyphMd, color = Tokens.accent)
                    Spacer(Modifier.size(Tokens.space3))
                    Text(stringResource(R.string.add_widget), style = Tokens.body, color = Tokens.accent)
                }
            }
        }

        HorizontalDivider(Modifier.padding(vertical = Tokens.space2), color = Tokens.line)

        Group(stringResource(R.string.creator_title)) {
            ValueRow(stringResource(R.string.creator_name), "", onClick = null)
            RowDivider()
            ValueRow(stringResource(R.string.website), "akoos.eu") { uriHandler.openUri(WEBSITE_URL) }
            RowDivider()
            ValueRow(stringResource(R.string.app_website), "wafa-forecast.vercel.app") { uriHandler.openUri(APP_SITE_URL) }
            RowDivider()
            ValueRow(stringResource(R.string.source_code), "github.com/gitakoos/wafa-forecast") { uriHandler.openUri(SOURCE_URL) }
        }

        Group(null) {
            ListRow(onClick = { uriHandler.openUri(SUPPORT_URL) }) {
                WeatherGlyph(Glyph.Coffee, size = Tokens.glyphLg, color = Tokens.accent)
                Spacer(Modifier.size(Tokens.space3))
                Text(stringResource(R.string.support), style = Tokens.body, color = Tokens.fgPrimary, modifier = Modifier.weight(1f))
                WeatherGlyph(Glyph.Chevron, size = Tokens.glyphMd, color = Tokens.fgMuted, modifier = Modifier.rotate(-90f))
            }
        }

        HorizontalDivider(Modifier.padding(vertical = Tokens.space2), color = Tokens.line)

        Group(null) {
            ValueRow(stringResource(R.string.licenses_title), "›", onClick = onLicenses)
        }
    }
}

@Composable
fun CitiesScreen(
    cities: List<City>,
    onMove: (Long, Int) -> Unit,
    onRemove: (Long) -> Unit,
    onAdd: () -> Unit,
    onClose: () -> Unit,
) {
    SettingsPage(title = stringResource(R.string.settings_cities), onClose = onClose) {
        Group(null) {
            CityRows(cities, selectedId = null, onSelect = null, onMove = onMove, onRemove = onRemove)
            NewCityRow(onAdd)
        }
    }
}

@Composable
internal fun WidgetPreview(current: CityWeather?, city: String?, style: WidgetStyle, modifier: Modifier = Modifier) {
    val now = remember { LocalDateTime.now() }
    val locale = LocalConfiguration.current.locales[0]
    val dark = isSystemInDarkTheme()
    val background = when {
        style.followTheme -> Color(withOpacity(if (dark) THEME_DARK_COLOR else THEME_LIGHT_COLOR, style.opacity))
        else -> Color(style.backgroundArgb)
    }
    val text = when {
        style.followTheme -> Color(if (dark) LIGHT_TEXT else DARK_TEXT)
        else -> Color(style.textArgb)
    }
    val muted = text.copy(alpha = MUTED_PREVIEW_ALPHA)
    Row(
        modifier
            .fillMaxWidth()
            .height(Tokens.widgetPreviewHeight)
            .clip(RoundedCornerShape(Tokens.radiusCard))
            .background(background)
            .padding(horizontal = Tokens.space4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val conditions = current?.forecast?.current
        if (conditions != null) {
            WeatherGlyph(glyphFor(conditions.condition, conditions.isDay), size = Tokens.glyph3xl, color = text)
            Spacer(Modifier.size(Tokens.space3))
            Column {
                Text(conditions.temperature.degrees(), style = Tokens.title, color = text)
                Text(city.orEmpty(), style = Tokens.caption, color = muted)
            }
        } else {
            Text(stringResource(R.string.none), style = Tokens.title, color = text)
        }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
            Text(now.format(DateTimeFormatter.ofPattern("HH:mm", locale)), style = Tokens.title, color = text)
            Text(now.format(DateTimeFormatter.ofPattern("EEE, MMM d", locale)), style = Tokens.caption, color = muted)
        }
    }
}

private const val MUTED_PREVIEW_ALPHA = 0.7f

@Composable
fun LicensesScreen(onClose: () -> Unit) {
    SettingsPage(title = stringResource(R.string.licenses_title), onClose = onClose) {
        Group(stringResource(R.string.license_app_title)) {
            ValueRow(stringResource(R.string.license_app), stringResource(R.string.license_copyright), onClick = null)
        }
        Group(stringResource(R.string.licenses_data)) { LicenseRows(DataLicenses) }
        Group(stringResource(R.string.licenses_libraries)) { LicenseRows(LibraryLicenses) }
    }
}

@Composable
private fun ColumnScope.LicenseRows(entries: List<LicenseEntry>) {
    entries.forEachIndexed { index, entry ->
        if (index > 0) RowDivider()
        ValueRow(entry.name, entry.license, onClick = null)
    }
}

@Composable
internal fun SettingsPage(title: String, onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    PredictiveBack(onBack = onClose, modifier = Modifier.fillMaxSize().background(Tokens.bg)) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Tokens.space4),
            verticalArrangement = Arrangement.spacedBy(Tokens.space6),
        ) {
            Row(Modifier.padding(top = Tokens.space6), verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = Tokens.title, color = Tokens.fgPrimary, modifier = Modifier.weight(1f).padding(horizontal = Tokens.space2))
                WeatherGlyph(
                    Glyph.Close,
                    size = Tokens.glyphXl,
                    modifier = Modifier.clickable(onClick = onClose).padding(Tokens.space2),
                )
            }
            content()
            Spacer(Modifier.height(Tokens.space6))
        }
    }
}

@Composable
internal fun Group(label: String?, content: @Composable ColumnScope.() -> Unit) {
    Column {
        if (label != null) {
            SectionLabel(label, Modifier.padding(start = Tokens.space2, bottom = Tokens.space2))
        }
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Tokens.radiusCard))
                .background(Tokens.surface),
        ) { content() }
    }
}

@Composable
internal fun RowDivider() = HorizontalDivider(Modifier.padding(horizontal = Tokens.space4), color = Tokens.line)

@Composable
private fun ValueRow(label: String, value: String, onClick: (() -> Unit)?) {
    val body: @Composable RowScope.() -> Unit = {
        Text(label, style = Tokens.body, color = Tokens.fgPrimary, modifier = Modifier.weight(1f))
        if (value.isNotEmpty()) {
            Text(value, style = Tokens.body, color = if (onClick != null) Tokens.accent else Tokens.fgMuted)
        }
    }
    if (onClick != null) ListRow(onClick = onClick, content = body) else ListRow(onClick = {}, content = body)
}

@Composable
private fun LanguageDropdown(current: String, onPick: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        ListRow(onClick = { expanded = true }) {
            Text(stringResource(R.string.settings_language), style = Tokens.body, color = Tokens.fgPrimary, modifier = Modifier.weight(1f))
            Text(languageName(current), style = Tokens.body, color = Tokens.fgMuted)
            Spacer(Modifier.size(Tokens.space1))
            WeatherGlyph(Glyph.Chevron, size = Tokens.glyphMd, color = Tokens.fgMuted)
        }
        Box(Modifier.align(Alignment.TopEnd).padding(end = Tokens.space4)) {
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Tokens.surface),
                offset = DpOffset(0.dp, 0.dp),
            ) {
                SupportedLanguages.forEach { code ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                languageName(code),
                                style = Tokens.body,
                                color = if (code == current) Tokens.accent else Tokens.fgPrimary,
                            )
                        },
                        onClick = {
                            expanded = false
                            onPick(code)
                        },
                    )
                }
            }
        }
    }
}

private fun languageName(code: String): String {
    val locale = Locale.forLanguageTag(code)
    return locale.getDisplayLanguage(locale).replaceFirstChar { it.titlecase(locale) }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
