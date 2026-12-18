// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable
import java.io.File

@Serializable
data class CityState(val cities: List<City> = emptyList(), val selectedId: Long? = null) {
    val selected: City? get() = cities.firstOrNull { it.id == selectedId }
}

class CityRepository(private val file: File) {
    private val _state = MutableStateFlow(load())
    val state: StateFlow<CityState> = _state

    @Synchronized
    fun add(city: City) {
        val current = _state.value
        val cities = if (current.cities.any { it.id == city.id }) current.cities else current.cities + city
        save(CityState(cities, city.id))
    }

    @Synchronized
    fun select(id: Long) {
        val current = _state.value
        if (current.cities.any { it.id == id }) save(current.copy(selectedId = id))
    }

    @Synchronized
    fun remove(id: Long) {
        val current = _state.value
        val cities = current.cities.filterNot { it.id == id }
        val selectedId = if (current.selectedId == id) cities.firstOrNull()?.id else current.selectedId
        save(CityState(cities, selectedId))
    }

    @Synchronized
    fun move(id: Long, offset: Int) {
        val current = _state.value
        val from = current.cities.indexOfFirst { it.id == id }
        val to = from + offset
        if (from < 0 || to !in current.cities.indices) return
        val cities = current.cities.toMutableList().apply { add(to, removeAt(from)) }
        save(current.copy(cities = cities))
    }

    private fun save(state: CityState) {
        _state.value = state
        file.parentFile?.mkdirs()
        file.writeText(ApiJson.encodeToString(CityState.serializer(), state))
    }

    private fun load(): CityState = runCatching {
        ApiJson.decodeFromString(CityState.serializer(), file.readText())
    }.getOrDefault(CityState())
}
