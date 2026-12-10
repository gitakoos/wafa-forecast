// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.widget

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.widget.RemoteViews
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.LocalContext
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import eu.akoos.weather.MainActivity
import eu.akoos.weather.R
import eu.akoos.weather.data.DARK_TEXT
import eu.akoos.weather.data.LIGHT_TEXT
import eu.akoos.weather.data.THEME_DARK_COLOR
import eu.akoos.weather.data.THEME_LIGHT_COLOR
import eu.akoos.weather.data.WIDGET_STYLE_FILE
import eu.akoos.weather.data.WidgetStyle
import eu.akoos.weather.data.WidgetStyleRepository
import eu.akoos.weather.data.mutedOf
import eu.akoos.weather.data.withOpacity
import eu.akoos.weather.domain.Condition
import eu.akoos.weather.ui.degrees
import java.io.File

class WeatherWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = WidgetData.load(context)
        val style = WidgetStyleRepository(File(context.filesDir, WIDGET_STYLE_FILE)).state.value
        provideContent { WidgetContent(snapshot, style) }
    }
}

@Composable
private fun WidgetContent(snapshot: WidgetSnapshot?, style: WidgetStyle) {
    val white = textColor(style, muted = false)
    val muted = textColor(style, muted = true)
    Row(
        GlanceModifier
            .fillMaxSize()
            .background(backgroundColor(style))
            .cornerRadius(WIDGET_RADIUS)
            .padding(horizontal = WIDGET_PADDING)
            .clickable(actionStartActivity(Intent(LocalContext.current, MainActivity::class.java))),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (snapshot == null) {
            Text("–", style = TextStyle(color = white, fontSize = 22.sp))
        } else {
            val current = snapshot.forecast.current
            Image(
                provider = ImageProvider(iconFor(current.condition, current.isDay)),
                contentDescription = null,
                modifier = GlanceModifier.size(40.dp),
            )
            Spacer(GlanceModifier.width(8.dp))
            Column {
                Text(
                    current.temperature.degrees(),
                    style = TextStyle(color = white, fontSize = 22.sp, fontWeight = FontWeight.Bold),
                )
                Text(snapshot.cityName, style = TextStyle(color = muted, fontSize = 13.sp))
            }
        }
        Box(GlanceModifier.defaultWeight(), contentAlignment = Alignment.CenterEnd) {
            AndroidRemoteViews(clockViews(LocalContext.current, style))
        }
    }
}

private val WIDGET_RADIUS = 20.dp
private val WIDGET_PADDING = 12.dp

private fun backgroundColor(style: WidgetStyle): ColorProvider =
    if (style.followTheme) {
        ColorProvider(
            day = Color(withOpacity(THEME_LIGHT_COLOR, style.opacity)),
            night = Color(withOpacity(THEME_DARK_COLOR, style.opacity)),
        )
    } else {
        ColorProvider(Color(style.backgroundArgb))
    }

private fun textColor(style: WidgetStyle, muted: Boolean): ColorProvider =
    if (style.followTheme) {
        ColorProvider(
            day = Color(if (muted) mutedOf(DARK_TEXT) else DARK_TEXT),
            night = Color(if (muted) mutedOf(LIGHT_TEXT) else LIGHT_TEXT),
        )
    } else {
        ColorProvider(Color(if (muted) style.mutedArgb else style.textArgb))
    }

private fun clockViews(context: Context, style: WidgetStyle): RemoteViews {
    val views = RemoteViews(context.packageName, R.layout.widget_clock)
    val timeIds = listOf(R.id.clock_time to false, R.id.clock_date to true)
    for ((id, muted) in timeIds) {
        val day = if (muted) mutedOf(DARK_TEXT) else DARK_TEXT
        val night = if (muted) mutedOf(LIGHT_TEXT) else LIGHT_TEXT
        when {
            !style.followTheme -> views.setTextColor(id, if (muted) style.mutedArgb else style.textArgb)
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> views.setColorInt(id, "setTextColor", day, night)
            else -> views.setTextColor(id, if (context.isNight()) night else day)
        }
    }
    return views
}

private fun Context.isNight(): Boolean =
    resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

@DrawableRes
private fun iconFor(condition: Condition, isDay: Boolean): Int = when (condition) {
    Condition.Clear -> if (isDay) R.drawable.ic_wx_sun else R.drawable.ic_wx_moon
    Condition.PartlyCloudy -> if (isDay) R.drawable.ic_wx_partly_day else R.drawable.ic_wx_partly_night
    Condition.Cloudy -> R.drawable.ic_wx_cloud
    Condition.Fog -> R.drawable.ic_wx_fog
    Condition.Drizzle -> R.drawable.ic_wx_drizzle
    Condition.Rain -> R.drawable.ic_wx_rain
    Condition.Snow -> R.drawable.ic_wx_snow
    Condition.Thunder -> R.drawable.ic_wx_thunder
}
