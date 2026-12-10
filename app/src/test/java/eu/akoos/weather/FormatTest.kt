// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather

import eu.akoos.weather.ui.compassIndex
import eu.akoos.weather.ui.updatedLabel
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

class FormatTest {
    private val budapest = ZoneId.of("Europe/Budapest")
    private val hungarian = Locale.forLanguageTag("hu")
    private val english = Locale.forLanguageTag("en")

    private fun millis(dateTime: String) = ZonedDateTime.parse("$dateTime[Europe/Budapest]").toInstant().toEpochMilli()

    @Test fun updatedLabelShowsWeekdayAndTimeOnly() {
        assertEquals("csütörtök 10:09", millis("2026-12-10T10:09:00+01:00").updatedLabel(hungarian, budapest))
    }

    @Test fun updatedLabelUsesTheGivenZone() {
        assertEquals("szerda 23:30", millis("2026-12-09T23:30:00+01:00").updatedLabel(hungarian, budapest))
    }

    @Test fun updatedLabelFollowsTheLocale() {
        assertEquals("Thursday 10:09", millis("2026-12-10T10:09:00+01:00").updatedLabel(english, budapest))
    }

    @Test fun compassIndexMapsDegreesToEightSectors() {
        assertEquals(0, compassIndex(0.0))
        assertEquals(2, compassIndex(90.0))
        assertEquals(7, compassIndex(315.0))
        assertEquals(0, compassIndex(359.0))
    }
}
