// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.runtime.remember
import eu.akoos.weather.R
import eu.akoos.weather.SearchState
import eu.akoos.weather.data.City
import eu.akoos.weather.ui.components.ListRow
import eu.akoos.weather.ui.theme.Tokens

@Composable
fun CitySearchPanel(
    search: SearchState,
    onQuery: (String) -> Unit,
    onPick: (City) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    Column(modifier) {
        TextField(
            value = query,
            onValueChange = {
                query = it
                onQuery(it)
            },
            modifier = Modifier.fillMaxWidth().focusRequester(focus),
            singleLine = true,
            shape = RoundedCornerShape(Tokens.radiusCard),
            placeholder = { Text(stringResource(R.string.search_hint), color = Tokens.fgMuted) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Tokens.surface,
                unfocusedContainerColor = Tokens.surface,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = Tokens.fgPrimary,
                unfocusedTextColor = Tokens.fgPrimary,
                cursorColor = Tokens.accent,
            ),
        )
        Spacer(Modifier.height(Tokens.space2))
        when {
            search.failed -> Hint(stringResource(R.string.search_failed))
            search.searched && search.results.isEmpty() -> Hint(stringResource(R.string.search_empty))
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(Tokens.space1)) {
                items(search.results, key = { it.id }) { city ->
                    ListRow(onClick = { onPick(city) }) {
                        Column {
                            Text(city.name, style = Tokens.body, color = Tokens.fgPrimary)
                            val detail = listOfNotNull(city.region, city.country).joinToString(", ")
                            if (detail.isNotEmpty()) {
                                Text(detail, style = Tokens.caption, color = Tokens.fgMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Hint(text: String) {
    Text(text, style = Tokens.label, color = Tokens.fgMuted, modifier = Modifier.fillMaxWidth())
}
