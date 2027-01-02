package com.kyant.backdrop.catalog

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.components.LiquidButton
import kotlin.math.PI
import kotlin.math.sin

// Thanh song: phan da nhan luon song, phan con lai la duong thang mo
@Composable
private fun Wave(progress: Float) {
    val phase by rememberInfiniteTransition(label = "wave").animateFloat(0f, (2 * PI).toFloat(),
        infiniteRepeatable(tween(1000, easing = LinearEasing)), label = "phase")
    val accent = Color(Share.accent)
    Canvas(Modifier.fillMaxWidth().height(14.dp)) {
        val mid = size.height / 2
        val end = size.width * progress.coerceIn(0f, 1f)
        val width = 4.dp.toPx()
        drawLine(Color.Gray.copy(alpha = 0.3f), androidx.compose.ui.geometry.Offset(end, mid),
            androidx.compose.ui.geometry.Offset(size.width, mid), width, StrokeCap.Round)
        if (end > 0f) {
            val path = Path()
            var x = 0f
            while (x <= end) {
                val y = mid + sin(x / 24.dp.toPx() * 2 * PI.toFloat() - phase) * 3.dp.toPx()
                if (x == 0f) path.moveTo(x, y) else path.lineTo(x, y)
                x += 3f
            }
            drawPath(path, accent, style = Stroke(width, cap = StrokeCap.Round))
        }
    }
}

// The nhan tep gon, nam ngay tren thanh dock
@Composable
fun InCard(modifier: Modifier) {
    val visible = Share.ask != null || Share.message != null || Share.cardOpen
    AnimatedVisibility(visible, modifier, enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut()) {
        val layer = rememberLayerBackdrop()
        val dark = androidx.compose.foundation.isSystemInDarkTheme()
        val fg = if (dark) Color.White else Color.Black
        val white = style(1, 14)
        val gray = white.copy(color = if (dark) Color(0xFFAEAEB2) else Color(0xFF6C6C70))
        val onAccent = if (Share.accent == 0xFFD1D1D6) Color.Black else Color.White
        fun close() {
            if (Share.ask != null) Share.answer(false)
            Share.message = null
            Share.cardOpen = false
        }
        Box(Modifier.fillMaxWidth().shadow(18.dp, RoundedCornerShape(28.dp))
            .border(2.dp, Color(Share.accent), RoundedCornerShape(28.dp)).clip(RoundedCornerShape(28.dp))) {
            Box(Modifier.matchParentSize().layerBackdrop(layer)
                .background(if (dark) Color(0xFF2C2C2E) else Color.White))
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val text = Share.message
                if (text != null) {
                    BasicText("Từ ${Share.from} · Văn bản", style = gray)
                    Box(Modifier.heightIn(max = 130.dp).verticalScroll(rememberScrollState())) {
                        SelectionContainer { BasicText(text, style = style(1, 16).copy(color = fg)) }
                    }
                } else Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)).background(Color.Gray.copy(alpha = 0.15f)),
                        Alignment.Center) {
                        val media = isImage(Share.fileLabel) || isVideo(Share.fileLabel)
                        val image = Share.received ?: Share.preview
                        if (image != null) {
                            val sharp = Share.received != null
                            Image(image, null, Modifier.fillMaxSize().blur(if (sharp) 0.dp else 10.dp), contentScale = ContentScale.Crop)
                            if (!sharp) Particles(Modifier.fillMaxSize())
                        } else {
                            Image(fileIcon(Share.fileLabel), null, Modifier.size(32.dp), colorFilter = ColorFilter.tint(Color(Share.accent)))
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        BasicText(if (Share.fileCount > 1) "${Share.fileCount} tệp" else Share.fileLabel,
                            style = style(0, 16).copy(color = fg), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        val size = if (Share.fileSize < 1048576) "${Share.fileSize / 1024} KB"
                            else "${(Share.fileSize * 10 / 1048576) / 10.0} MB"
                        BasicText("Từ ${Share.from} · $size", style = gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        BasicText(if (Share.ask != null) "Muốn gửi cho bạn" else if (Share.done) "Đã nhận" else "Đang nhận", style = gray)
                    }
                }
                if (text == null && Share.ask == null) Wave(Share.progress)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LiquidButton({ close() }, layer, Modifier.weight(1f), surfaceColor = if (dark) Color(0xFF48484A) else Color(0xFFE5E5EA), ownSurface = true) {
                        BasicText(if (Share.ask != null) "Từ chối" else "Đóng", style = style(2).copy(color = fg))
                    }
                    if (Share.ask != null) LiquidButton({ Share.cardOpen = true; Share.answer(true) }, layer, Modifier.weight(1f), tint = Color(Share.accent), ownSurface = true) {
                        BasicText("Đồng ý", style = style(2).copy(color = onAccent))
                    } else if (text != null) {
                        LiquidButton({ Share.copy(text) }, layer, Modifier.weight(1f), tint = Color(Share.accent), ownSurface = true) { BasicText("Sao chép", style = style(2).copy(color = onAccent)) }
                        if (text.startsWith("http")) LiquidButton({ Share.openLink(text) }, layer, Modifier.weight(1f), tint = Color(Share.accent), ownSurface = true) {
                            BasicText("Mở", style = style(2).copy(color = onAccent))
                        }
                    } else if (Share.done && Share.lastUri.isNotEmpty()) LiquidButton({ Share.openLink(Share.lastUri) }, layer, Modifier.weight(1f), tint = Color(Share.accent), ownSurface = true) {
                        BasicText("Mở", style = style(2).copy(color = onAccent))
                    }
                }
            }
        }
    }
}
