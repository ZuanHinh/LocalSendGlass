package com.kyant.backdrop.catalog

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer

private const val RIPPLE = """
uniform shader content;
uniform float2 size;
uniform float t;
half4 main(float2 p) {
    float2 o = float2(size.x * 0.5, 0.0);
    float d = distance(p, o);
    float x = (d - t * size.y * 1.3) / (size.x * 0.22);
    float w = exp(-x * x) * (1.0 - t);
    float2 dir = (p - o) / max(d, 1.0);
    float2 q = p - dir * w * size.x * 0.12;
    float2 ca = dir * w * size.x * 0.06;
    half4 c = content.eval(q);
    c.r = content.eval(q - ca).r;
    c.b = content.eval(q + ca).b;
    c.rgb += w * 0.3;
    return c;
}
"""

// Gon song khuc xa can Android 13; may cu hon chi co vet sang
actual fun Modifier.tapRipple(progress: () -> Float): Modifier {
    if (Build.VERSION.SDK_INT < 29) return this
    if (Build.VERSION.SDK_INT < 33) return splitRipple(progress)
    val shader = RuntimeShader(RIPPLE)
    return graphicsLayer {
        val t = progress()
        renderEffect = if (t > 0f && t < 1f) {
            shader.setFloatUniform("size", size.width, size.height)
            shader.setFloatUniform("t", t)
            RenderEffect.createRuntimeShaderEffect(shader, "content").asComposeRenderEffect()
        } else null
    }
}

// Android 10-12: tach ba kenh mau trong dai song
private fun only(r: Float, g: Float, b: Float) = ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(
    r, 0f, 0f, 0f, 0f,  0f, g, 0f, 0f, 0f,  0f, 0f, b, 0f, 0f,  0f, 0f, 0f, 1f, 0f)))

private fun Modifier.splitRipple(progress: () -> Float): Modifier = composed {
    val red = rememberGraphicsLayer()
    val green = rememberGraphicsLayer()
    val blue = rememberGraphicsLayer()
    drawWithContent {
        drawContent()
        val t = progress()
        if (t <= 0f || t >= 1f) return@drawWithContent
        val center = Offset(size.width / 2, 0f)
        val radius = t * size.height * 1.3f
        val band = size.width * 0.22f
        val ring = Path().apply {
            fillType = PathFillType.EvenOdd
            addOval(Rect(center, radius + band))
            addOval(Rect(center, (radius - band).coerceAtLeast(0f)))
        }
        val power = 1f - t
        val channels = listOf(Triple(red, only(1f, 0f, 0f), 0.09f),
            Triple(green, only(0f, 1f, 0f), 0.05f), Triple(blue, only(0f, 0f, 1f), 0.01f))
        clipPath(ring) {
            drawRect(Color.Black)
            channels.forEach { (layer, filter, shift) ->
                layer.record { this@drawWithContent.drawContent() }
                layer.colorFilter = filter
                layer.blendMode = BlendMode.Plus
                scale(1f + shift * power, center) { drawLayer(layer) }
            }
        }
    }
}
