// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import eu.akoos.weather.WeatherViewModel

@Composable
fun AppRoot(vm: WeatherViewModel = viewModel()) {
    val home by vm.home.collectAsStateWithLifecycle()
    val search by vm.search.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refreshIfStale() }

    if (home.cities.isEmpty()) {
        OnboardingScreen(search, onQuery = vm::search, onPick = vm::addCity)
    } else {
        HomeScreen(
            home = home,
            search = search,
            onRefresh = vm::refresh,
            onSelectCity = vm::selectCity,
            onRemoveCity = vm::removeCity,
            onMoveCity = vm::moveCity,
            onMoveCard = vm::moveCard,
            onPlaceCards = vm::placeCards,
            onResetCards = vm::resetCards,
            onSetCardHidden = vm::setCardHidden,
            onQuery = vm::search,
            onAddCity = vm::addCity,
            onClearSearch = vm::clearSearch,
            onLanguage = vm::setLanguage,
            onWidgetStyle = vm::setWidgetStyle,
        )
    }
}
