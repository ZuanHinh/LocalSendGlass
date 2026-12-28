package com.kyant.backdrop

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.internal.ShapeProvider

/*
 * The thin dark contour of the iOS 27 glass: a half-point hairline just outside the shape,
 * strongest on the left and right and faint at the top and bottom.
 *
 * The width, strength and left/right falloff follow the stroke of Glasmio
 * (https://github.com/NEORUAA/Glasmio, Apache License 2.0, Copyright 2026 NEORUAA).
 * The drawing here is different: no shader, so it also works below Android 13.
 */
object GlassRim {
    var enabled by mutableStateOf(true)
    /** 1 = as measured: 30% black at the left and right. */
    var strength by mutableFloatStateOf(1f)
    var widthDp by mutableFloatStateOf(0.5f)
    /** How much of the side strength stays at the top and bottom, 0..1. */
    var topShare by mutableFloatStateOf(0.3f)
}

internal class GlassRimElement(
    private val shapeProvider: ShapeProvider,
    private val rimAlpha: (() -> Float)?
) : ModifierNodeElement<GlassRimNode>() {
    override fun create() = GlassRimNode(shapeProvider, rimAlpha)
    override fun update(node: GlassRimNode) {
        node.shapeProvider = shapeProvider
        node.rimAlpha = rimAlpha
        node.invalidateDraw()
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "glassRim"
    }

    override fun equals(other: Any?) = other is GlassRimElement && other.shapeProvider === shapeProvider &&
        other.rimAlpha === rimAlpha
    override fun hashCode() = 31 * shapeProvider.hashCode() + (rimAlpha?.hashCode() ?: 0)
}

internal class GlassRimNode(
    var shapeProvider: ShapeProvider,
    var rimAlpha: (() -> Float)?
) : Modifier.Node(), DrawModifierNode {
    private val path = Path()

    override fun ContentDrawScope.draw() {
        drawContent()
        val alpha = (0.3f * GlassRim.strength * (rimAlpha?.invoke() ?: 1f)).coerceIn(0f, 1f)
        val w = GlassRim.widthDp.dp.toPx()
        if (alpha <= 0f || w <= 0f) return
        path.reset()
        path.addOutline(shapeProvider.shape.createOutline(size, layoutDirection, this))
        // Only outside the glass. The shape moved a little to each side leaves a sliver whose
        // width follows how much the edge faces left or right, whatever the shape is
        clipPath(path, ClipOp.Difference) {
            val side = Color.Black.copy(alpha = alpha)
            translate(left = -w) { drawPath(path, side) }
            translate(left = w) { drawPath(path, side) }
            if (GlassRim.topShare > 0f) {
                drawPath(path, Color.Black.copy(alpha = (alpha * GlassRim.topShare).coerceIn(0f, 1f)), style = Stroke(w * 2f))
            }
        }
    }
}
