// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.LazyGridItemInfo
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import eu.akoos.weather.data.Card
import eu.akoos.weather.ui.components.Glyph
import eu.akoos.weather.ui.components.WeatherGlyph
import eu.akoos.weather.ui.theme.Tokens

private const val WOBBLE_DEGREES = 0.25f
private const val WOBBLE_MS = 180
private const val LIFT_SCALE = 1.03f
private const val HIDDEN_ALPHA = 0.4f
private const val SCROLL_EDGE_PX = 180
private const val SCROLL_STEP_PX = 24f
private val EyeButtonSize = 28.dp

class CardDrag(private val state: LazyGridState) {
    var key by mutableStateOf<String?>(null)
        private set
    private var start by mutableStateOf(Offset.Zero)
    private var delta by mutableStateOf(Offset.Zero)

    private fun info(card: String?): LazyGridItemInfo? = state.layoutInfo.visibleItemsInfo.firstOrNull { it.key == card }

    fun translation(): Offset {
        val item = info(key) ?: return Offset.Zero
        return Offset(start.x + delta.x - item.offset.x, start.y + delta.y - item.offset.y)
    }

    fun centerY(): Float? = info(key)?.let { start.y + delta.y + it.size.height / 2f }

    fun start(card: Card) {
        val item = info(card.name) ?: return
        key = card.name
        start = Offset(item.offset.x.toFloat(), item.offset.y.toFloat())
        delta = Offset.Zero
    }

    fun drag(amount: Offset, order: List<Card>, place: (Card, Card, Boolean) -> Unit) {
        delta += amount
        val dragged = info(key) ?: return
        val center = Offset(start.x + delta.x + dragged.size.width / 2f, start.y + delta.y + dragged.size.height / 2f)
        val target = state.layoutInfo.visibleItemsInfo.firstOrNull { item ->
            item.key != key && item.key is String &&
                center.x >= item.offset.x && center.x <= item.offset.x + item.size.width &&
                center.y >= item.offset.y && center.y <= item.offset.y + item.size.height
        } ?: return
        val from = order.indexOfFirst { it.name == key }
        val to = order.indexOfFirst { it.name == target.key }
        if (from >= 0 && to >= 0) place(order[from], order[to], to > from)
    }

    fun end() {
        key = null
        delta = Offset.Zero
    }

    suspend fun autoScroll() {
        val centerY = centerY() ?: return
        val viewport = state.layoutInfo.viewportSize.height
        when {
            centerY < SCROLL_EDGE_PX -> state.scrollBy(-SCROLL_STEP_PX)
            centerY > viewport - SCROLL_EDGE_PX -> state.scrollBy(SCROLL_STEP_PX)
        }
    }
}

@Composable
fun wobble(): State<Float> = rememberInfiniteTransition(label = "wobble").animateFloat(
    initialValue = -WOBBLE_DEGREES,
    targetValue = WOBBLE_DEGREES,
    animationSpec = infiniteRepeatable(tween(WOBBLE_MS, easing = LinearEasing), RepeatMode.Reverse),
    label = "wobble",
)

@Composable
fun EditableCard(
    card: Card,
    editing: Boolean,
    hidden: Boolean,
    drag: CardDrag,
    wobbleDegrees: State<Float>?,
    sign: Float,
    onStartEditing: () -> Unit,
    onDrag: (Offset) -> Unit,
    onToggleHidden: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val dragging = drag.key == card.name
    val latestOnStartEditing by rememberUpdatedState(onStartEditing)
    val latestOnDrag by rememberUpdatedState(onDrag)
    Box(
        modifier
            .zIndex(if (dragging) 1f else 0f)
            .graphicsLayer {
                val shift = if (dragging) drag.translation() else Offset.Zero
                translationX = shift.x
                translationY = shift.y
                rotationZ = if (editing && !dragging) (wobbleDegrees?.value ?: 0f) * sign else 0f
                scaleX = if (dragging) LIFT_SCALE else 1f
                scaleY = if (dragging) LIFT_SCALE else 1f
                alpha = if (hidden) HIDDEN_ALPHA else 1f
            }
            .pointerInput(card) {
                detectDragGesturesAfterLongPress(
                    onDragStart = {
                        latestOnStartEditing()
                        drag.start(card)
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        latestOnDrag(amount)
                    },
                    onDragEnd = drag::end,
                    onDragCancel = drag::end,
                )
            },
    ) {
        content()
        if (editing) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(Tokens.space2)
                    .size(EyeButtonSize)
                    .clip(CircleShape)
                    .background(Tokens.bg)
                    .clickable(onClick = onToggleHidden),
                contentAlignment = Alignment.Center,
            ) {
                WeatherGlyph(if (hidden) Glyph.EyeOff else Glyph.Eye, size = 18.dp, color = Tokens.fgPrimary)
            }
        }
    }
}
