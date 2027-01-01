package com.kyant.backdrop.catalog

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

expect fun Modifier.tapRipple(progress: () -> Float): Modifier

@Composable
fun TapEffect(content: @Composable () -> Unit) {
    val wave = remember { Animatable(0f) }
    LaunchedEffect(Share.tapId) {
        if (Share.tapId == 0) return@LaunchedEffect
        wave.snapTo(0f)
        Share.vibrate()
        wave.animateTo(1f, tween(1200, easing = LinearOutSlowInEasing))
        wave.snapTo(0f)
        Share.tapId = 0
    }
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().tapRipple { wave.value }
            .blur((sin(wave.value * PI).toFloat() * 6f).coerceAtLeast(0f).dp)) { content() }
        Canvas(Modifier.fillMaxSize()) {
            val glow = sin(wave.value * PI).toFloat().coerceIn(0f, 1f)
            if (glow > 0.01f) drawRect(Brush.radialGradient(
                listOf(Color.White.copy(alpha = glow), Color(0xFFFFE9C4).copy(alpha = glow * 0.6f), Color.Transparent),
                center = Offset(size.width / 2, 0f), radius = size.width * (0.4f + wave.value)))
        }
    }
}
