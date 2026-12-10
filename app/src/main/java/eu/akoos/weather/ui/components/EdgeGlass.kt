// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import eu.akoos.weather.ui.theme.Tokens

@Composable
fun BottomFade(modifier: Modifier = Modifier) {
    val sideInset = Tokens.space4 + Tokens.barButton / 2
    Box(
        modifier.drawBehind {
            val h = size.height
            val w = size.width
            val bg = Tokens.bg
            val stripTop = h * STRIP_START
            drawRect(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.4f to bg.copy(alpha = 0.4f),
                    0.75f to bg.copy(alpha = 0.85f),
                    1f to bg,
                    startY = stripTop,
                    endY = h,
                ),
                topLeft = Offset(0f, stripTop),
                size = Size(w, h - stripTop),
            )
            val inset = sideInset.toPx()
            listOf(inset, w - inset).forEach { x ->
                drawRect(
                    Brush.radialGradient(
                        0f to bg,
                        0.4f to bg.copy(alpha = 0.9f),
                        0.75f to bg.copy(alpha = 0.4f),
                        1f to Color.Transparent,
                        center = Offset(x, h),
                        radius = h * ARC_RADIUS,
                    ),
                )
            }
        },
    )
}

private const val STRIP_START = 0.3f
private const val ARC_RADIUS = 1.0f

@Composable
fun StatusFade(modifier: Modifier = Modifier) {
    Box(
        modifier.background(
            Brush.verticalGradient(0f to Tokens.bg, 0.55f to Tokens.bg.copy(alpha = 0.85f), 1f to Color.Transparent),
        ),
    )
}

@Composable
fun BarButton(glyph: Glyph, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.size(Tokens.barButton).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { WeatherGlyph(glyph, size = 24.dp) }
}

@Composable
fun PageDots(count: Int, selected: Int, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(Tokens.space2), verticalAlignment = Alignment.CenterVertically) {
        repeat(count) { index ->
            Box(
                Modifier
                    .size(Tokens.dot)
                    .clip(CircleShape)
                    .background(if (index == selected) Tokens.fgPrimary else Tokens.fgMuted.copy(alpha = 0.45f)),
            )
        }
    }
}
