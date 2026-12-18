# Design system

Register: Minimal. True-black AMOLED, one accent, one font family (system sans). Tokens live in `app/src/main/java/eu/akoos/weather/ui/theme/Tokens.kt`; screens use only those and the components in `ui/components`.

## Color (dark only, AMOLED)
| Token | Value | Use |
|---|---|---|
| `bg` | `#000000` | screen background, pixels off |
| `surface` | `#0F0F12` | cards, sheets |
| `line` | `#222228` | dividers, pill outline |
| `fgPrimary` | `#FFFFFF` | main text, icons |
| `fgMuted` | `#8E8E98` | labels, secondary text (contrast 6.3:1 on bg) |
| `accent` | `#5AB0FF` | rain probability, umbrella, radar frame marker |

One accent only. No gradients, no shadows.

## Type (system sans, 5 sizes)
`display` 72 sp Light (current temperature), `title` 17 sp Medium, `body` 14 sp, `label` 13 sp, `caption` 11 sp. Line height 1.4 for body.

## Spacing and shape
Spacing: 4 / 8 / 12 / 16 / 24 / 32 dp. Card radius 16 dp, bottom bar `barHeight` 72 dp, status fade 48 dp, list row `rowHeight` 56 dp, pill radius full. Page padding 16 dp.

Line and gap: `hairline` 1 dp for dividers and swatch outlines, `thumbBorder` 2 dp for picker thumbs, `spaceHalf` 2 dp for the gap between the umbrella and its percentage.

Glyph sizes: `glyphXs` 12, `glyphSm` 18, `glyphMd` 20, `glyphLg` 22, `glyphXl` 24 (default), `glyph2xl` 32, `glyph3xl` 40 dp.

Pill and rows: `pillHeight` 48 dp, `pillElevation` 14 dp, `eyeButton` 28 dp, `dayNameWidth` 48 dp, `dayTempWidth` 40 dp, `radarCardHeight` 340 dp.

Skeleton blocks: `skeletonTempWidth` 160 and `skeletonTempHeight` 76, `skeletonLabelWidth` 120 and `skeletonLabelHeight` 20, `skeletonHourlyHeight` 172, `skeletonDailyHeight` 388, `skeletonRadarHeight` 412, `skeletonTileHeight` 104 dp.

Widget: `widgetRadius` 20 dp, `widgetIcon` 40 dp, `widgetTempSize` 22 sp, `widgetCitySize` 13 sp; padding is `space3` and the icon gap `space2`.

## Components (`ui/components`)
- `CityPill`: top left, city name, opens the city sheet. Plain text at the top of the page; once the list scrolls it fades into a soft glass pill (translucent white gradient, gradient hairline, shadow).
- `BottomFade`: black fade behind the bottom bar, an arch that rises at both buttons and dips in the middle, transparent at the top and fully black at the bottom edge. The bar hides while scrolling down and returns on any upward scroll.
- `StatusFade`: soft black gradient under the status bar; content scrolls under it instead of being cut off.
- `WidgetStyleScreen`: live widget preview over a gradient, a theme switch, one color circle (`swatch` 36 dp) with a hex field beside it; tapping the circle opens the shared `ColorPickerDialog` (saturation/value square `pickerSquareHeight` 200 dp, `pickerThumb` 20 dp, hue bar `hueBarHeight` 32 dp, `hueThumb` 12 dp, hex field `hexFieldWidth` 72 dp), one slider for the opacity.
- `BarButton`: plain 44 dp icon button in the bottom bar (city list on the left, settings on the right), no background.
- `PageDots`: one dot per city (`dot` 6 dp), the current one white.
- `WeatherCard`: `surface` background, 16 dp radius, 16 dp padding, optional section label.
- `SectionLabel`: `caption`, muted, upper case.
- `WeatherGlyph`: hand-drawn stroke icons (sun, moon, clouds, rain with slanted lines, snow, thunder, fog, sunrise, sunset, umbrella; sizes 32 dp current, 24 dp hourly, 20 dp daily). The widget uses the same shapes as vector drawables `ic_wx_*`. White 1.75 dp strokes, accent only for rain.
- `StatTile`: label above value, used in the details grid.

## Motion
Only functional: sheet slide, full screens (settings, licenses, add city, radar) slide in from the right and out to the right, pull to refresh, radar frame playback. Respect the system animation scale.
