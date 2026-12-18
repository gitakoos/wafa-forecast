// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FreshnessTest {
    @Test fun missingFetchTimeIsStale() = assertTrue(isStale(null, nowMillis = 1_000, maxAgeMillis = 500))

    @Test fun youngerThanMaxAgeIsFresh() = assertFalse(isStale(900, nowMillis = 1_000, maxAgeMillis = 500))

    @Test fun exactlyMaxAgeIsStale() = assertTrue(isStale(500, nowMillis = 1_000, maxAgeMillis = 500))

    @Test fun olderThanMaxAgeIsStale() = assertTrue(isStale(100, nowMillis = 1_000, maxAgeMillis = 500))
}
