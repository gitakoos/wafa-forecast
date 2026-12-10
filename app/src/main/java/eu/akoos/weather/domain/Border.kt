// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.domain

data class LatLon(val latitude: Double, val longitude: Double)

fun parseBorder(text: String): List<LatLon> = text.lineSequence()
    .map { it.trim() }
    .filter { it.isNotEmpty() }
    .mapNotNull { line ->
        val parts = line.split(',')
        val lat = parts.getOrNull(0)?.toDoubleOrNull()
        val lon = parts.getOrNull(1)?.toDoubleOrNull()
        if (parts.size == 2 && lat != null && lon != null) LatLon(lat, lon) else null
    }
    .toList()
