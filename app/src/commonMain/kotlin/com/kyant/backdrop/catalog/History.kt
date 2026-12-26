package com.kyant.backdrop.catalog

import androidx.compose.animation.core.animate
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

// Muc: loai \t ten \t thoi gian \t kich thuoc \t may \t anh thu nho
class Entry(val raw: String) {
    private val p = raw.split("\t")
    private val old = p.size < 6
    val sent = if (old) raw.startsWith("Đã gửi") else p[0] == "S"
    val name = if (old) raw.substringAfter(": ") else p[1]
    val time = if (old) 0L else p[2].toLongOrNull() ?: 0L
    val size = if (old) 0L else p[3].toLongOrNull() ?: 0L
    val peer = if (old) "" else p[4]
    val thumb = if (old) "" else p[5]
}

fun isImage(name: String) = name.substringAfterLast('.').lowercase() in setOf("jpg", "jpeg", "png", "gif", "webp", "heic", "heif", "avif", "bmp", "dng", "raw")
fun isVideo(name: String) = name.substringAfterLast('.').lowercase() in setOf("mp4", "mov", "mkv", "webm", "3gp", "avi", "m4v")

// Cupertino Icons (MIT), Material Symbols (Apache 2.0)
private fun cupertino(d: String) = ImageVector.Builder("c", 24.dp, 24.dp, 24f, 24f)
    .addPath(PathParser().parsePathString(d).toNodes(), fill = SolidColor(Color.Black)).build()
private val archive = cupertino("M2.9 6.8Q1 6.8 1 4.9V3.8Q1 1.9 2.9 1.9H21.1Q23 1.9 23 3.8V4.9Q23 6.8 21.1 6.8ZM6 22.1Q2.6 22.1 2.6 18.8V8.3H21.4V18.8Q21.4 22.1 18.1 22.1ZM8.4 12.3H15.6Q16.4 12.3 16.4 11.5V11.1Q16.4 10.4 15.6 10.4H8.4Q7.6 10.4 7.6 11.1V11.5Q7.6 12.3 8.4 12.3Z")
private val photo = cupertino("M3.9 20.6Q1 20.6 1 17.7V6.3Q1 3.4 3.9 3.4H20Q23 3.4 23 6.3V17.7Q23 20.6 20 20.6ZM16.5 12 21.5 16.7V6.4Q21.5 4.9 20 4.9H4Q2.5 4.9 2.5 6.4V16.7L5.3 14.2Q5.9 13.7 6.5 13.7Q7.2 13.7 7.7 14.2L9.5 15.7L13.7 12Q14.3 11.4 15.1 11.4Q15.9 11.4 16.5 12ZM9.5 11.4Q8.9 12.1 8 12.1Q7 12.1 6.4 11.4Q5.7 10.8 5.7 9.9Q5.7 9 6.4 8.3Q7 7.7 8 7.7Q8.9 7.7 9.5 8.3Q10.1 9 10.1 9.9Q10.1 10.8 9.5 11.4Z")
private val video = cupertino("M5.5 18.5Q8.2 21.2 12 21.2Q15.8 21.2 18.5 18.5Q21.1 15.8 21.1 12Q21.1 8.2 18.5 5.5Q15.8 2.8 12 2.8Q8.2 2.8 5.5 5.5Q2.9 8.2 2.9 12Q2.9 15.8 5.5 18.5ZM19.8 19.8Q16.5 23 12 23Q7.4 23 4.2 19.8Q1 16.6 1 12Q1 7.4 4.2 4.2Q7.4 1 12 1Q16.5 1 19.8 4.2Q23 7.4 23 12Q23 16.6 19.8 19.8ZM6.9 8.1H13.2Q13.8 8.1 14.3 8.5Q14.7 9 14.7 9.6V14.8Q14.7 15.4 14.3 15.9Q13.8 16.3 13.2 16.3H6.9Q6.3 16.3 5.8 15.9Q5.3 15.4 5.3 14.8V9.6Q5.3 9 5.8 8.5Q6.3 8.1 6.9 8.1ZM17.7 9.2Q18.3 8.7 18.9 9.3Q19 9.4 19 9.8V14.2Q19 15 18.3 15Q17.9 15 17.7 14.8L15.8 13Q15.5 12.8 15.5 12.5V11.5Q15.5 11.2 15.8 11Z")
private val document = cupertino("M6.5 23Q3.4 23 3.4 19.8V4.3Q3.4 1 6.5 1H11.4Q13.1 1 14 2L19.7 7.7Q20.6 8.7 20.6 10.5V19.8Q20.6 23 17.5 23ZM6.6 21.3H17.4Q19 21.3 19 19.7V10.6H13.1Q11.2 10.6 11.2 8.6V2.7H6.6Q5 2.7 5 4.3V19.7Q5 21.3 6.6 21.3ZM13.3 9H18.6L12.8 3V8.4Q12.8 9 13.3 9Z")
private val textDocument = cupertino("M6.5 23Q3.4 23 3.4 19.8V4.3Q3.4 1 6.5 1H11.4Q13.1 1 14 2L19.7 7.7Q20.6 8.7 20.6 10.5V19.8Q20.6 23 17.5 23ZM6.6 21.3H17.4Q19 21.3 19 19.7V10.6H13.1Q11.2 10.6 11.2 8.6V2.7H6.6Q5 2.7 5 4.3V19.7Q5 21.3 6.6 21.3ZM13.3 9H18.6L12.8 3V8.4Q12.8 9 13.3 9ZM15.8 13.3Q16.4 13.3 16.4 14Q16.4 14.6 15.8 14.6H8Q7.4 14.6 7.4 14Q7.4 13.3 8 13.3ZM15.8 16.9Q16.4 16.9 16.4 17.6Q16.4 18.2 15.8 18.2H8Q7.4 18.2 7.4 17.6Q7.4 16.9 8 16.9Z")
private val android = ImageVector.Builder("a", 24.dp, 24.dp, 960f, 960f)
    .addGroup(translationY = 960f)
    .addPath(PathParser().parsePathString("M40-240q9-107 65.5-197T256-580l-74-128q-6-9-3-19t13-15q8-5 18-2t16 12l74 128q86-36 180-36t180 36l74-128q6-9 16-12t18 2q10 5 13 15t-3 19l-74 128q94 53 150.5 143T920-240H40Zm240-110q21 0 35.5-14.5T330-400q0-21-14.5-35.5T280-450q-21 0-35.5 14.5T230-400q0 21 14.5 35.5T280-350Zm400 0q21 0 35.5-14.5T730-400q0-21-14.5-35.5T680-450q-21 0-35.5 14.5T630-400q0 21 14.5 35.5T680-350Z").toNodes(), fill = SolidColor(Color.Black))
    .clearGroup().build()

private fun icon(name: String) = when (name.substringAfterLast('.').lowercase()) {
    "zip", "rar", "7z", "tar", "gz", "xz" -> archive
    "apk", "apks", "apkm", "xapk", "aab" -> android
    "txt", "xml", "json", "md", "csv", "log", "kt", "java", "py", "html", "yml" -> textDocument
    else -> if (isImage(name)) photo else if (isVideo(name)) video else document
}

private fun size(bytes: Long) = when {
    bytes <= 0 -> ""
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    else -> "${(bytes * 10 / (1024 * 1024)) / 10.0} MB"
}

@Composable
fun HistoryRow(e: Entry) {
    val reveal = with(LocalDensity.current) { 76.dp.toPx() }
    var offset by remember { mutableFloatStateOf(0f) }
    val dark = isSystemInDarkTheme()
    val image = remember(e.thumb) { if (e.thumb.isEmpty()) null else Share.thumb(e.thumb) }
    Box(Modifier.fillMaxWidth().height(76.dp)) {
        // Keo tu trai sang phai de lo nut xoa
        if (offset > 1f) Box(Modifier.align(Alignment.CenterStart).padding(start = 6.dp).size(60.dp)
            .clip(RoundedCornerShape(30.dp)).background(Color(0xFFFF3B30))
            .clickable { Share.history.remove(e.raw); if (e.thumb.isNotEmpty()) Share.forget(e.thumb) }, Alignment.Center) {
            BasicText("Xóa", style = style(2).copy(color = Color.White))
        }
        Row(Modifier.fillMaxSize().offset { IntOffset(offset.roundToInt(), 0) }
            .clip(RoundedCornerShape(22.dp)).background(if (dark) Color(0xFF2C2C2E) else Color.White)
            .draggable(rememberDraggableState { offset = (offset + it).coerceIn(0f, reveal) }, Orientation.Horizontal,
                onDragStopped = { animate(offset, if (offset > reveal / 2) reveal else 0f) { v, _ -> offset = v } })
            .padding(10.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            Box(Modifier.size(56.dp).clip(RoundedCornerShape(14.dp)).background(Color.Gray.copy(alpha = 0.15f)), Alignment.Center) {
                if (image != null) Image(image, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Image(icon(e.name), null, Modifier.size(30.dp), colorFilter = ColorFilter.tint(Color(com.kyant.backdrop.catalog.Share.accent)))
            }
            Column(Modifier.weight(1f), Arrangement.spacedBy(4.dp)) {
                BasicText(e.name, style = style(0, 16), maxLines = 1, overflow = TextOverflow.Ellipsis)
                val info = listOf(if (e.time > 0) Share.formatTime(e.time) else "", size(e.size)).filter { it.isNotEmpty() }.joinToString(" · ")
                BasicText(listOf(info, e.peer).filter { it.isNotEmpty() }.joinToString(" - "),
                    style = style(1, 13).copy(color = Color(0xFF8E8E93)), maxLines = 2)
            }
        }
    }
}

object SheetBar {
    var blur by mutableFloatStateOf(20f)
    var tint by mutableFloatStateOf(60f)
}
