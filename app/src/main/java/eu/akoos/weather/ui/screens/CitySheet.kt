// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import eu.akoos.weather.data.City
import eu.akoos.weather.ui.theme.Tokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitySheet(
    cities: List<City>,
    selectedId: Long?,
    onSelect: (Long) -> Unit,
    onMove: (Long, Int) -> Unit,
    onRemove: (Long) -> Unit,
    onAdd: () -> Unit,
    onAllCities: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Tokens.bg, contentColor = Tokens.fgPrimary) {
        Column(
            Modifier.navigationBarsPadding().padding(horizontal = Tokens.space4).padding(bottom = Tokens.space4),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Tokens.space4),
        ) {
            Group(null) {
                CityRows(
                    cities.take(MAX_LISTED_CITIES),
                    selectedId = selectedId,
                    onSelect = {
                        onSelect(it)
                        onDismiss()
                    },
                    onMove = onMove,
                    onRemove = onRemove,
                )
                NewCityRow {
                    onDismiss()
                    onAdd()
                }
            }
            if (cities.size > MAX_LISTED_CITIES) {
                AllCitiesGroup(cities.size) {
                    onDismiss()
                    onAllCities()
                }
            }
        }
    }
}
