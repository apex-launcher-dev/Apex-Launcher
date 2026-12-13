/*
 * Apex Launcher (derivative of Zalith Launcher 2)
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 * Additional Terms: see APEX_LICENSE.md (GPL-3.0 Section 7).
 *
 * Android 13+ AGSL Liquid Glass lens refraction and backdrop capture adapted from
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

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.GraphicsContext
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.TraversableNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.findNearestAncestor
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.LocalGraphicsContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.min

/**
 * Shared recorded launcher backdrop layer for Android 13+ AGSL GPU Liquid Glass lens refraction.
 * Falls back cleanly on Android 12 and below where [RuntimeShader] is unavailable.
 */
object ApexLiquidGlassBackdrop {
    val supported: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    var layer by mutableStateOf<GraphicsLayer?>(null)
        private set

    var origin by mutableStateOf(Offset.Zero)
        private set

    private var owner: Any? = null

    internal fun publish(owner: Any, layer: GraphicsLayer, origin: Offset) {
        this.owner = owner
        if (this.layer !== layer) this.layer = layer
        if (this.origin != origin) this.origin = origin
    }

    internal fun withdraw(owner: Any) {
        if (this.owner !== owner) return
        this.owner = null
        layer = null
    }

    val active: Boolean
        get() = supported && layer != null
}

/**
 * Records the launcher background (custom wallpaper or ambient backdrop) into a GPU [GraphicsLayer]
 * so foreground Liquid Glass surfaces can refract it with an AGSL lens shader on Android 13+.
 * Must be placed only on a background sibling layer, never on an ancestor of glass panels.
 */
fun Modifier.apexBackdropSource(enabled: Boolean = true): Modifier =
    if (!ApexLiquidGlassBackdrop.supported) this else this then ApexBackdropSourceElement(enabled)

private data class ApexBackdropSourceElement(
    val enabled: Boolean
) : ModifierNodeElement<ApexBackdropSourceNode>() {
    override fun create() = ApexBackdropSourceNode(enabled)
    override fun update(node: ApexBackdropSourceNode) {
        if (node.enabled != enabled) {
            node.enabled = enabled
            node.invalidateDraw()
        }
    }
}

private class ApexBackdropSourceNode(
    var enabled: Boolean
) : Modifier.Node(),
    DrawModifierNode,
    GlobalPositionAwareModifierNode,
    CompositionLocalConsumerModifierNode {

    private var context: GraphicsContext? = null
    private var layer: GraphicsLayer? = null
    private var origin = Offset.Zero

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        val position = coordinates.positionOnScreen()
        if (position.isSpecified && position != origin) {
            origin = position
            invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        if (!enabled) {
            ApexLiquidGlassBackdrop.withdraw(this@ApexBackdropSourceNode)
            drawContent()
            return
        }
        val target = layer ?: currentValueOf(LocalGraphicsContext).let { graphics ->
            context = graphics
            graphics.createGraphicsLayer().also { layer = it }
        }
        target.record { this@draw.drawContent() }
        drawLayer(target)
        ApexLiquidGlassBackdrop.publish(this@ApexBackdropSourceNode, target, origin)
    }

    override fun onDetach() {
        ApexLiquidGlassBackdrop.withdraw(this)
        layer?.let { context?.releaseGraphicsLayer(it) }
        layer = null
        context = null
    }
}

private object ApexLensTraverseKey

/** Set to true to disable AGSL lens refraction in a subtree (e.g., overlays above opaque dialogs). */
val LocalApexLensOff = compositionLocalOf { false }

/**
 * Draws the refracted launcher backdrop behind this element using a cached Android 13+ AGSL
 * rounded-rectangle lens shader (edge bend, subtle chromatic dispersion, directional rim light,
 * and gentle frost blur). Place directly after [androidx.compose.ui.draw.clip].
 */
internal fun Modifier.apexLiquidLens(
    shape: Shape,
    frostDp: Dp = DEFAULT_LENS_FROST_DP,
    enabled: Boolean = true,
): Modifier = if (!ApexLiquidGlassBackdrop.supported || !enabled) {
    this
} else {
    this then ApexLensElement(shape = shape, frostDp = frostDp)
}

private data class ApexLensElement(
    val shape: Shape,
    val frostDp: Dp,
) : ModifierNodeElement<ApexLensNode>() {
    override fun create() = ApexLensNode(shape = shape, frostDp = frostDp)
    override fun update(node: ApexLensNode) {
        if (node.shape != shape || node.frostDp != frostDp) {
            node.shape = shape
            node.frostDp = frostDp
            node.dirty = true
            node.invalidateDraw()
        }
    }
}

private class ApexLensNode(
    var shape: Shape,
    var frostDp: Dp,
) : Modifier.Node(),
    DrawModifierNode,
    GlobalPositionAwareModifierNode,
    CompositionLocalConsumerModifierNode,
    TraversableNode {

    override val traverseKey: Any get() = ApexLensTraverseKey

    private var nested = false
    private var context: GraphicsContext? = null
    private var lens: GraphicsLayer? = null
    private var effectSize = IntSize.Zero
    var dirty = true
    private var origin = Offset.Zero
    private var hasOrigin = false

    override fun onAttach() {
        nested = findNearestAncestor(this) != null
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        val position = coordinates.positionOnScreen()
        if (!position.isSpecified || (hasOrigin && position == origin)) return
        origin = position
        hasOrigin = true
        invalidateDraw()
    }

    override fun ContentDrawScope.draw() {
        val backdrop = ApexLiquidGlassBackdrop.layer
        val from = ApexLiquidGlassBackdrop.origin
        if (nested || backdrop == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            currentValueOf(LocalApexLensOff)
        ) {
            drawContent()
            return
        }
        val w = size.width.toInt()
        val h = size.height.toInt()
        if (w <= 0 || h <= 0) {
            drawContent()
            return
        }
        val target = lens ?: currentValueOf(LocalGraphicsContext).let { graphics ->
            context = graphics
            graphics.createGraphicsLayer().also { lens = it }
        }
        val current = IntSize(w, h)
        if (dirty || current != effectSize) {
            applyEffect(target, current)
            effectSize = current
            dirty = false
        }
        target.record(current) {
            translate(from.x - origin.x, from.y - origin.y) {
                drawLayer(backdrop)
            }
        }
        drawLayer(target)
        drawContent()
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun ContentDrawScope.applyEffect(target: GraphicsLayer, size: IntSize) {
        val minSide = min(size.width, size.height).toFloat()
        val rawRadius = when (val s = shape) {
            is CornerBasedShape -> s.topStart.toPx(Size(size.width.toFloat(), size.height.toFloat()), this)
            else -> DEFAULT_FALLBACK_CORNER_DP.toPx()
        }
        val radius = rawRadius.coerceIn(0f, minSide / 2f)
        val edge = min(MAX_LENS_EDGE_DP.toPx(), minSide * EDGE_MIN_SIDE_FRACTION).coerceAtLeast(2f)
        val frost = frostDp.toPx().coerceAtLeast(0f)
        target.renderEffect = ApexLensEffectCache.get(size.width, size.height, radius, edge, frost)
    }

    override fun onDetach() {
        lens?.let { context?.releaseGraphicsLayer(it) }
        lens = null
        context = null
        dirty = true
        hasOrigin = false
    }
}

private object ApexLensEffectCache {
    private var shader: Any? = null
    private val cache = object : LinkedHashMap<Long, androidx.compose.ui.graphics.RenderEffect>(32, 0.75f, true) {
        override fun removeEldestEntry(
            eldest: MutableMap.MutableEntry<Long, androidx.compose.ui.graphics.RenderEffect>?
        ) = size > MAX_CACHED_EFFECTS
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun get(
        w: Int,
        h: Int,
        radius: Float,
        edge: Float,
        frost: Float
    ): androidx.compose.ui.graphics.RenderEffect {
        val key = (w.toLong() shl 42) xor
            (h.toLong() shl 24) xor
            (radius.toInt().toLong() shl 12) xor
            (edge.toInt().toLong() shl 6) xor
            frost.toInt().toLong()
        cache[key]?.let { return it }

        val runtime = (shader as? RuntimeShader) ?: RuntimeShader(APEX_LENS_SHADER).also { shader = it }
        runtime.setFloatUniform("size", w.toFloat(), h.toFloat())
        runtime.setFloatUniform("radius", radius)
        runtime.setFloatUniform("edge", edge)
        runtime.setFloatUniform("strength", edge * LENS_STRENGTH_FACTOR)
        runtime.setFloatUniform("dispersion", LENS_DISPERSION)

        val lensEffect = RenderEffect.createRuntimeShaderEffect(runtime, "content")
        val finalEffect = if (frost >= 0.5f) {
            val blur = RenderEffect.createBlurEffect(frost, frost, Shader.TileMode.CLAMP)
            RenderEffect.createChainEffect(lensEffect, blur)
        } else {
            lensEffect
        }
        return finalEffect.asComposeRenderEffect().also { cache[key] = it }
    }
}

private val DEFAULT_LENS_FROST_DP = 2.5.dp
private val DEFAULT_FALLBACK_CORNER_DP = 20.dp
private val MAX_LENS_EDGE_DP = 24.dp
private const val EDGE_MIN_SIDE_FRACTION = 0.34f
private const val LENS_STRENGTH_FACTOR = 0.65f
private const val LENS_DISPERSION = 0.12f
private const val MAX_CACHED_EFFECTS = 48

private const val APEX_LENS_SHADER = """
uniform shader content;
uniform float2 size;
uniform float radius;
uniform float edge;
uniform float strength;
uniform float dispersion;

half4 main(float2 p) {
    float2 c = size * 0.5;
    float2 rel = p - c;
    float2 q = abs(rel) - (c - float2(radius));
    float outside = length(max(q, float2(0.0)));
    float d = outside + min(max(q.x, q.y), 0.0) - radius;
    float inside = -d;
    float t = clamp(1.0 - inside / edge, 0.0, 1.0);

    float2 s = float2(rel.x >= 0.0 ? 1.0 : -1.0, rel.y >= 0.0 ? 1.0 : -1.0);
    float2 n;
    if (q.x > 0.0 && q.y > 0.0) {
        n = normalize(q) * s;
    } else if (q.x > q.y) {
        n = float2(s.x, 0.0);
    } else {
        n = float2(0.0, s.y);
    }

    float bend = 1.0 - sqrt(max(1.0 - t * t, 0.0));
    float2 off = -n * strength * bend;

    half4 g = content.eval(p + off);
    half4 r = content.eval(p + off * (1.0 + dispersion));
    half4 b = content.eval(p + off * (1.0 - dispersion));
    half4 col = half4(r.r, g.g, b.b, g.a);

    float rim = smoothstep(0.55, 1.0, t);
    float lit = clamp(dot(n, normalize(float2(-0.6, -1.0))), 0.0, 1.0);
    float back = clamp(dot(n, normalize(float2(0.6, 1.0))), 0.0, 1.0);
    half glow = half(rim * (lit * lit * 0.40 + back * back * 0.14));
    col.rgb = col.rgb + half3(glow) * col.a + half3(glow * 0.30);
    col.a = max(col.a, glow);
    return col;
}
"""
