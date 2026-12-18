// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.lifecycleScope
import eu.akoos.weather.CityWeather
import eu.akoos.weather.data.WIDGET_STYLE_FILE
import eu.akoos.weather.data.WidgetStyleRepository
import eu.akoos.weather.ui.screens.WidgetStyleScreen
import eu.akoos.weather.ui.theme.WeatherTheme
import eu.akoos.weather.ui.withAppLanguage
import kotlinx.coroutines.launch
import java.io.File

class WidgetConfigActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) = super.attachBaseContext(newBase.withAppLanguage())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        setResult(RESULT_CANCELED, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        val styles = WidgetStyleRepository(File(filesDir, WIDGET_STYLE_FILE))
        var snapshot by mutableStateOf<WidgetSnapshot?>(null)
        lifecycleScope.launch { snapshot = WidgetData.load(applicationContext) }
        setContent {
            val style by styles.state.collectAsState()
            WeatherTheme {
                WidgetStyleScreen(
                    style = style,
                    current = snapshot?.let { CityWeather(it.forecast, 0L) },
                    city = snapshot?.cityName,
                    onChange = { change ->
                        styles.update(change)
                        lifecycleScope.launch { WeatherWidget().updateAll(applicationContext) }
                    },
                    onClose = {
                        setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
                        finish()
                    },
                )
            }
        }
    }
}
