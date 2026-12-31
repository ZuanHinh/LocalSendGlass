package com.kyant.backdrop.catalog

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.components.LiquidButton
import com.kyant.backdrop.catalog.utils.BackHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class Media(val uri: String, val video: Boolean)

object Gallery {
    var open by mutableStateOf(false)
    var items by mutableStateOf(listOf<Media>())
    var loading by mutableStateOf(false)
    var hasPhotos by mutableStateOf(false)
    val chosen = mutableStateListOf<String>()
    var thumb: (String) -> ImageBitmap? = { null }
    var done: (List<String>) -> Unit = {}
    var photos: () -> Unit = {}
}

@Composable
private fun Cell(m: Media) {
    val image by produceState<ImageBitmap?>(null, m.uri) { value = withContext(Dispatchers.Default) { Gallery.thumb(m.uri) } }
    val index = Gallery.chosen.indexOf(m.uri)
    Box(Modifier.aspectRatio(1f).clip(RoundedCornerShape(14.dp)).background(Color.Gray.copy(alpha = 0.2f))
        .clickable { if (index >= 0) Gallery.chosen.remove(m.uri) else Gallery.chosen.add(m.uri) }) {
        image?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
        if (m.video) BasicText("▶", Modifier.align(Alignment.BottomStart).padding(8.dp), style = style(1, 13).copy(color = Color.White))
        if (index >= 0) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)))
            Box(Modifier.align(Alignment.TopEnd).padding(6.dp).size(26.dp).clip(RoundedCornerShape(13.dp))
                .background(Color(Share.accent)), Alignment.Center) {
                BasicText("${index + 1}", style = style(2, 13).copy(color = Color.White))
            }
        }
    }
}

@Composable
fun GallerySheet() {
    BackHandler(Gallery.open) { Gallery.open = false }
    val dark = isSystemInDarkTheme()
    val color = if (dark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7)
    AnimatedVisibility(Gallery.open, enter = slideInVertically { it }, exit = slideOutVertically { it }) {
        val layer = rememberLayerBackdrop()
        Box(Modifier.fillMaxSize().statusBarsPadding().clip(RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp))
            .pointerInput(Unit) { detectTapGestures { } }) {
            Box(Modifier.fillMaxSize().layerBackdrop(layer).background(color)) {
                LazyVerticalGrid(GridCells.Adaptive(108.dp), Modifier.fillMaxSize().padding(horizontal = 6.dp),
                    contentPadding = PaddingValues(top = 80.dp, bottom = 110.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(Gallery.items, key = { it.uri }) { Cell(it) }
                }
            }
            if (Gallery.items.isEmpty()) BasicText(if (Gallery.loading) "Đang tải…" else "Chưa có ảnh hoặc chưa được cấp quyền",
                Modifier.align(Alignment.Center), style = style(1))
            LiquidButton({ Gallery.open = false }, layer, Modifier.align(Alignment.TopStart).padding(14.dp).size(48.dp),
                horizontalPadding = 0.dp) { BasicText("✕", style = style(2, 17)) }
            if (Gallery.hasPhotos) LiquidButton({ Gallery.open = false; Gallery.photos() }, layer,
                Modifier.align(Alignment.TopEnd).padding(14.dp)) { BasicText("Google Photos", style = style(2, 14)) }
            if (Gallery.chosen.isNotEmpty()) LiquidButton({ Gallery.done(Gallery.chosen.toList()); Gallery.open = false }, layer,
                Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 20.dp).width(220.dp),
                tint = Color(Share.accent)) {
                BasicText("Thêm ${Gallery.chosen.size} mục", style = style(2, 16).copy(color = Color.White))
            }
        }
    }
}
