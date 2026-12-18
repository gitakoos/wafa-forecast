// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class CityRepositoryTest {
    @get:Rule val folder = TemporaryFolder()

    private val budapest = City(1, "Budapest", "Magyarország", null, 47.5, 19.04)
    private val szeged = City(2, "Szeged", "Magyarország", "Csongrád megye", 46.25, 20.14)

    private fun repo(): CityRepository = CityRepository(File(folder.root, "cities.json"))

    @Test fun startsEmptyWithoutAFile() {
        val state = repo().state.value
        assertEquals(emptyList<City>(), state.cities)
        assertNull(state.selected)
    }

    @Test fun addingACitySelectsIt() {
        val repo = repo()
        repo.add(budapest)
        repo.add(szeged)
        assertEquals(listOf(budapest, szeged), repo.state.value.cities)
        assertEquals(szeged, repo.state.value.selected)
    }

    @Test fun addingAnExistingCityOnlySelectsIt() {
        val repo = repo()
        repo.add(budapest)
        repo.add(szeged)
        repo.add(budapest)
        assertEquals(2, repo.state.value.cities.size)
        assertEquals(budapest, repo.state.value.selected)
    }

    @Test fun removingTheSelectedCitySelectsTheFirstRemaining() {
        val repo = repo()
        repo.add(budapest)
        repo.add(szeged)
        repo.remove(szeged.id)
        assertEquals(budapest, repo.state.value.selected)
    }

    @Test fun removingTheLastCityLeavesNothingSelected() {
        val repo = repo()
        repo.add(budapest)
        repo.remove(budapest.id)
        assertNull(repo.state.value.selected)
        assertEquals(emptyList<City>(), repo.state.value.cities)
    }

    @Test fun removingAnotherCityKeepsTheSelection() {
        val repo = repo()
        repo.add(budapest)
        repo.add(szeged)
        repo.remove(budapest.id)
        assertEquals(szeged, repo.state.value.selected)
    }

    @Test fun selectingAnUnknownIdChangesNothing() {
        val repo = repo()
        repo.add(budapest)
        repo.select(99)
        assertEquals(budapest, repo.state.value.selected)
    }

    @Test fun stateSurvivesARestart() {
        val first = repo()
        first.add(budapest)
        first.add(szeged)
        first.select(budapest.id)
        assertEquals(budapest, repo().state.value.selected)
        assertEquals(2, repo().state.value.cities.size)
    }

    @Test fun corruptFileFallsBackToEmpty() {
        File(folder.root, "cities.json").writeText("{not json")
        assertEquals(emptyList<City>(), repo().state.value.cities)
    }

    @Test fun movingACityDownSwapsItWithTheNextOne() {
        val repo = repo()
        repo.add(budapest)
        repo.add(szeged)
        repo.move(1, 1)
        assertEquals(listOf(szeged, budapest), repo.state.value.cities)
    }

    @Test fun movingTheFirstCityUpChangesNothing() {
        val repo = repo()
        repo.add(budapest)
        repo.add(szeged)
        repo.move(1, -1)
        assertEquals(listOf(budapest, szeged), repo.state.value.cities)
    }

    @Test fun theOrderSurvivesReloading() {
        val repo = repo()
        repo.add(budapest)
        repo.add(szeged)
        repo.move(2, -1)
        assertEquals(listOf(szeged, budapest), repo().state.value.cities)
    }
}
