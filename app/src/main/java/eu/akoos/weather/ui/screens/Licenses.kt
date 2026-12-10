// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.screens

data class LicenseEntry(val name: String, val license: String)

val DataLicenses = listOf(
    LicenseEntry("Open-Meteo", "CC BY 4.0"),
    LicenseEntry("RainViewer", "Free API"),
    LicenseEntry("Esri World Dark Gray", "Esri terms of use"),
    LicenseEntry("OpenStreetMap", "ODbL 1.0"),
    LicenseEntry("Natural Earth", "Public domain"),
)

val LibraryLicenses = listOf(
    LicenseEntry("Compose, Glance, AndroidX", "Apache 2.0"),
    LicenseEntry("Kotlin and kotlinx", "Apache 2.0"),
    LicenseEntry("OkHttp", "Apache 2.0"),
    LicenseEntry("osmdroid", "Apache 2.0"),
)
