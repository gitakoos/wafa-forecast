// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.data

fun isStale(fetchedAtMillis: Long?, nowMillis: Long, maxAgeMillis: Long): Boolean =
    fetchedAtMillis == null || nowMillis - fetchedAtMillis >= maxAgeMillis
