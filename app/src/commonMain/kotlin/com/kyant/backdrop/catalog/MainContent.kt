package com.kyant.backdrop.catalog

import androidx.compose.foundation.Image
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.components.*
import kotlin.math.abs
import kotlin.math.roundToInt

import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.font.FontWeight
private fun icon(d: String) = ImageVector.Builder("i", 24.dp, 24.dp, 24f, 24f)
    .addPath(PathParser().parsePathString(d).toNodes(), fill = SolidColor(Color.Black)).build()

// Cupertino Icons (MIT)
private val icons = listOf(
    icon("M6.5 23Q3.4 23 3.4 19.8V4.3Q3.4 1 6.5 1H11.3V8.6Q11.3 10.5 13.2 10.5H20.6V19.8Q20.6 23 17.5 23ZM13.2 9.1Q12.7 9.1 12.7 8.5V1.1Q13.3 1.3 14 2L19.7 7.7Q20.5 8.6 20.5 9.1ZM12.6 20.1 15.4 17.5Q15.7 17.3 15.7 17Q15.7 16.3 15 16.3Q14.6 16.3 14.4 16.5L13.5 17.4L12.7 18.2L12.8 16.6V13.2Q12.8 12.9 12.6 12.6Q12.3 12.4 12 12.4Q11.2 12.4 11.2 13.2V16.6L11.3 18.2L10.5 17.4L9.6 16.5Q9.4 16.3 9.1 16.3Q8.4 16.3 8.4 17Q8.4 17.3 8.6 17.5L11.4 20.1Q11.7 20.4 12 20.4Q12.3 20.4 12.6 20.1Z"),
    icon("M6.5 23Q3.4 23 3.4 19.8V4.3Q3.4 1 6.5 1H11.3V8.6Q11.3 10.5 13.2 10.5H20.6V19.8Q20.6 23 17.5 23ZM13.2 9.1Q12.7 9.1 12.7 8.5V1.1Q13.3 1.3 14 2L19.7 7.7Q20.5 8.6 20.5 9.1ZM12 20.3Q12.3 20.3 12.6 20.1Q12.8 19.8 12.8 19.5V16.1L12.7 14.5L13.5 15.3L14.4 16.2Q14.6 16.4 15 16.4Q15.7 16.4 15.7 15.8Q15.7 15.4 15.4 15.2L12.6 12.6Q12.3 12.3 12 12.3Q11.7 12.3 11.4 12.6L8.6 15.2Q8.4 15.4 8.4 15.8Q8.4 16.4 9.1 16.4Q9.4 16.4 9.6 16.2L10.5 15.3L11.3 14.5L11.2 16.1V19.5Q11.2 20.3 12 20.3Z"),
    icon("M9.6 23Q7.7 22.6 6.3 21.8L6.4 20.6Q6.5 19.4 5.6 18.6Q4.8 17.8 3.7 17.9L2.4 18Q1.5 16.6 1.1 14.9L2.1 14Q3 13.3 3 12.1Q3 11 2.1 10.2L1 9.3Q1.4 7.6 2.2 6.3L3.7 6.4Q4.8 6.4 5.6 5.6Q6.5 4.9 6.4 3.7L6.3 2.2Q7.6 1.4 9.3 1L10.3 2Q11 2.9 12.2 2.9Q13.3 2.9 14 2L14.9 1.1Q16.6 1.5 18 2.4L18 3.7Q17.9 4.9 18.7 5.6Q19.4 6.4 20.6 6.4L21.8 6.3Q22.6 7.7 23 9.5L22.2 10.2Q21.4 11 21.4 12.1Q21.4 13.3 22.2 14L22.9 14.7Q22.5 16.5 21.6 18L20.6 17.9Q19.4 17.8 18.7 18.6Q17.9 19.4 18 20.6L18 21.6Q16.6 22.5 14.7 22.9L14 22.2Q13.3 21.4 12.2 21.4Q11 21.4 10.3 22.2ZM12 16.7Q13.9 16.7 15.3 15.3Q16.7 13.9 16.7 12Q16.7 10.1 15.3 8.7Q13.9 7.3 12 7.3Q10.1 7.3 8.7 8.7Q7.3 10 7.3 12Q7.3 13.9 8.7 15.3Q10.1 16.7 12 16.7Z"),
    icon("M1.5 20.8 10.3 12 1.5 3.2Q0.6 2.4 1.5 1.5Q2.3 0.5 3.2 1.5L12 10.3L20.8 1.5Q21.6 0.5 22.5 1.5Q23.5 2.3 22.5 3.2L13.7 12L22.5 20.8Q23.4 21.6 22.5 22.5Q21.6 23.5 20.8 22.5L12 13.7L3.2 22.5Q2.4 23.3 1.5 22.5Q0.5 21.7 1.5 20.8Z"),
)

private val titles = listOf("Nhận", "Gửi")

@Composable
fun style(kind: Int, size: Int = 15): TextStyle {
    val w = Share.weights[kind].toInt()
    return TextStyle(if (isSystemInDarkTheme()) Color.White else Color.Black, size.sp,
        fontWeight = FontWeight(w), fontFamily = Share.face(w))
}

@Composable
fun MainContent() {
    RimLight.isDark = isSystemInDarkTheme()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val background = rememberLayerBackdrop()
    val content = rememberLayerBackdrop()
    val dark = isSystemInDarkTheme()
    var settings by rememberSaveable { mutableStateOf(false) }
    val fg = if (dark) Color.White else Color.Black
    var back by remember { mutableFloatStateOf(0f) }
    PredictiveBack(settings, { back = it }) { settings = false }
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().layerBackdrop(background).background(if (dark) Color.Black else Color.White))
        Column(Modifier.fillMaxSize().layerBackdrop(content).statusBarsPadding().padding(horizontal = 20.dp)) {
            BasicText(titles[tab], Modifier.padding(vertical = 16.dp), style = style(0, 34))
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                @Composable fun button(label: String, onClick: () -> Unit) =
                    LiquidButton(onClick, background) { BasicText(label, style = style(2)) }
                when (tab) {
                    0 -> {
                        item { BasicText("Tên máy: ${Share.alias}\nGiữ app đang mở để nhận tệp.", style = style(1)) }
                        Share.ask?.let { q ->
                            item { BasicText(q, style = style(1)) }
                            item { button("Đồng ý") { Share.answer(true) } }
                            item { button("Từ chối") { Share.answer(false) } }
                        }
                    }
                    1 -> {
                        item { button("Chọn tệp (${Share.picked})") { Share.pick() } }
                        item { button("Tìm thiết bị") { Share.scan() } }
                        items(Share.peers.values.toList(), key = { it.fingerprint }) { p ->
                            button("Gửi đến ${p.alias} (${p.ip})") { Share.send(p) }
                        }
                    }
                }
                item { BasicText(Share.status, style = style(1)) }
            }
        }
        val logo = Share.logo
        if (tab == 0 && logo != null) {
            val spin = rememberInfiniteTransition(label = "logo")
            val angle = spin.animateFloat(0f, 360f,
                infiniteRepeatable(tween(8000, easing = LinearEasing)), label = "angle")
            Image(logo, "LocalSend", Modifier.align(Alignment.Center).size(180.dp)
                .graphicsLayer { rotationZ = angle.value })
        }
        LiquidBottomTabs(
            selectedTabIndex = { tab }, onTabSelected = { tab = it },
            backdrop = rememberCombinedBackdrop(background, content), tabsCount = titles.size,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 24.dp).width(Share.dockWidth.dp)
        ) {
            titles.forEachIndexed { i, title ->
                LiquidBottomTab({ tab = i }) {
                    Image(icons[i], title, Modifier.size(24.dp), colorFilter = ColorFilter.tint(if (dark) Color.White else Color.Black))
                    BasicText(title, style = style(3, 12))
                }
            }
        }
        LiquidButton({ back = 0f; settings = true }, background,
            Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(12.dp).size(48.dp), horizontalPadding = 0.dp) {
            Image(icons[2], "Cài đặt", Modifier.size(22.dp), colorFilter = ColorFilter.tint(fg))
        }
        AnimatedVisibility(settings, enter = fadeIn(), exit = fadeOut()) {
            Box(Modifier.fillMaxSize().graphicsLayer { alpha = 1f - back * 0.5f }
                .background(Color.Black.copy(alpha = 0.4f))
                .pointerInput(Unit) { detectTapGestures { settings = false } })
        }
        AnimatedVisibility(settings, Modifier.align(Alignment.BottomCenter).graphicsLayer {
            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)
            scaleX = 1f - back * 0.08f
            scaleY = scaleX
            translationY = back * 64.dp.toPx()
        },
            enter = slideInVertically { it }, exit = slideOutVertically { it }) {
            SettingsSheet { settings = false }
        }
    }
}

@Composable
private fun Card(title: String, content: @Composable ColumnScope.(com.kyant.backdrop.Backdrop) -> Unit) {
    val layer = rememberLayerBackdrop()
    val color = if (isSystemInDarkTheme()) Color(0xFF2C2C2E) else Color.White
    Column {
        BasicText(title, Modifier.padding(start = 20.dp, bottom = 8.dp), style = style(0, 14))
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))) {
            Box(Modifier.matchParentSize().layerBackdrop(layer).background(color))
            Column(Modifier.padding(20.dp, 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { content(layer) }
        }
    }
}

@Composable
private fun SliderRow(label: String, value: String, slider: @Composable () -> Unit) {
    Column(Modifier.padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
            BasicText(label, Modifier.weight(1f), style = style(1))
            BasicText(value, style = style(1).copy(color = Color(0xFF8E8E93)))
        }
        Box(Modifier.padding(horizontal = 6.dp)) { slider() }
    }
}

@Composable
private fun Sheet(title: String, onClose: (() -> Unit)?, modifier: Modifier, content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    val dark = isSystemInDarkTheme()
    val layer = rememberLayerBackdrop()
    Box(modifier.pointerInput(Unit) { detectTapGestures { } }) {
        Box(Modifier.matchParentSize().layerBackdrop(layer).background(if (dark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7)))
        LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 88.dp, bottom = 60.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp), content = content)
        BasicText(title, Modifier.align(Alignment.TopCenter).padding(top = 28.dp), style = style(0, 18))
        if (onClose != null) LiquidButton(onClose, layer,
            Modifier.align(Alignment.TopEnd).padding(16.dp).size(48.dp), horizontalPadding = 0.dp) {
            Image(icons[3], "Đóng", Modifier.size(16.dp), colorFilter = ColorFilter.tint(if (dark) Color.White else Color.Black))
        }
    }
}

@Composable
private fun SettingsSheet(onClose: () -> Unit) {
    Sheet("Cài đặt", onClose, Modifier.fillMaxWidth().fillMaxHeight(0.92f)
        .clip(RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp))) {
        item {
            Card("Thiết bị") { backdrop ->
                BasicTextField(Share.alias, { Share.alias = it }, Modifier.fillMaxWidth(), textStyle = style(1, 18), singleLine = true)
                LiquidButton({ Share.quickSave = !Share.quickSave }, backdrop) {
                    BasicText(if (Share.quickSave) "Lưu nhanh: Bật" else "Lưu nhanh: Tắt", style = style(2))
                }
            }
        }
        item {
            Card("Thanh dock") { backdrop ->
                SliderRow("Chiều rộng", "${Share.dockWidth.toInt()}") {
                    LiquidSlider({ Share.dockWidth }, { Share.dockWidth = it }, 140f..340f, 1f, backdrop)
                }
            }
        }
        item {
            Card("Độ dày chữ") { backdrop ->
                for (i in 0..3) SliderRow(Share.weightNames[i], "${Share.weights[i].toInt()}") {
                    LiquidSlider({ Share.weights[i] }, { Share.weights[i] = it }, 100f..900f, 1f, backdrop)
                }
            }
        }
    }
}

private fun group(name: String) = when {
    name.startsWith("thumb") || name.startsWith("chroma") -> "Viên kính nổi"
    name.contains("rim") || name.contains("Rim") || name.startsWith("button") || name.contains("Highlight") -> "Viền sáng và viền đen"
    else -> "Thanh dock"
}

@Composable
fun GlassSettings() {
    RimLight.isDark = isSystemInDarkTheme()
    
    Sheet("Liquid Glass", null, Modifier.fillMaxSize().statusBarsPadding()) {
        tunes.groupBy { group(it.name) }.forEach { (title, list) ->
            item(key = title) {
                Card(title) { backdrop ->
                    list.forEach { t ->
                        SliderRow(t.label, "${(t.get() * 100).roundToInt() / 100f}") {
                            LiquidSlider(t.get, t.set, t.min..t.max, 0.01f, backdrop)
                        }
                    }
                }
            }
        }
        item { Card("Khác") { b -> LiquidButton({ tunes.forEach { it.set(it.default) } }, b) { BasicText("Đặt lại tất cả", style = style(2)) } } }
    }
}
