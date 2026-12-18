// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.domain

import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min

class Country(val code: String, val rings: List<List<LatLon>>)

class Bounds(val south: Double, val west: Double, val north: Double, val east: Double) {
    val centerLat get() = (south + north) / 2
    val centerLon get() = (west + east) / 2
    val latSpan get() = north - south
    val lonSpan get() = east - west
}

fun parseCountries(text: String): List<Country> {
    val countries = mutableListOf<Country>()
    var code: String? = null
    var rings = mutableListOf<MutableList<LatLon>>()
    fun flush() {
        code?.let { countries += Country(it, rings.filter { ring -> ring.size >= 3 }) }
        rings = mutableListOf()
    }
    text.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.forEach { line ->
        when {
            line.startsWith("@") -> {
                flush()
                code = line.substring(1)
            }
            line == "-" -> rings += mutableListOf<LatLon>()
            else -> parseBorder(line).firstOrNull()?.let { rings.lastOrNull()?.add(it) }
        }
    }
    flush()
    return countries
}

fun List<LatLon>.bounds(): Bounds {
    var south = Double.MAX_VALUE
    var north = -Double.MAX_VALUE
    var west = Double.MAX_VALUE
    var east = -Double.MAX_VALUE
    for (p in this) {
        south = min(south, p.latitude)
        north = max(north, p.latitude)
        west = min(west, p.longitude)
        east = max(east, p.longitude)
    }
    return Bounds(south, west, north, east)
}

private fun List<LatLon>.contains(lat: Double, lon: Double): Boolean {
    var inside = false
    var j = lastIndex
    for (i in indices) {
        val a = this[i]
        val b = this[j]
        if ((a.latitude > lat) != (b.latitude > lat) &&
            lon < (b.longitude - a.longitude) * (lat - a.latitude) / (b.latitude - a.latitude) + a.longitude
        ) {
            inside = !inside
        }
        j = i
    }
    return inside
}

private fun List<LatLon>.distanceTo(lat: Double, lon: Double): Double {
    var best = Double.MAX_VALUE
    var j = lastIndex
    for (i in indices) {
        best = min(best, segmentDistanceSq(this[j], this[i], lat, lon))
        j = i
    }
    return best
}

private fun segmentDistanceSq(a: LatLon, b: LatLon, lat: Double, lon: Double): Double {
    val dx = b.longitude - a.longitude
    val dy = b.latitude - a.latitude
    val lengthSq = dx * dx + dy * dy
    val t = if (lengthSq == 0.0) 0.0 else (((lon - a.longitude) * dx + (lat - a.latitude) * dy) / lengthSq).coerceIn(0.0, 1.0)
    val px = a.longitude + t * dx - lon
    val py = a.latitude + t * dy - lat
    return px * px + py * py
}

private const val COAST_TOLERANCE_SQ = 2.25

fun List<Country>.countryAt(lat: Double, lon: Double): Country? {
    firstOrNull { country -> country.rings.any { it.contains(lat, lon) } }?.let { return it }
    return minByOrNull { country -> country.rings.minOfOrNull { it.distanceTo(lat, lon) } ?: Double.MAX_VALUE }
        ?.takeIf { country -> (country.rings.minOfOrNull { it.distanceTo(lat, lon) } ?: Double.MAX_VALUE) <= COAST_TOLERANCE_SQ }
}

fun Country.ringAt(lat: Double, lon: Double): List<LatLon>? =
    rings.firstOrNull { it.contains(lat, lon) } ?: rings.minByOrNull { it.distanceTo(lat, lon) }

private const val VIEW_TILES_ACROSS = 4
private const val MARGIN_FACTOR = 2.4
private const val LAT_SPAN_WEIGHT = 1.3

fun fitZoom(bounds: Bounds): Double {
    val span = max(bounds.lonSpan, bounds.latSpan * LAT_SPAN_WEIGHT).coerceAtLeast(0.01)
    return ln(VIEW_TILES_ACROSS * 360.0 / (span * MARGIN_FACTOR)) / ln(2.0)
}
