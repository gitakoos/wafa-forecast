// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import eu.akoos.weather.R
import eu.akoos.weather.SearchState
import eu.akoos.weather.data.City
import eu.akoos.weather.ui.theme.Tokens

@Composable
fun OnboardingScreen(search: SearchState, onQuery: (String) -> Unit, onPick: (City) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Tokens.bg)
            .statusBarsPadding()
            .imePadding()
            .padding(Tokens.space6),
    ) {
        Spacer(Modifier.height(Tokens.space8))
        Text(stringResource(R.string.onboarding_title), style = Tokens.title, color = Tokens.fgPrimary)
        Spacer(Modifier.height(Tokens.space4))
        CitySearchPanel(search, onQuery, onPick)
    }
}
