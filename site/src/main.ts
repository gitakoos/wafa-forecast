// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

import "./style.css";
import { startShowcase, type Shot } from "./carousel";
import { renderChrome, urls } from "./chrome";
import { element, mount } from "./dom";
import { startPixels } from "./pixels";

interface Feature {
  name: string;
  detail: string;
}

const shots: Shot[] = [
  { file: "home.webp", width: 540, height: 920, title: "Now and next", text: "Temperature, the next 24 hours and eight days. Nothing else on the screen." },
  { file: "radar.webp", width: 540, height: 572, title: "Radar", text: "Live rain radar centred on your city. Tap it for the full map." },
  { file: "details.webp", width: 540, height: 449, title: "Details", text: "UV index, wind, dew point, pressure, visibility and humidity." },
  { file: "widget.webp", width: 540, height: 150, title: "Widget", text: "A small widget with the temperature, your city, the time and the date." },
];

const features: Feature[] = [
  { name: "Now", detail: "Temperature, condition, feels-like and last update" },
  { name: "Next 24 hours", detail: "Hourly strip with rain chance, sunrise and sunset marked" },
  { name: "8 days", detail: "Yesterday, today and six more with high, low and rain chance" },
  { name: "Radar", detail: "Animated, centred on the city with its country outlined" },
  { name: "Details", detail: "UV index, wind and gusts, dew point, pressure, visibility, humidity" },
  { name: "Cards", detail: "Hide and reorder the cards, separately for each city" },
  { name: "Cities", detail: "Swipe between them, drag to reorder, add as many as you like" },
  { name: "Widget", detail: "4x1 home screen widget with temperature, city, time and date" },
  { name: "Languages", detail: "English, Spanish, Hungarian, German, French, Dutch" },
  { name: "Privacy", detail: "No ads, no accounts, no tracking, no location permission" },
];

renderChrome("home");

mount(
  "download-card",
  element("div", { className: "download-text" }, [
    element("strong", { textContent: "WAFA for Android" }),
    element("span", { textContent: "Version 0.1.0 · Android 8.0 or newer · free, no ads, MIT licensed" }),
  ]),
  element("a", { className: "download-button", href: urls.releases, textContent: "Download APK" }),
);

mount(
  "feature-table",
  ...features.map((feature) =>
    element("tr", {}, [
      element("th", { scope: "row", textContent: feature.name }),
      element("td", { textContent: feature.detail }),
    ]),
  ),
);

const stops = [startPixels()];
const showcase = document.getElementById("showcase");
if (showcase) stops.push(startShowcase(showcase, shots));
import.meta.hot?.dispose(() => stops.forEach((stop) => stop()));
