<p align="center"><img src="docs/banner.png" alt="WAFA weather app screens: forecast, radar and widget" width="100%"></p>

# WAFA

A weather app for Android. Temperature, the next 24 hours, eight days, live rain radar and a home screen widget. Native Kotlin and Jetpack Compose, true black AMOLED design, no ads, no accounts, no API keys.

[Website](https://wafa-forecast.vercel.app) · [Download](https://github.com/gitakoos/wafa-forecast/releases/latest) · [Privacy](https://wafa-forecast.vercel.app/privacy/) · [Support](https://buymeacoffee.com/akoos)

## Features

- Current conditions with feels-like temperature and the time of the last update
- Hourly forecast for the next 24 hours, with sunrise and sunset marked
- 8-day forecast: yesterday, today and the next days with high, low and rain chance
- Animated rain radar centred on the selected city, with its country outlined
- UV index, wind, dew point, pressure, visibility and humidity
- Several saved cities, switchable from the city pill
- Cards you can hide and reorder, separately for each city
- Home screen widget with the temperature, the city and a clock, with any background color, opacity or the system theme
- English, Spanish, Hungarian, German, French and Dutch

## Translations

Available in English, Spanish, Hungarian, German, French and Dutch. The English and Hungarian texts were written by the author; Spanish, German, French and Dutch were machine-assisted and have not been reviewed by native speakers, so some lines may sound off.

To fix a translation:

1. Open the file for your language: `values-es` for Spanish, `values-de` for German, `values-fr` for French, `values-nl` for Dutch or `values-hu` for Hungarian, all under `app/src/main/res/`. English is `values/strings.xml`.
2. Each line is `<string name="key">text</string>`. Change only the text between the tags. Keep placeholders such as `%1$s` or `%1$d` exactly as they are, and write an apostrophe as `\'`.
3. Send it as a pull request, or open an issue with the key, the current text and your suggestion. The translations link in the app's Settings leads here.

## Privacy

- No analytics, no ads, no tracking, and no location permission. You pick the city yourself.
- The app only talks to these hosts: `api.open-meteo.com` and `geocoding-api.open-meteo.com` for the forecast and city search, `api.rainviewer.com` and its tile host for the radar, and `services.arcgisonline.com` for map tiles.
- What leaves the phone: the coordinates of the selected city, the text you type into the city search, and map tile coordinates. Your IP address is visible to those hosts, as with any request.
- DNS uses the system resolver, so your Android Private DNS setting applies. Traffic is HTTPS only.
- Android backup and device transfer are switched off. Nothing leaves the device through them.
- Stored on the device, in the app's private storage: the saved cities, the last forecast per city, the card layout, the widget style, the language setting, and a map tile cache. There is no database of our own and the app encrypts nothing itself, so the Android app sandbox and the device encryption protect it.

The project website lives in `site/`. It is Vite and TypeScript, built with `npm install` and `npm run build`.

## Build

Requirements: JDK 17 or newer (Android Studio's bundled JDK works) and the Android SDK 37.

```
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Data sources and licenses

- Weather and geocoding: [Open-Meteo](https://open-meteo.com), CC BY 4.0
- Radar: [RainViewer](https://www.rainviewer.com)
- Map tiles: Esri World Dark Gray, built on OpenStreetMap contributors data under the ODbL
- Country borders: Natural Earth, public domain
- Website font: Outfit, SIL Open Font License 1.1, see `site/public/fonts/OFL.txt`
- Libraries: Jetpack Compose, Glance, Kotlin, kotlinx.coroutines, kotlinx.serialization, OkHttp and osmdroid, all Apache 2.0

The app itself is released under the [MIT License](LICENSE).

## Author

Akoos. Website: [akoos.eu](https://akoos.eu). Source: [github.com/gitakoos/wafa-forecast](https://github.com/gitakoos/wafa-forecast). Support: [buymeacoffee.com/akoos](https://buymeacoffee.com/akoos).
