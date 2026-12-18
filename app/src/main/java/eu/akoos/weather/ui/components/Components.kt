// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.ui.components

import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import eu.akoos.weather.ui.theme.Tokens

@Composable
fun WeatherCard(
    modifier: Modifier = Modifier,
    label: String? = null,
    trailing: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Tokens.radiusCard))
            .background(Tokens.surface)
            .padding(Tokens.space4),
    ) {
        if (label != null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SectionLabel(label)
                if (trailing != null) {
                    Text(trailing, style = Tokens.caption, color = Tokens.fgMuted)
                }
            }
            Spacer(Modifier.height(Tokens.space3))
        }
        content()
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(text.uppercase(), modifier, style = Tokens.caption, color = Tokens.fgMuted)
}

@Composable
fun CityPill(
    name: String,
    visible: Boolean,
    backdrop: GraphicsLayer,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass by animateFloatAsState(if (visible) 1f else 0f, label = "pillGlass")
    var origin by remember { mutableStateOf(Offset.Zero) }
    val blurs = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    Box(
        modifier
            .height(Tokens.pillHeight)
            .onGloballyPositioned { origin = it.positionInRoot() }
            .shadow(
                elevation = Tokens.pillElevation * glass,
                shape = CircleShape,
                ambientColor = Color.Black,
                spotColor = Color.Black,
            )
            .clip(CircleShape)
            .graphicsLayer { alpha = glass }
            .clickable(enabled = visible, onClick = onClick),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (glass > 0f) {
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        alpha = glass
                        if (blurs) renderEffect = BlurEffect(BLUR_RADIUS, BLUR_RADIUS, TileMode.Clamp)
                    }
                    .drawBehind {
                        drawRect(Tokens.bg)
                        translate(-origin.x, -origin.y) { drawLayer(backdrop) }
                    },
            )
            Box(
                Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = (if (blurs) 0.10f else 0.86f) * glass))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.14f * glass),
                                Color.White.copy(alpha = 0.04f * glass),
                            ),
                        ),
                    )
                    .border(
                        Tokens.hairline,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.34f * glass),
                                Color.White.copy(alpha = 0.06f * glass),
                            ),
                        ),
                        CircleShape,
                    ),
            )
        }
        Text(
            name,
            style = Tokens.title.copy(fontWeight = FontWeight.Medium),
            color = Tokens.fgPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = Tokens.space3),
        )
    }
}

private const val BLUR_RADIUS = 22f

@Composable
fun StatTile(label: String, value: String, sub: String?, modifier: Modifier = Modifier) {
    WeatherCard(modifier) {
        SectionLabel(label)
        Spacer(Modifier.height(Tokens.space2))
        Text(value, style = Tokens.title, color = Tokens.fgPrimary)
        Spacer(Modifier.height(Tokens.space1))
        Text(sub ?: " ", style = Tokens.caption, color = Tokens.fgMuted)
    }
}

@Composable
fun ListRow(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Tokens.space4, vertical = Tokens.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) { content() }
}
