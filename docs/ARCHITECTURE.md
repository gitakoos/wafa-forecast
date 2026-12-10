# Architecture

Single module `app`, package `eu.akoos.weather`, Jetpack Compose, no DI framework.

```
data/     OpenMeteoClient (forecast + geocoding, OkHttp + kotlinx.serialization)
          RainViewerClient (radar frame list)
          CityRepository (saved cities + selected city, JSON file)
          WeatherCache (last response per city + fetch time, JSON file)
domain/   WeatherCondition (WMO code -> condition), Forecast models,
          ForecastMapper (hourly slice from next hour, sunrise/sunset markers,
          8-day list, summary sentence)
widget/   Glance home screen widget (reads the shared city file and forecast cache,
          fetches itself when the cache is older than 15 minutes)
ui/       theme (Tokens), components, screens (Onboarding, Home), radar (osmdroid)
          WeatherViewModel (state: cities, selected, forecast, loading, error)
```

Data flow: ViewModel loads cached forecast for the selected city at once, then refreshes from the network when the cache is older than 5 minutes (checked 1 s after open) or on pull to refresh. A failed refresh keeps the cached data and shows the error line.

Country outlines: `res/raw/country_borders.txt`, Natural Earth 1:50m simplified (public domain), one block per ISO country code. Each city page owns a `RadarController` (its own map view, so swiping between cities shows a ready map; pages next to the current one are kept composed, and only the current one animates). `MapSupport` holds the country index and prefetches map tiles for every saved city. `RadarController.focus` finds the selected city's country (point in polygon, nearest country for coastal points), outlines it, and centres and zooms the map on it. The radar frame list is stored in `radar.json` and refetched only after 10 minutes; map and radar tiles stay in the osmdroid file cache for 7 days.

## Network
- `api.open-meteo.com/v1/forecast`: `past_days=1`, `forecast_days=7`, `timezone=auto`.
- `geocoding-api.open-meteo.com/v1/search`: city search.
- `api.rainviewer.com/public/weather-maps.json`: radar frames; tiles from the host it returns.
- Base map: Esri Canvas World Dark Gray (base + labels).
- No API keys, no accounts, HTTPS only.

## Stored data
Saved cities (name, country, coordinates) and the last forecast per city, in the app's private files directory. Nothing leaves the device except the coordinates sent in the forecast request. No analytics, no location permission.

## Language and settings

`WidgetStyleRepository` keeps the widget background (color, opacity, follow-theme flag) in `widget_style.json`; `WeatherWidget` reads it on every render, and the view model refreshes the widget after each change. Theme mode uses day and night color providers, and `RemoteViews.setColorInt` for the clock on Android 12 and later. Rounded corners need Android 12; older versions get square ones.

`SettingsRepository` keeps the language in `settings.json` (filesDir). `MainActivity.attachBaseContext` wraps the context with that locale, so every string resource and date follows it; changing the language recreates the activity. Strings: `values` is English, `values-hu`, `-es`, `-de`, `-fr` and `-nl` translate it. The geocoding request uses the same language.

## Privacy

Hosts: api.open-meteo.com, geocoding-api.open-meteo.com, api.rainviewer.com (+ the tile host it returns), services.arcgisonline.com. HTTPS only, system DNS, no analytics, no location permission. `allowBackup` is off and `data_extraction_rules.xml` excludes every domain from cloud backup and device transfer. Local data: cities.json, forecasts/, settings.json, layouts.json, widget_style.json in filesDir, osmdroid tile cache in cacheDir, WorkManager's own database (created by the widget library).
