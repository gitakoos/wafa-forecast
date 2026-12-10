# Weather

A weather app for Android ([wafa-forecast.vercel.app](https://wafa-forecast.vercel.app)). Native Kotlin and Jetpack Compose, true black (AMOLED) design, no ads, no accounts, no API keys.

## Features

- Current conditions with feels-like temperature and the time of the last update
- Hourly forecast for the next 24 hours, with sunrise and sunset marked
- 8-day forecast: yesterday, today and the next days with high, low and rain chance
- Animated rain radar centred on the selected city, with its country outlined
- UV index, wind, dew point, pressure, visibility and humidity
- Several saved cities, switchable from the city pill
- Home screen widget with the temperature, the city and a clock; adjustable background color and opacity, or follow the system theme
- English, Spanish, Hungarian, German, French and Dutch interface

## Translations

Available in English, Spanish, Hungarian, German, French and Dutch. The English and Hungarian texts were written by the author; Spanish, German, French and Dutch were machine-assisted and have not been reviewed by native speakers, so some lines may sound off.

To fix a translation:

1. Open the file for your language: `app/src/main/res/values-es/strings.xml` (Spanish), `values-de` (German), `values-fr` (French), `values-nl` (Dutch) or `values-hu` (Hungarian). English is `app/src/main/res/values/strings.xml`.
2. Each line is `<string name="key">text</string>`. Change only the text between the tags. Keep placeholders such as `%1$s` or `%1$d` exactly as they are, and write an apostrophe as `\'`.
3. Send it as a pull request, or open an issue with the key, the current text and your suggestion. The same screen in the app (Settings) links here.

## Privacy

- No analytics, no ads, no tracking, and no location permission. You pick the city yourself.
- The app only talks to these hosts: `api.open-meteo.com` and `geocoding-api.open-meteo.com` (forecast and city search), `api.rainviewer.com` and its tile host (radar), `services.arcgisonline.com` (map tiles).
- What leaves the phone: the coordinates of the selected city, the text you type into the city search, and map tile coordinates. Your IP address is visible to those hosts, as with any request.
- DNS uses the system resolver, so your Android Private DNS setting applies. Traffic is HTTPS only.
- Android backup and device transfer are switched off. Nothing leaves the device through them.
- Stored on the device, in the app's private storage: the saved cities, the last forecast per city, the card layout, the widget style, the language setting, and a map tile cache. There is no database of our own and nothing is encrypted by the app itself; Android's app sandbox and the device encryption protect it.

The project website lives in `site/` (Vite and TypeScript: `npm install`, then `npm run build`).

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
- Map tiles: Esri World Dark Gray, built on OpenStreetMap contributors data (ODbL)
- Country borders: Natural Earth, public domain
- Libraries: Jetpack Compose, Glance, Kotlin, kotlinx.coroutines, kotlinx.serialization, OkHttp and osmdroid, all Apache 2.0

The app itself is released under the [MIT License](LICENSE).

## Author

Akoos. Website: [akoos.eu](https://akoos.eu). Source: [github.com/gitakoos/WAFA](https://github.com/gitakoos/WAFA). Support: [buymeacoffee.com/akoos](https://buymeacoffee.com/akoos).
