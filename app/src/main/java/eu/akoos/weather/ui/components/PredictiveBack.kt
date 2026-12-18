// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.components

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.shape.RoundedCornerShape
import kotlin.coroutines.cancellation.CancellationException
import eu.akoos.weather.ui.theme.Tokens

private const val MIN_SCALE = 0.9f
private const val MIN_ALPHA = 0.6f

@Composable
fun PredictiveBack(onBack: () -> Unit, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    var progress by remember { mutableFloatStateOf(0f) }
    PredictiveBackHandler { events ->
        try {
            events.collect { progress = it.progress }
            onBack()
        } catch (cancelled: CancellationException) {
            progress = 0f
            throw cancelled
        }
    }
    Box(
        modifier
            .graphicsLayer {
                val scale = 1f - (1f - MIN_SCALE) * progress
                scaleX = scale
                scaleY = scale
                alpha = 1f - (1f - MIN_ALPHA) * progress
            }
            .clip(RoundedCornerShape(Tokens.space8 * progress)),
    ) { content() }
}
