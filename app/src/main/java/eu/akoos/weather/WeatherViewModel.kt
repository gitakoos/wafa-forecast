// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather

import android.app.Application
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import eu.akoos.weather.data.CachedForecast
import eu.akoos.weather.data.City
import eu.akoos.weather.data.Card
import eu.akoos.weather.data.CardLayout
import eu.akoos.weather.data.CardLayoutRepository
import eu.akoos.weather.data.CityRepository
import eu.akoos.weather.data.OpenMeteoClient
import eu.akoos.weather.data.CachedRadar
import eu.akoos.weather.data.RadarCache
import eu.akoos.weather.data.RadarFrames
import eu.akoos.weather.data.RainViewerClient
import eu.akoos.weather.data.SETTINGS_FILE
import eu.akoos.weather.data.SettingsRepository
import eu.akoos.weather.data.WIDGET_STYLE_FILE
import eu.akoos.weather.data.WidgetStyle
import eu.akoos.weather.data.WidgetStyleRepository
import eu.akoos.weather.data.WeatherCache
import eu.akoos.weather.data.isStale
import eu.akoos.weather.domain.Forecast
import eu.akoos.weather.domain.ForecastMapper
import eu.akoos.weather.widget.WeatherWidget
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import java.io.File

data class CityWeather(val forecast: Forecast, val fetchedAtMillis: Long)

data class HomeState(
    val cities: List<City> = emptyList(),
    val selected: City? = null,
    val weather: Map<Long, CityWeather> = emptyMap(),
    val pulling: Boolean = false,
    val refreshFailed: Boolean = false,
    val radar: RadarFrames? = null,
    val language: String = "en",
    val layouts: Map<Long, CardLayout> = emptyMap(),
    val widgetStyle: WidgetStyle = WidgetStyle(),
) {
    val current: CityWeather? get() = selected?.let { weather[it.id] }
}

data class SearchState(
    val results: List<City> = emptyList(),
    val loading: Boolean = false,
    val failed: Boolean = false,
    val searched: Boolean = false,
)

class WeatherViewModel(app: Application) : AndroidViewModel(app) {
    private val http = OkHttpClient()
    private val api = OpenMeteoClient(http)
    private val radarApi = RainViewerClient(http)
    private val cities = CityRepository(File(app.filesDir, "cities.json"))
    private val layouts = CardLayoutRepository(File(app.filesDir, "layouts.json"))
    private val cache = WeatherCache(File(app.filesDir, "forecasts"))
    private val radarCache = RadarCache(File(app.filesDir, "radar.json"))
    private val settings = SettingsRepository(File(app.filesDir, SETTINGS_FILE))
    private val widgetStyles = WidgetStyleRepository(File(app.filesDir, WIDGET_STYLE_FILE))

    private val _home = MutableStateFlow(HomeState())
    val home: StateFlow<HomeState> = _home.asStateFlow()

    private val _search = MutableStateFlow(SearchState())
    val search: StateFlow<SearchState> = _search.asStateFlow()

    private var refreshJob: Job? = null
    private var searchJob: Job? = null
    private var lastSelectedId: Long? = null
    private var radarFetchedAt: Long? = null

    init {
        val initial = cities.state.value
        val cachedRadar = radarCache.read()
        radarFetchedAt = cachedRadar?.fetchedAtMillis
        _home.value = HomeState(
            radar = cachedRadar?.frames,
            cities = initial.cities,
            selected = initial.selected,
            weather = initial.cities.mapNotNull { city -> readCached(city)?.let { city.id to it } }.toMap(),
            language = settings.state.value.effectiveLanguage,
            layouts = layouts.state.value,
            widgetStyle = widgetStyles.state.value,
        )
        lastSelectedId = initial.selectedId
        scheduleRefresh(delayMs = OPEN_REFRESH_DELAY_MS)
        viewModelScope.launch { updateWidget() }
        viewModelScope.launch { widgetStyles.state.collect { value -> _home.update { it.copy(widgetStyle = value) } } }
        viewModelScope.launch { layouts.state.collect { value -> _home.update { it.copy(layouts = value) } } }
        viewModelScope.launch {
            cities.state.collect { state ->
                _home.update { it.copy(cities = state.cities, selected = state.selected) }
                if (state.selectedId != lastSelectedId) {
                    lastSelectedId = state.selectedId
                    onSelected(state.selected)
                }
            }
        }
    }

    fun refresh() {
        val city = _home.value.selected ?: return
        refreshJob?.cancel()
        _home.update { it.copy(pulling = true) }
        refreshJob = viewModelScope.launch { refresh(city, force = true) }
    }

    fun refreshIfStale() = scheduleRefresh(delayMs = OPEN_REFRESH_DELAY_MS)

    fun selectCity(id: Long) = cities.select(id)

    fun setLanguage(code: String) {
        settings.setLanguage(code)
        _home.update { it.copy(language = code) }
    }

    fun addCity(city: City) {
        cities.add(city)
        clearSearch()
    }

    fun moveCity(id: Long, offset: Int) = cities.move(id, offset)

    fun moveCard(cityId: Long, card: Card, offset: Int) = layouts.move(cityId, card, offset)

    fun placeCards(cityId: Long, group: List<Card>, anchor: Card, after: Boolean) = layouts.place(cityId, group, anchor, after)

    fun resetCards(cityId: Long) = layouts.remove(cityId)

    fun setWidgetStyle(change: (WidgetStyle) -> WidgetStyle) {
        widgetStyles.update(change)
        viewModelScope.launch { updateWidget() }
    }

    fun setCardHidden(cityId: Long, card: Card, hidden: Boolean) = layouts.setHidden(cityId, card, hidden)

    fun removeCity(id: Long) {
        cities.remove(id)
        layouts.remove(id)
        cache.delete(id)
        _home.update { it.copy(weather = it.weather - id) }
    }

    fun search(query: String) {
        searchJob?.cancel()
        if (query.trim().length < MIN_QUERY) {
            _search.value = SearchState()
            return
        }
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            _search.update { it.copy(loading = true, failed = false) }
            try {
                _search.value = SearchState(results = api.searchCities(query, _home.value.language), searched = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _search.value = SearchState(failed = true)
            }
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _search.value = SearchState()
    }

    private fun readCached(city: City): CityWeather? {
        val cached = cache.read(city.id) ?: return null
        val forecast = runCatching { ForecastMapper.map(cached.forecast) }.getOrNull() ?: return null
        return CityWeather(forecast, cached.fetchedAtMillis)
    }

    private fun onSelected(city: City?) {
        refreshJob?.cancel()
        _home.update { it.copy(pulling = false, refreshFailed = false) }
        viewModelScope.launch { updateWidget() }
        scheduleRefresh(delayMs = 0)
    }

    private fun scheduleRefresh(delayMs: Long) {
        val city = _home.value.selected ?: return
        if (_home.value.pulling) return
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            delay(delayMs)
            refresh(city, force = false)
        }
    }

    private suspend fun refresh(city: City, force: Boolean) {
        val stale = isStale(_home.value.weather[city.id]?.fetchedAtMillis, System.currentTimeMillis(), STALE_MS)
        if (!force && !stale) {
            refreshRadar(force = false)
            return
        }
        try {
            val dto = api.forecast(city.latitude, city.longitude)
            val now = System.currentTimeMillis()
            val forecast = ForecastMapper.map(dto)
            cache.write(city.id, CachedForecast(now, dto))
            _home.update {
                it.copy(
                    weather = it.weather + (city.id to CityWeather(forecast, now)),
                    pulling = false,
                    refreshFailed = false,
                )
            }
            updateWidget()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _home.update { it.copy(pulling = false, refreshFailed = true) }
        }
        refreshRadar(force)
    }

    private suspend fun updateWidget() {
        try {
            WeatherWidget().updateAll(getApplication<Application>())
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    private suspend fun refreshRadar(force: Boolean) {
        val now = System.currentTimeMillis()
        if (!force && !isStale(radarFetchedAt, now, RADAR_STALE_MS)) return
        try {
            val frames = radarApi.frames()
            radarFetchedAt = now
            radarCache.write(CachedRadar(now, frames))
            _home.update { it.copy(radar = frames) }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    private companion object {
        const val STALE_MS = 5 * 60 * 1000L
        const val RADAR_STALE_MS = 10 * 60 * 1000L
        const val OPEN_REFRESH_DELAY_MS = 1000L
        const val MIN_QUERY = 2
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}
