package com.kyant.backdrop.catalog

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.components.LiquidButton
import com.kyant.backdrop.catalog.utils.InteractiveHighlight
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.sqrt
import kotlin.random.Random

object PopupGlass {
    var behind by mutableFloatStateOf(20f)
    var opacity by mutableFloatStateOf(80f)
    var blur by mutableFloatStateOf(8f)
    var lensHeight by mutableFloatStateOf(16f)
    var lensAmount by mutableFloatStateOf(32f)
    var corner by mutableFloatStateOf(40f)
    var preview by mutableFloatStateOf(35f)
    var delayMs by mutableFloatStateOf(900f)
}

// Hat li ti bay ngau nhien kieu spoiler
@Composable
fun Particles(modifier: Modifier) {
    val dots = remember { List(4000) { FloatArray(5) { Random.nextFloat() } } }
    var time by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { while (true) withFrameNanos { time = (it % 100_000_000_000L) / 1e9f } }
    Canvas(modifier) {
        val count = (size.width * size.height / (density * density * 14f)).toInt().coerceIn(120, dots.size)
        val groups = List(4) { ArrayList<Offset>() }
        for (i in 0 until count) {
            val d = dots[i]
            val x = (d[0] + time * (d[2] - 0.5f) * 0.14f).mod(1f)
            val y = (d[1] + time * (d[3] - 0.5f) * 0.14f).mod(1f)
            val life = (time * (0.5f + d[4]) + d[4] * 7f).mod(1f)
            val alpha = 1f - kotlin.math.abs(2f * life - 1f)
            groups[(alpha * 3.99f).toInt()].add(Offset(x * size.width, y * size.height))
        }
        groups.forEachIndexed { i, points ->
            drawPoints(points, androidx.compose.ui.graphics.PointMode.Points, Color.White.copy(alpha = 0.25f + i * 0.25f),
                1.1f * density, androidx.compose.ui.graphics.StrokeCap.Round)
        }
    }
}

@Composable
fun ReceiveCard(afterEffect: Boolean, onOpen: () -> Unit, onClose: () -> Unit) {
    val layer = rememberLayerBackdrop()
    val scope = rememberCoroutineScope()
    val slide = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        if (afterEffect) {
            kotlinx.coroutines.withTimeoutOrNull(3000L) { snapshotFlow { Share.tapId }.first { it > 0 } }
            kotlinx.coroutines.delay(PopupGlass.delayMs.toLong())
        } else Share.vibrate()
        slide.animateTo(0f, spring(0.85f, 320f))
    }
    fun close() {
        scope.launch {
            Share.dismissing()
            slide.animateTo(1f, tween(280, easing = FastOutLinearInEasing))
            onClose()
        }
    }
    // Chi anh sang chay theo tay, khung khong bi keo gian
    val light = remember(scope) { InteractiveHighlight(animationScope = scope) }
    val dark = isSystemInDarkTheme()
    val base = if (dark) Color(0xFF2C2C2E) else Color(0xFFF6F6F8)
    // Mau duoc ve hai lop (nen va kinh) nen chia do duc cho moi lop
    val half = 1f - sqrt(1f - (PopupGlass.opacity / 100f).coerceIn(0f, 1f))
    val corner = PopupGlass.corner.coerceIn(0f, 80f).dp
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = (1f - slide.value).coerceIn(0f, 1f) }
            .background(Color.Black.copy(alpha = 0.3f))
            .pointerInput(Unit) { detectTapGestures { if (slide.value < 0.5f) { if (Share.ask != null) Share.answer(false); close() } } })
        Box(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(10.dp).fillMaxWidth()
            .graphicsLayer { translationY = slide.value * (size.height + 80.dp.toPx()) }
            .clip(RoundedCornerShape(corner))
            .pointerInput(Unit) { detectTapGestures { } }) {
            Box(Modifier.matchParentSize().layerBackdrop(layer).background(base.copy(alpha = half))) {
                (Share.received ?: Share.preview)?.let {
                    Image(it, null, Modifier.fillMaxSize().blur(28.dp), contentScale = ContentScale.Crop,
                        alpha = (PopupGlass.preview / 100f).coerceIn(0f, 1f))
                }
            }
            Column(Modifier.fillMaxWidth()
                .drawBackdrop(backdrop = layer, shape = { RoundedCornerShape(corner) }, effects = {
                    vibrancy()
                    if (PopupGlass.blur > 0f) blur(PopupGlass.blur.dp.toPx())
                    lens(PopupGlass.lensHeight.dp.toPx(), PopupGlass.lensAmount.dp.toPx())
                }, onDrawSurface = { drawRect(base.copy(alpha = half)) })
                .then(light.modifier).then(light.gestureModifier)
                .padding(16.dp), Arrangement.spacedBy(14.dp), Alignment.CenterHorizontally) {
                val image = Share.received ?: Share.preview
                val accent = Color(Share.accent)
                val onAccent = if (Share.accent == 0xFFD1D1D6) Color.Black else Color.White
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    if (image != null) Box(Modifier.size(64.dp).clip(RoundedCornerShape(16.dp))) {
                        val sharp = Share.received != null
                        Image(image, "Xem trước", Modifier.fillMaxSize().blur(if (sharp) 0.dp else 6.dp),
                            contentScale = ContentScale.Crop)
                        if (!sharp) Particles(Modifier.fillMaxSize())
                        if (Share.isVideo) BasicText("▶", Modifier.align(Alignment.BottomStart).padding(6.dp),
                            style = style(1, 12).copy(color = Color.White))
                    }
                    BasicText(if (Share.message != null) "Từ ${Share.from}" else Share.ask ?: Share.status.ifEmpty { "Đang kết nối" },
                        Modifier.weight(1f), style = style(0, 16))
                }
                Share.message?.let { text ->
                    Box(Modifier.fillMaxWidth().heightIn(max = 140.dp).verticalScroll(rememberScrollState())) {
                        BasicText(text, style = style(1, 16))
                    }
                }
                if (Share.ask == null && Share.message == null)
                    Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color.Gray.copy(alpha = 0.3f))) {
                        Box(Modifier.fillMaxHeight().fillMaxWidth(Share.progress.coerceIn(0f, 1f)).background(accent))
                    }
                // Nut chinh to dac mau app, nut phu to nhat cung mau
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp)) {
                    val soft = accent.copy(alpha = 0.18f)
                    val wide = Modifier.weight(1f).height(50.dp)
                    val plain = style(2, 16).copy(color = if (dark) Color.White else Color.Black)
                    val strong = style(2, 16).copy(color = onAccent)
                    val message = Share.message
                    if (Share.ask != null) {
                        LiquidButton({ Share.answer(false); close() }, layer, wide, surfaceColor = soft) { BasicText("Hủy", style = plain) }
                        LiquidButton({ Share.answer(true) }, layer, wide, tint = accent) { BasicText("Nhận", style = strong) }
                    } else {
                        LiquidButton({ close() }, layer, wide, surfaceColor = soft) { BasicText("Đóng", style = plain) }
                        if (message != null) LiquidButton({ Share.copy(message) }, layer, wide, tint = accent) { BasicText("Sao chép", style = strong) }
                        else if (Share.done && Share.lastUri.isNotEmpty())
                            LiquidButton(onOpen, layer, wide, tint = accent) { BasicText("Mở", style = strong) }
                    }
                }
            }
        }
    }
}
