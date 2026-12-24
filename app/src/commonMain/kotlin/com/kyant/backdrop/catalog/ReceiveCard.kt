package com.kyant.backdrop.catalog

import androidx.compose.foundation.*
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.components.LiquidButton
import kotlin.random.Random

// Hat li ti bay ngau nhien kieu spoiler
@Composable
private fun Particles(modifier: Modifier) {
    val dots = remember { List(450) { FloatArray(5) { Random.nextFloat() } } }
    var time by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { while (true) withFrameNanos { time = (it % 100_000_000_000L) / 1e9f } }
    Canvas(modifier) {
        dots.forEach { d ->
            val x = (d[0] + time * (d[2] - 0.5f) * 0.12f).mod(1f)
            val y = (d[1] + time * (d[3] - 0.5f) * 0.12f).mod(1f)
            val life = (time * (0.4f + d[4]) + d[4] * 7f).mod(1f)
            drawCircle(Color.White.copy(alpha = 1f - kotlin.math.abs(2f * life - 1f)),
                (0.6f + d[4]) * density, Offset(x * size.width, y * size.height))
        }
    }
}

@Composable
fun ReceiveCard(onOpen: () -> Unit, onClose: () -> Unit) {
    val layer = rememberLayerBackdrop()
    val color = if (isSystemInDarkTheme()) Color(0xF22C2C2E) else Color(0xF2F6F6F8)
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f))) {
        Box(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(10.dp).fillMaxWidth()
            .clip(RoundedCornerShape(40.dp))) {
            Box(Modifier.matchParentSize().layerBackdrop(layer).background(color))
            Column(Modifier.fillMaxWidth().padding(22.dp), Arrangement.spacedBy(14.dp), Alignment.CenterHorizontally) {
                BasicText(Share.ask ?: Share.status.ifEmpty { "Đang kết nối" }, style = style(1, 17))
                val image = Share.received ?: Share.preview
                if (image != null) Box(Modifier.size(220.dp, 260.dp).clip(RoundedCornerShape(24.dp))) {
                    val sharp = Share.received != null
                    Image(image, "Xem trước", Modifier.fillMaxSize().blur(if (sharp) 0.dp else 18.dp),
                        contentScale = ContentScale.Crop)
                    if (!sharp) Particles(Modifier.fillMaxSize())
                    if (Share.isVideo) BasicText("▶ Video", Modifier.align(Alignment.BottomStart).padding(10.dp)
                        .clip(RoundedCornerShape(12.dp)).background(Color.Black.copy(alpha = 0.55f)).padding(10.dp, 4.dp),
                        style = style(1, 13).copy(color = Color.White))
                }
                Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color.Gray.copy(alpha = 0.3f))) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(Share.progress.coerceIn(0f, 1f)).background(Color(0xFF0088FF)))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (Share.ask != null) {
                        LiquidButton({ Share.answer(false); onClose() }, layer) { BasicText("Từ chối", style = style(2)) }
                        LiquidButton({ Share.answer(true) }, layer) { BasicText("Đồng ý", style = style(2)) }
                    } else {
                        LiquidButton(onClose, layer) { BasicText("Đóng", style = style(2)) }
                        if (Share.done && Share.lastUri.isNotEmpty())
                            LiquidButton(onOpen, layer) { BasicText("Mở", style = style(2)) }
                    }
                }
            }
        }
    }
}
