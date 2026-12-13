/*
 * Apex Launcher (derivative of Zalith Launcher 2)
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 * Additional Terms: see APEX_LICENSE.md (GPL-3.0 Section 7).
 *
 * Liquid press spring physics and elastic LiquidBlob indicator adapted from
 * Cryogenic Launcher — created by RussoViller (https://github.com/RussoViller/Cryogenic-Launcher),
 * Copyright (C) 2026 RussoViller, under the GNU General Public License v3.0.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/**
 * Elastic liquid press feedback: squishes slightly on press and springs back on release.
 */
@Composable
fun Modifier.apexLiquidPress(
    interaction: InteractionSource,
    enabled: Boolean = true,
): Modifier {
    if (!enabled) return this
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) PRESS_SQUISH_SCALE else 1f,
        animationSpec = spring(
            dampingRatio = PRESS_SPRING_DAMPING,
            stiffness = PRESS_SPRING_STIFFNESS
        ),
        label = "apexLiquidPress"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Elastic liquid droplet indicator that stretches and glides between selected navigation items:
 * the leading edge springs ahead rapidly while the trailing edge follows with elastic lag.
 */
class ApexLiquidBlob(private val vertical: Boolean) {
    private val lead = Animatable(0f)
    private val trail = Animatable(0f)
    private var crossStart by mutableStateOf(0f)
    private var crossEnd by mutableStateOf(0f)
    private var ready by mutableStateOf(false)
    private var target by mutableStateOf<Pair<Float, Float>?>(null)

    /** Reports the selected item's bounds within its parent container. */
    fun report(position: Offset, width: Int, height: Int) {
        val main = if (vertical) position.y to position.y + height else position.x to position.x + width
        if (vertical) {
            crossStart = position.x
            crossEnd = position.x + width
        } else {
            crossStart = position.y
            crossEnd = position.y + height
        }
        if (target != main) target = main
    }

    @Composable
    fun Animate() {
        val currentTarget = target
        LaunchedEffect(currentTarget) {
            if (currentTarget == null) return@LaunchedEffect
            if (!ready) {
                lead.snapTo(currentTarget.first)
                trail.snapTo(currentTarget.second)
                ready = true
                return@LaunchedEffect
            }
            val forward = currentTarget.first > lead.value
            val fast = spring<Float>(dampingRatio = FAST_DAMPING, stiffness = FAST_STIFFNESS)
            val slow = spring<Float>(dampingRatio = SLOW_DAMPING, stiffness = SLOW_STIFFNESS)
            coroutineScope {
                launch { lead.animateTo(currentTarget.first, if (forward) slow else fast) }
                launch { trail.animateTo(currentTarget.second, if (forward) fast else slow) }
            }
        }
    }

    internal fun DrawScope.draw(colors: List<Color>, glow: Color) {
        if (!ready) return
        val a = minOf(lead.value, trail.value)
        val b = maxOf(lead.value, trail.value)
        val topLeft = if (vertical) Offset(crossStart, a) else Offset(a, crossStart)
        val size = if (vertical) Size(crossEnd - crossStart, b - a) else Size(b - a, crossEnd - crossStart)
        if (size.width <= 0f || size.height <= 0f) return

        val cornerPx = minOf(size.width, size.height) * BLOB_CORNER_FRACTION
        val radius = CornerRadius(cornerPx)

        // Soft luminous outer halo
        for (i in 1..GLOW_RINGS) {
            val grow = i * GLOW_RING_STEP_DP.toPx()
            drawRoundRect(
                color = glow.copy(alpha = GLOW_BASE_ALPHA / i),
                topLeft = Offset(topLeft.x - grow, topLeft.y - grow),
                size = Size(size.width + grow * 2f, size.height + grow * 2f),
                cornerRadius = CornerRadius(radius.x + grow),
                style = Stroke(GLOW_STROKE_DP.toPx())
            )
        }

        // Translucent liquid gradient fill
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = colors,
                start = topLeft,
                end = Offset(topLeft.x + size.width, topLeft.y + size.height * FILL_GRADIENT_Y_FRACTION)
            ),
            topLeft = topLeft,
            size = size,
            cornerRadius = radius
        )

        // Upper specular sheen
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = SHEEN_TOP_ALPHA),
                    Color.White.copy(alpha = SHEEN_MID_ALPHA),
                    Color.Transparent
                ),
                startY = topLeft.y,
                endY = topLeft.y + size.height
            ),
            topLeft = topLeft,
            size = size,
            cornerRadius = radius
        )

        // Crisp specular glass rim
        drawRoundRect(
            color = Color.White.copy(alpha = RIM_ALPHA),
            topLeft = topLeft,
            size = size,
            cornerRadius = radius,
            style = Stroke(RIM_STROKE_DP.toPx())
        )
    }
}

/** Draws the animated liquid blob behind navigation items (place after container padding). */
fun Modifier.apexLiquidBlob(
    blob: ApexLiquidBlob,
    colors: List<Color>,
    glow: Color
): Modifier = this.drawBehind { with(blob) { draw(colors, glow) } }

/** Reports this item's bounds to [blob] when selected. */
fun Modifier.apexLiquidBlobTarget(
    blob: ApexLiquidBlob?,
    selected: Boolean
): Modifier = if (blob == null || !selected) {
    this
} else {
    this.onGloballyPositioned { coordinates ->
        blob.report(coordinates.positionInParent(), coordinates.size.width, coordinates.size.height)
    }
}

private const val PRESS_SQUISH_SCALE = 0.93f
private const val PRESS_SPRING_DAMPING = 0.42f
private const val PRESS_SPRING_STIFFNESS = 520f
private const val FAST_DAMPING = 0.72f
private const val FAST_STIFFNESS = 620f
private const val SLOW_DAMPING = 0.58f
private const val SLOW_STIFFNESS = 210f
private const val BLOB_CORNER_FRACTION = 0.32f
private const val GLOW_RINGS = 3
private val GLOW_RING_STEP_DP = 1.8.dp
private val GLOW_STROKE_DP = 1.6.dp
private const val GLOW_BASE_ALPHA = 0.14f
private const val FILL_GRADIENT_Y_FRACTION = 0.45f
private const val SHEEN_TOP_ALPHA = 0.36f
private const val SHEEN_MID_ALPHA = 0.06f
private const val RIM_ALPHA = 0.55f
private val RIM_STROKE_DP = 1.2.dp
