package com.kyant.backdrop.catalog

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.ui.Modifier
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
    if (Build.VERSION.SDK_INT < 33) return this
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
