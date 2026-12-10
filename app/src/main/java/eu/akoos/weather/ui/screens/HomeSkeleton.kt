// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import eu.akoos.weather.ui.theme.Tokens

private const val PULSE_MS = 900
private const val PULSE_LOW = 0.45f

@Composable
fun HomeSkeleton() {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val pulse by transition.animateFloat(
        initialValue = PULSE_LOW,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(PULSE_MS), RepeatMode.Reverse),
        label = "skeletonPulse",
    )
    Column(Modifier.alpha(pulse), verticalArrangement = Arrangement.spacedBy(Tokens.space4)) {
        Box(Modifier.width(160.dp).height(76.dp).block())
        Box(Modifier.width(120.dp).height(20.dp).block())
        Box(Modifier.fillMaxWidth().height(172.dp).block())
        Box(Modifier.fillMaxWidth().height(388.dp).block())
        Box(Modifier.fillMaxWidth().height(412.dp).block())
        repeat(3) {
            Row(horizontalArrangement = Arrangement.spacedBy(Tokens.space3)) {
                Box(Modifier.weight(1f).height(104.dp).block())
                Box(Modifier.weight(1f).height(104.dp).block())
            }
        }
    }
}

private fun Modifier.block(): Modifier = this
    .background(Tokens.surface, RoundedCornerShape(Tokens.radiusCard))
