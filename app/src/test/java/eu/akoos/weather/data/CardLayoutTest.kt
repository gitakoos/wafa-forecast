// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class CardLayoutTest {
    @get:Rule val folder = TemporaryFolder()

    private fun repo() = CardLayoutRepository(File(folder.root, "layouts.json"))

    @Test fun defaultLayoutShowsEveryCardInDeclaredOrder() {
        assertEquals(Card.entries, CardLayout().visible)
    }

    @Test fun hiddenCardsAreLeftOut() {
        val layout = CardLayout(hidden = setOf(Card.Radar, Card.Uv))
        assertEquals(Card.entries - setOf(Card.Radar, Card.Uv), layout.visible)
    }

    @Test fun cardsMissingFromAStoredOrderAreAppended() {
        val layout = CardLayout(order = listOf(Card.Radar, Card.Hourly))
        assertEquals(listOf(Card.Radar, Card.Hourly) + (Card.entries - setOf(Card.Radar, Card.Hourly)), layout.visible)
    }

    @Test fun movingACardDownSwapsItWithTheNext() {
        val repo = repo()
        repo.move(1, Card.Hourly, 1)
        assertEquals(listOf(Card.Daily, Card.Hourly), repo.state.value.getValue(1).order.take(2))
    }

    @Test fun placingAGroupAfterAnAnchorKeepsItsCardsTogether() {
        val repo = repo()
        repo.place(1, listOf(Card.Uv, Card.Wind), Card.Radar, after = false)
        assertEquals(listOf(Card.Hourly, Card.Daily, Card.Uv, Card.Wind, Card.Radar), repo.state.value.getValue(1).order.take(5))
    }

    @Test fun placingACardAfterTheLastOneMovesItToTheEnd() {
        val repo = repo()
        repo.place(1, listOf(Card.Hourly), Card.Humidity, after = true)
        assertEquals(Card.Hourly, repo.state.value.getValue(1).order.last())
    }

    @Test fun placingAGroupNextToItselfChangesNothing() {
        val repo = repo()
        repo.place(1, listOf(Card.Uv), Card.Uv, after = true)
        assertTrue(repo.state.value.isEmpty())
    }

    @Test fun movingTheFirstCardUpChangesNothing() {
        val repo = repo()
        repo.move(1, Card.Hourly, -1)
        assertTrue(repo.state.value.isEmpty())
    }

    @Test fun layoutsAreKeptPerCity() {
        val repo = repo()
        repo.setHidden(1, Card.Radar, true)
        assertEquals(Card.entries, repo.state.value[2]?.visible ?: Card.entries)
        assertEquals(setOf(Card.Radar), repo.state.value.getValue(1).hidden)
    }

    @Test fun layoutSurvivesReload() {
        repo().apply {
            move(1, Card.Daily, -1)
            setHidden(1, Card.Wind, true)
        }
        val reloaded = repo().state.value.getValue(1)
        assertEquals(Card.Daily, reloaded.order.first())
        assertEquals(setOf(Card.Wind), reloaded.hidden)
    }

    @Test fun removingACityDropsItsLayout() {
        val repo = repo()
        repo.setHidden(1, Card.Radar, true)
        repo.remove(1)
        assertTrue(repo.state.value.isEmpty())
    }

    @Test fun onlyTheSixDetailCardsAreTiles() {
        assertEquals(listOf(Card.Uv, Card.Wind, Card.DewPoint, Card.Pressure, Card.Visibility, Card.Humidity), Card.entries.filter { it.isTile })
    }
}
