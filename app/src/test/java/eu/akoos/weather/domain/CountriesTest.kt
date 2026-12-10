// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CountriesTest {
    private val text = """
        @AA
        -
        0.0,0.0
        0.0,10.0
        10.0,10.0
        10.0,0.0
        @BB
        -
        0.0,20.0
        0.0,30.0
        10.0,30.0
        10.0,20.0
    """.trimIndent()

    private val countries = parseCountries(text)

    @Test
    fun parsesEachCountryWithItsRing() {
        assertEquals(listOf("AA", "BB"), countries.map { it.code })
        assertEquals(4, countries.first().rings.single().size)
    }

    @Test
    fun findsTheCountryContainingAPoint() {
        assertEquals("BB", countries.countryAt(5.0, 25.0)?.code)
    }

    @Test
    fun snapsACoastalPointJustOutsideToTheNearestCountry() {
        assertEquals("AA", countries.countryAt(5.0, -0.5)?.code)
    }

    @Test
    fun returnsNothingFarFromEveryCountry() {
        assertNull(countries.countryAt(50.0, 100.0))
    }

    @Test
    fun computesRingBounds() {
        val bounds = countries.first().rings.single().bounds()
        assertEquals(5.0, bounds.centerLat, 0.0)
        assertEquals(10.0, bounds.lonSpan, 0.0)
    }

    @Test
    fun widerCountriesGetASmallerZoom() {
        val small = fitZoom(Bounds(0.0, 0.0, 1.0, 3.0))
        val wide = fitZoom(Bounds(0.0, 0.0, 10.0, 30.0))
        assertEquals(3.3, small - wide, 0.1)
    }
}
