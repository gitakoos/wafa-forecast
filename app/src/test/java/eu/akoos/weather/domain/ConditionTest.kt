// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ConditionTest {
    @Test fun clearSkyCodesMapToClear() {
        assertEquals(Condition.Clear, conditionOf(0))
        assertEquals(Condition.Clear, conditionOf(1))
    }

    @Test fun overcastMapsToCloudy() = assertEquals(Condition.Cloudy, conditionOf(3))

    @Test fun showersCountAsRain() = assertEquals(Condition.Rain, conditionOf(81))

    @Test fun freezingDrizzleCountsAsDrizzle() = assertEquals(Condition.Drizzle, conditionOf(56))

    @Test fun snowGrainsAreSnow() = assertEquals(Condition.Snow, conditionOf(77))

    @Test fun hailThunderstormIsThunder() = assertEquals(Condition.Thunder, conditionOf(99))

    @Test fun fogCodes() {
        assertEquals(Condition.Fog, conditionOf(45))
        assertEquals(Condition.Fog, conditionOf(48))
    }

    @Test fun unknownCodeFallsBackToCloudy() = assertEquals(Condition.Cloudy, conditionOf(1234))
}
