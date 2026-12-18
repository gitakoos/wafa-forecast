// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class BorderTest {
    @Test fun parsesLatLonLines() {
        assertEquals(listOf(LatLon(46.5, 16.25), LatLon(47.0, 17.0)), parseBorder("46.5,16.25\n47.0,17.0\n"))
    }

    @Test fun skipsBlankAndBrokenLines() {
        assertEquals(listOf(LatLon(1.0, 2.0)), parseBorder("\nabc\n1.0,2.0\n3.0\n4.0,x\n"))
    }

    @Test fun bundledCountriesPlaceCitiesInTheRightCountry() {
        val countries = parseCountries(File("src/main/res/raw/country_borders.txt").readText())
        assertEquals("HU", countries.countryAt(47.5, 19.04)?.code)
        assertEquals("AT", countries.countryAt(48.2, 16.37)?.code)
        assertEquals("RO", countries.countryAt(44.43, 26.1)?.code)
        assertEquals("NO", countries.countryAt(59.91, 10.75)?.code)
        assertTrue(countries.size > 200)
    }
}
