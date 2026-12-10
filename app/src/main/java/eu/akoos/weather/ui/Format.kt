// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

private val hourMinute = DateTimeFormatter.ofPattern("HH:mm")
private const val COMPASS_POINTS = 8
private const val COMPASS_SECTOR_DEGREES = 45

fun Double.degrees(): String = "${roundToInt()}°"

fun LocalDateTime.hourMinute(): String = format(hourMinute)

fun Long.epochSecondsHourMinute(): String =
    hourMinute.withZone(ZoneId.systemDefault()).format(Instant.ofEpochSecond(this))

fun Long.updatedLabel(locale: Locale, zone: ZoneId = ZoneId.systemDefault()): String {
    val moment = Instant.ofEpochMilli(this).atZone(zone)
    val day = moment.dayOfWeek.getDisplayName(TextStyle.FULL, locale)
    return "$day ${moment.format(hourMinute)}"
}

fun compassIndex(degrees: Double): Int =
    ((degrees + COMPASS_SECTOR_DEGREES / 2) / COMPASS_SECTOR_DEGREES).toInt() % COMPASS_POINTS
