// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable
import java.io.File

@Serializable
enum class Card { Hourly, Daily, Radar, Uv, Wind, DewPoint, Pressure, Visibility, Humidity }

private val TileCards = setOf(Card.Uv, Card.Wind, Card.DewPoint, Card.Pressure, Card.Visibility, Card.Humidity)

val Card.isTile: Boolean get() = this in TileCards

@Serializable
data class CardLayout(val order: List<Card> = Card.entries, val hidden: Set<Card> = emptySet()) {
    fun normalized(): CardLayout = copy(order = order.distinct() + Card.entries.filterNot { it in order })

    val visible: List<Card> get() = normalized().order.filterNot { it in hidden }
}

@Serializable
private data class StoredLayouts(val byCity: Map<Long, CardLayout> = emptyMap())

class CardLayoutRepository(private val file: File) {
    private val _state = MutableStateFlow(load())
    val state: StateFlow<Map<Long, CardLayout>> = _state

    @Synchronized
    fun move(cityId: Long, card: Card, offset: Int) {
        val layout = (_state.value[cityId] ?: CardLayout()).normalized()
        val from = layout.order.indexOf(card)
        val to = from + offset
        if (from < 0 || to !in layout.order.indices) return
        save(cityId, layout.copy(order = layout.order.toMutableList().apply { add(to, removeAt(from)) }))
    }

    @Synchronized
    fun place(cityId: Long, group: List<Card>, anchor: Card, after: Boolean) {
        val layout = (_state.value[cityId] ?: CardLayout()).normalized()
        if (anchor in group) return
        val rest = layout.order.filterNot { it in group }
        val at = rest.indexOf(anchor) + if (after) 1 else 0
        if (at < 0 || (after && at == 0)) return
        save(cityId, layout.copy(order = rest.take(at) + group + rest.drop(at)))
    }

    @Synchronized
    fun setHidden(cityId: Long, card: Card, hidden: Boolean) {
        val layout = (_state.value[cityId] ?: CardLayout()).normalized()
        save(cityId, layout.copy(hidden = if (hidden) layout.hidden + card else layout.hidden - card))
    }

    @Synchronized
    fun remove(cityId: Long) {
        if (cityId !in _state.value) return
        write(_state.value - cityId)
    }

    private fun save(cityId: Long, layout: CardLayout) = write(_state.value + (cityId to layout))

    private fun write(layouts: Map<Long, CardLayout>) {
        _state.value = layouts
        file.parentFile?.mkdirs()
        file.writeText(ApiJson.encodeToString(StoredLayouts.serializer(), StoredLayouts(layouts)))
    }

    private fun load(): Map<Long, CardLayout> = runCatching {
        ApiJson.decodeFromString(StoredLayouts.serializer(), file.readText()).byCity
    }.getOrDefault(emptyMap())
}
