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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.roundToInt

object Notch {
    // Vi tri notch hoac lo camera (px); rong neu may khong khai bao
    var rect by mutableStateOf(Rect.Zero)
}

@Composable
fun IslandCard(afterEffect: Boolean, onOpen: () -> Unit, onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    val open = remember { Animatable(0f) }
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (afterEffect) {
            withTimeoutOrNull(3000L) { snapshotFlow { Share.tapId }.first { it > 0 } }
            delay(PopupGlass.delayMs.toLong())
        } else Share.vibrate()
        shown = true
        open.animateTo(1f, spring(0.72f, 280f))
    }
    fun close() {
        scope.launch {
            open.animateTo(0f, tween(280, easing = FastOutSlowInEasing))
            shown = false
            onClose()
        }
    }
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxSize().pointerInput(Unit) {
        detectTapGestures { if (open.value > 0.5f) { if (Share.ask != null) Share.answer(false); close() } }
    }) {
        if (!shown) return@BoxWithConstraints
        val screen = constraints.maxWidth.toFloat()
        val found = Notch.rect.takeIf { it.width > 0f } ?: with(density) {
            Rect(screen / 2 - 45.dp.toPx(), 8.dp.toPx(), screen / 2 + 45.dp.toPx(), 36.dp.toPx())
        }
        val notch = with(density) {
            val cx = found.center.x + (PopupGlass.islandX - 100f).dp.toPx()
            val y = found.top + (PopupGlass.islandY - 100f).dp.toPx()
            val w = found.width * PopupGlass.islandW.coerceAtLeast(20f) / 100f
            val h = found.height * PopupGlass.islandH.coerceAtLeast(20f) / 100f
            Rect(cx - w / 2, y, cx + w / 2, y + h)
        }
        val margin = with(density) { 8.dp.toPx() }
        fun mix(a: Float, b: Float) = a + (b - a) * open.value
        val width = mix(notch.width, screen - 2 * margin)
        val center = mix(notch.center.x, screen / 2)
        val top = mix(notch.top, if (found.top <= margin) 0f else margin).coerceAtLeast(0f)
        val corner = mix(notch.height / 2, with(density) { 44.dp.toPx() }).coerceAtLeast(0f)
        // Vien den tuyen: cao va rong dan tu lo camera
        Box(Modifier.layout { measurable, c ->
            val full = measurable.measure(c.copy(minWidth = (screen - 2 * margin).roundToInt(),
                maxWidth = (screen - 2 * margin).roundToInt(), minHeight = 0))
            val w = width.roundToInt().coerceAtLeast(1)
            val h = mix(notch.height, full.height.toFloat()).roundToInt().coerceAtLeast(1)
            layout(c.maxWidth, c.maxHeight) {
                val x = (center - w / 2f).roundToInt()
                full.placeWithLayer(x, top.roundToInt()) {
                    clip = true
                    shape = object : androidx.compose.ui.graphics.Shape {
                        override fun createOutline(size: androidx.compose.ui.geometry.Size,
                            layoutDirection: androidx.compose.ui.unit.LayoutDirection,
                            density: androidx.compose.ui.unit.Density) = androidx.compose.ui.graphics.Outline.Rounded(
                            androidx.compose.ui.geometry.RoundRect(0f, 0f, w.toFloat(), h.toFloat(),
                                androidx.compose.ui.geometry.CornerRadius(corner)))
                    }
                }
            }
        }) {
            Column(Modifier.fillMaxWidth().background(Color.Black)
                .pointerInput(Unit) { detectTapGestures { } }
                .graphicsLayer { alpha = ((open.value - 0.5f) * 2f).coerceIn(0f, 1f) }
                .padding(top = with(density) { notch.height.toDp() } + 16.dp, start = 22.dp, end = 22.dp, bottom = 22.dp),
                Arrangement.spacedBy(14.dp), Alignment.CenterHorizontally) {
                val white = style(1, 16).copy(color = Color.White)
                BasicText(Share.ask ?: Share.status.ifEmpty { "Đang kết nối" }, style = white)
                val image = Share.received ?: Share.preview
                if (image != null) Box(Modifier.size(180.dp, 210.dp).clip(RoundedCornerShape(26.dp))) {
                    val sharp = Share.received != null
                    Image(image, "Xem trước", Modifier.fillMaxSize().blur(if (sharp) 0.dp else 18.dp),
                        contentScale = ContentScale.Crop)
                    if (!sharp) Particles(Modifier.fillMaxSize())
                    if (Share.isVideo) BasicText("▶ Video", Modifier.align(Alignment.BottomStart).padding(12.dp), style = white)
                }
                if (Share.ask == null) Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFF2C2C2E))) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(Share.progress.coerceIn(0f, 1f)).background(Color(Share.accent)))
                }
                @Composable fun RowScope.button(label: String, main: Boolean, onClick: () -> Unit) =
                    Box(Modifier.weight(1f).height(50.dp).clip(RoundedCornerShape(25.dp))
                        .background(if (main) Color(Share.accent) else Color(0xFF2C2C2E)).clickable(onClick = onClick),
                        Alignment.Center) {
                        BasicText(label, style = white.copy(color = if (main && Share.accent == 0xFFD1D1D6) Color.Black else Color.White))
                    }
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp)) {
                    if (Share.ask != null) {
                        button("Từ chối", false) { Share.answer(false); close() }
                        button("Đồng ý", true) { Share.answer(true) }
                    } else {
                        button("Đóng", false) { close() }
                        if (Share.done && Share.lastUri.isNotEmpty()) button("Mở", true) { onOpen() }
                    }
                }
            }
        }
    }
}
