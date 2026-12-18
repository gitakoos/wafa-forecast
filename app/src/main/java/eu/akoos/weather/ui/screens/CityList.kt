// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.zIndex
import eu.akoos.weather.R
import eu.akoos.weather.data.City
import eu.akoos.weather.ui.components.Glyph
import eu.akoos.weather.ui.components.ListRow
import eu.akoos.weather.ui.components.WeatherGlyph
import eu.akoos.weather.ui.theme.Tokens
import kotlin.math.roundToInt

const val MAX_LISTED_CITIES = 3

@Composable
fun <T> ReorderableColumn(
    items: List<T>,
    key: (T) -> Any,
    onMove: (T, Int) -> Unit,
    onClickItem: ((T) -> Unit)? = null,
    row: @Composable RowScope.(item: T, handle: Modifier) -> Unit,
) {
    var draggingKey by remember { mutableStateOf<Any?>(null) }
    var dragY by remember { mutableFloatStateOf(0f) }
    val rowPx = with(LocalDensity.current) { Tokens.rowHeight.toPx() }
    val latestItems by rememberUpdatedState(items)
    val latestMove by rememberUpdatedState(onMove)
    val dragIndex = items.indexOfFirst { key(it) == draggingKey }
    val target = if (dragIndex < 0) -1 else (dragIndex + (dragY / rowPx).roundToInt()).coerceIn(0, items.lastIndex)

    fun finishDrag() {
        val from = latestItems.indexOfFirst { key(it) == draggingKey }
        if (from >= 0) {
            val to = (from + (dragY / rowPx).roundToInt()).coerceIn(0, latestItems.lastIndex)
            if (to != from) latestMove(latestItems[from], to - from)
        }
        draggingKey = null
        dragY = 0f
    }

    Column {
        items.forEachIndexed { index, item ->
            val itemKey = key(item)
            val dragging = itemKey == draggingKey
            val shift = when {
                dragIndex < 0 || dragging -> 0f
                index in (dragIndex + 1)..target -> -rowPx
                index in target until dragIndex -> rowPx
                else -> 0f
            }
            val animatedShift by animateFloatAsState(shift, label = "rowShift")
            val handle = Modifier.pointerInput(itemKey) {
                detectDragGestures(
                    onDragStart = {
                        draggingKey = itemKey
                        dragY = 0f
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        dragY += amount.y
                    },
                    onDragEnd = ::finishDrag,
                    onDragCancel = {
                        draggingKey = null
                        dragY = 0f
                    },
                )
            }
            Column(
                Modifier
                    .zIndex(if (dragging) 1f else 0f)
                    .graphicsLayer { translationY = if (dragging) dragY else animatedShift }
                    .background(if (dragging) Tokens.line else Tokens.surface),
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(Tokens.rowHeight - Tokens.hairline)
                        .then(if (onClickItem != null) Modifier.clickable { onClickItem(item) } else Modifier),
                    verticalAlignment = Alignment.CenterVertically,
                ) { row(item, handle) }
                RowDivider()
            }
        }
    }
}

@Composable
fun RowScope.GripHandle(handle: Modifier) {
    WeatherGlyph(
        Glyph.Grip,
        size = Tokens.glyphXl,
        color = Tokens.fgMuted,
        modifier = Modifier.padding(start = Tokens.space3).then(handle).padding(Tokens.space2),
    )
    Spacer(Modifier.size(Tokens.space2))
}

@Composable
fun CityRows(
    cities: List<City>,
    selectedId: Long?,
    onSelect: ((Long) -> Unit)?,
    onMove: (Long, Int) -> Unit,
    onRemove: (Long) -> Unit,
) {
    ReorderableColumn(
        items = cities,
        key = { it.id },
        onMove = { city, offset -> onMove(city.id, offset) },
        onClickItem = onSelect?.let { select -> { city: City -> select(city.id) } },
    ) { city, handle ->
        GripHandle(handle)
        if (selectedId != null) {
            Box(
                Modifier
                    .size(Tokens.dot)
                    .clip(CircleShape)
                    .background(if (city.id == selectedId) Tokens.accent else Tokens.surface),
            )
            Spacer(Modifier.size(Tokens.space3))
        }
        Text(city.name, style = Tokens.body, color = Tokens.fgPrimary, modifier = Modifier.weight(1f))
        WeatherGlyph(
            Glyph.Close,
            size = Tokens.glyphMd,
            color = Tokens.fgMuted,
            modifier = Modifier
                .clickable(onClickLabel = stringResource(R.string.remove_city)) { onRemove(city.id) }
                .padding(Tokens.space3),
        )
    }
}

@Composable
fun NewCityRow(onClick: () -> Unit) {
    ListRow(onClick = onClick) {
        WeatherGlyph(Glyph.Plus, size = Tokens.glyphMd, color = Tokens.accent)
        Spacer(Modifier.size(Tokens.space3))
        Text(stringResource(R.string.add_city), style = Tokens.body, color = Tokens.accent)
    }
}

@Composable
fun AllCitiesGroup(count: Int, onClick: () -> Unit) {
    Group(null) {
        ListRow(onClick = onClick) {
            Text(stringResource(R.string.all_cities), style = Tokens.body, color = Tokens.fgPrimary, modifier = Modifier.weight(1f))
            Text("$count", style = Tokens.body, color = Tokens.fgMuted)
            Spacer(Modifier.size(Tokens.space1))
            WeatherGlyph(Glyph.Chevron, size = Tokens.glyphMd, color = Tokens.fgMuted, modifier = Modifier.rotate(-90f))
        }
    }
}
