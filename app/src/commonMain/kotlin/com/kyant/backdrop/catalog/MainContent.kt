package com.kyant.backdrop.catalog

import androidx.compose.foundation.Image
import androidx.compose.ui.layout.layout
import com.kyant.backdrop.catalog.utils.BackHandler
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import androidx.compose.ui.text.style.TextMotion
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.runtime.key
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
    icon("M5 10.3Q5.7 11 5.7 12Q5.7 13 5 13.7Q4.3 14.3 3.3 14.3Q2.4 14.3 1.7 13.7Q1 13 1 12Q1 11 1.7 10.3Q2.4 9.7 3.3 9.7Q4.3 9.7 5 10.3ZM13.7 10.3Q14.3 11 14.3 12Q14.3 13 13.7 13.7Q13 14.3 12 14.3Q11 14.3 10.3 13.7Q9.7 13 9.7 12Q9.7 11 10.3 10.3Q11 9.7 12 9.7Q13 9.7 13.7 10.3ZM22.3 10.3Q23 11 23 12Q23 13 22.3 13.7Q21.6 14.3 20.7 14.3Q19.7 14.3 19 13.7Q18.3 13 18.3 12Q18.3 11 19 10.3Q19.7 9.7 20.7 9.7Q21.6 9.7 22.3 10.3Z"),
    icon("M1.5 20.8 10.3 12 1.5 3.2Q0.6 2.4 1.5 1.5Q2.3 0.5 3.2 1.5L12 10.3L20.8 1.5Q21.6 0.5 22.5 1.5Q23.5 2.3 22.5 3.2L13.7 12L22.5 20.8Q23.4 21.6 22.5 22.5Q21.6 23.5 20.8 22.5L12 13.7L3.2 22.5Q2.4 23.3 1.5 22.5Q0.5 21.7 1.5 20.8Z"),
    icon("M12 23Q7.5 23 4.3 19.8Q1 16.5 1 12Q1 7.5 4.2 4.2Q7.5 1 12 1Q16.4 1 19.7 4.3Q23 7.5 23 12Q23 16.5 19.7 19.8Q16.5 23 12 23ZM5.5 18.5Q8.2 21.1 12 21.1Q15.8 21.1 18.5 18.5Q21.2 15.8 21.2 12Q21.2 8.2 18.5 5.5Q15.8 2.9 12 2.9Q8.2 2.9 5.5 5.5Q2.9 8.2 2.9 12Q2.9 15.8 5.5 18.5ZM6.3 13.2Q5.6 13.2 5.6 12.4Q5.6 12.1 5.8 11.9Q6 11.6 6.3 11.6H11.3V5.2Q11.3 4.4 12 4.4Q12.3 4.4 12.5 4.6Q12.7 4.9 12.7 5.2V12.4Q12.7 13.2 12 13.2Z"),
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
    val p by animateFloatAsState(if (tab == 1) 1f else 0f, tween(450, easing = FastOutSlowInEasing), label = "tab")
    val dark = isSystemInDarkTheme()
    var settings by rememberSaveable { mutableStateOf(false) }
    var history by rememberSaveable { mutableStateOf(false) }
    val fg = if (dark) Color.White else Color.Black
    var back by remember { mutableFloatStateOf(0f) }
    PredictiveBack(settings || history, { back = it }) { settings = false; history = false }
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().layerBackdrop(background).background(if (dark) Color.Black else Color(0xFFF8F8F8)))
        Column(Modifier.fillMaxSize().layerBackdrop(content).statusBarsPadding().padding(horizontal = 20.dp)) {
            val lift = Share.headerOffset + (Share.sendOffset - Share.headerOffset) * p
            val zoom = 1f + (Share.sendSize / Share.titleSize - 1f) * p
            val edge = kotlin.math.abs(2f * p - 1f)
            Box(Modifier.fillMaxWidth().height((96f + lift).dp)) {
                Box(Modifier.height(56.dp).graphicsLayer {
                    translationX = 60.dp.toPx() * p
                    translationY = (20f + lift - 10f * p).dp.toPx()
                }, Alignment.CenterStart) {
                    BasicText(if (p < 0.5f) "LocalSend" else titles[1],
                        Modifier.graphicsLayer {
                            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                            scaleX = zoom
                            scaleY = zoom
                            alpha = 0.15f + 0.85f * edge
                        }.blur((10f * (1f - edge)).coerceAtLeast(0f).dp, BlurredEdgeTreatment.Unbounded),
                        style = style(0, Share.titleSize.toInt()).copy(textMotion = TextMotion.Animated),
                        softWrap = false)
                }
                // Dong phu luon ton tai: mo, thu nho roi bien mat
                Box(Modifier.height(56.dp).graphicsLayer {
                    translationX = 60.dp.toPx() * p
                    translationY = (20f + lift + 16f * p).dp.toPx()
                }, Alignment.CenterStart) {
                    BasicText("Bằng tên ${Share.alias}",
                        Modifier.graphicsLayer {
                            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                            scaleX = 0.7f + 0.3f * p
                            scaleY = scaleX
                            alpha = p.coerceIn(0f, 1f)
                        }.blur((8f * (1f - p)).coerceAtLeast(0f).dp, BlurredEdgeTreatment.Unbounded),
                        style = style(1).copy(textMotion = TextMotion.Animated), softWrap = false)
                }
            }
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                @Composable fun button(label: String, onClick: () -> Unit) =
                    LiquidButton(onClick, background) { BasicText(label, style = style(2)) }
                when (tab) {
                    0 -> {
                    }
                    1 -> {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                listOf("File", "Media", "Dán", "Văn bản", "Thư mục", "Ứng dụng").chunked(3).forEachIndexed { r, row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        row.forEachIndexed { i, label ->
                                            LiquidButton({ Share.pickKind(r * 3 + i) }, background) { BasicText(label, style = style(2)) }
                                        }
                                    }
                                }
                                BasicText("Đã chọn: ${Share.picked} mục", style = style(1))
                                if (Share.picked > 0) LiquidButton({ Share.clear() }, background) { BasicText("Bỏ chọn", style = style(2)) }
                            }
                        }
                        item { button("Làm mới") { Share.scan() } }
                        item { NearbyDevices() }
                    }
                }
                item { BasicText(Share.status, style = style(1)) }
            }
        }
        val logo = Share.logo
        if (logo != null && !(tab == 0 && Share.ask != null)) key(Share.spinSeconds.toInt()) {
            val angle = rememberInfiniteTransition(label = "logo").animateFloat(0f, 360f,
                infiniteRepeatable(tween(Share.spinSeconds.toInt() * 1000, easing = LinearEasing)), label = "angle")
            val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val startX = (maxWidth - 180.dp) / 2
                val startY = maxHeight / 2 - 132.dp
                val endY = top + 24.dp + Share.sendOffset.dp
                Image(logo, "LocalSend", Modifier.graphicsLayer {
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0f)
                    translationX = (startX + (20.dp - startX) * p).toPx()
                    translationY = (startY + (endY - startY) * p).toPx()
                    scaleX = 1f - p * (1f - 48f / 180f)
                    scaleY = scaleX
                }.size(180.dp).graphicsLayer { rotationZ = angle.value },
                    colorFilter = ColorFilter.tint(Color(com.kyant.backdrop.catalog.Share.accent)))
                if (p < 0.99f) Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).graphicsLayer {
                    translationY = (startY + 192.dp).toPx() - p * (startY - endY).toPx()
                    alpha = (1f - p * 1.6f).coerceIn(0f, 1f)
                }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BasicText(Share.state, style = style(0, Share.statusSize.toInt()))
                    val tags = if (Share.tags.isEmpty()) "" else " (${Share.tags})"
                    BasicText("Dưới tên ${Share.alias}$tags", style = style(1))
                }
            }
        }
        InCard(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 100.dp))
        val landscape = androidx.compose.ui.platform.LocalWindowInfo.current.containerSize.let { it.width > it.height }
        LiquidBottomTabs(
            selectedTabIndex = { tab }, onTabSelected = { tab = it },
            backdrop = rememberCombinedBackdrop(background, content), tabsCount = titles.size,
            modifier = if (!landscape) Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 24.dp).width(Share.dockWidth.dp)
            else Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(end = 16.dp, bottom = 16.dp)
                .layout { measurable, c ->
                    // Xoay ca thanh 90 do va doi cho chieu rong, chieu cao
                    val bar = measurable.measure(c.copy(minWidth = 160.dp.roundToPx(), maxWidth = 160.dp.roundToPx(), minHeight = 0))
                    layout(bar.height, bar.width) {
                        bar.placeWithLayer((bar.height - bar.width) / 2, (bar.width - bar.height) / 2) { rotationZ = 90f; scaleX = 0.9f; scaleY = 0.9f }
                    }
                }
        ) {
            titles.forEachIndexed { i, title ->
                LiquidBottomTab({ tab = i }) {
                    Image(icons[i], title, Modifier.size(24.dp).graphicsLayer { rotationZ = if (landscape) -90f else 0f }, colorFilter = ColorFilter.tint(if (dark) Color.White else Color.Black))
                    if (!landscape) BasicText(title, style = style(3, 12))
                }
            }
        }
        // Mot vien kinh duy nhat, hai vung bam
        LiquidButton({}, background,
            Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(20.dp).height(48.dp),
            horizontalPadding = 4.dp) {
            Box(Modifier.size(40.dp).clickable(interactionSource = null, indication = null) { back = 0f; history = true }, Alignment.Center) {
                Image(icons[4], "Lịch sử", Modifier.size(22.dp), colorFilter = ColorFilter.tint(fg))
            }
            Box(Modifier.size(40.dp).clickable(interactionSource = null, indication = null) { back = 0f; settings = true }, Alignment.Center) {
                Image(icons[2], "Cài đặt", Modifier.size(22.dp), colorFilter = ColorFilter.tint(fg))
            }
        }
        AnimatedVisibility(settings || history, enter = fadeIn(), exit = fadeOut()) {
            Box(Modifier.fillMaxSize().graphicsLayer { alpha = 1f - back * 0.5f }
                .background(Color.Black.copy(alpha = 0.4f))
                .pointerInput(Unit) { detectTapGestures { settings = false; history = false } })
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
        AnimatedVisibility(history, Modifier.align(Alignment.BottomCenter).graphicsLayer {
            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)
            scaleX = 1f - back * 0.08f
            scaleY = scaleX
            translationY = back * 64.dp.toPx()
        },
            enter = slideInVertically { it }, exit = slideOutVertically { it }) {
            HistorySheet(tab == 1) { history = false }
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
private fun Sheet(title: String, onClose: (() -> Unit)?, modifier: Modifier, onBack: (() -> Unit)? = null, content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    val dark = isSystemInDarkTheme()
    val color = if (dark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7)
    val layer = rememberLayerBackdrop()
    val body = rememberLayerBackdrop()
    val list = androidx.compose.foundation.lazy.rememberLazyListState()
    // Khi noi dung truot len duoi thanh thi thanh chuyen thanh lop lam mo
    val under by androidx.compose.animation.core.animateFloatAsState(
        if (list.firstVisibleItemIndex > 0 || list.firstVisibleItemScrollOffset > 0) 1f else 0f, label = "bar")
    Box(modifier.pointerInput(Unit) { detectTapGestures { } }) {
        Box(Modifier.matchParentSize().layerBackdrop(layer).background(color))
        Box(Modifier.fillMaxSize().layerBackdrop(body).background(color)) {
            LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), state = list,
                contentPadding = PaddingValues(top = 100.dp, bottom = 60.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp), content = content)
        }
        Box(Modifier.fillMaxWidth().height(84.dp)
            .drawBackdrop(backdrop = body, shape = { androidx.compose.ui.graphics.RectangleShape },
                effects = { if (SheetBar.blur > 0f) blur(SheetBar.blur.dp.toPx()) }, highlight = null, shadow = null,
                onDrawSurface = { drawRect(color.copy(alpha = 1f - under * (1f - (SheetBar.tint / 100f).coerceIn(0f, 1f)))) })) {
            Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(1.dp).background(Color.Gray.copy(alpha = 0.4f)))
            BasicText(title, Modifier.align(Alignment.Center), style = style(0, 18))
            if (onBack != null) LiquidButton(onBack, layer,
                Modifier.align(Alignment.CenterStart).padding(start = 16.dp).size(48.dp), horizontalPadding = 0.dp) {
                BasicText("‹", style = style(1, 30))
            }
            if (onClose != null) LiquidButton(onClose, layer,
                Modifier.align(Alignment.CenterEnd).padding(end = 16.dp).size(48.dp), horizontalPadding = 0.dp) {
                Image(icons[3], "Đóng", Modifier.size(Share.closeSize.dp), colorFilter = ColorFilter.tint(if (dark) Color.White else Color.Black))
            }
        }
    }
}

@Composable
private fun SettingsSheet(onClose: () -> Unit) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    val titles = listOf("Cài đặt", "Màn hình chính", "Chữ và nút", "Rung và hiệu ứng", "Giấy phép mã nguồn mở")
    BackHandler(page != 0) { page = 0 }
    androidx.compose.runtime.key(page) {
        Sheet(titles[page], onClose, Modifier.fillMaxWidth().fillMaxHeight(0.92f)
            .clip(RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp)),
            onBack = if (page == 0) null else ({ page = 0 })) {
            when (page) {
                0 -> {
                    item {
                        Group("Đổi màu cần khởi động lại app.") { _ ->
                            Share.accents.chunked(5).forEach { row ->
                                Row(Modifier.fillMaxWidth().padding(20.dp, 10.dp), Arrangement.spacedBy(16.dp)) {
                                    row.forEach { (name, value) ->
                                        Box(Modifier.size(40.dp).clip(RoundedCornerShape(20.dp)).background(Color(value))
                                            .clickable(onClickLabel = name) { Share.pickAccent(value) }, Alignment.Center) {
                                            if (Share.accent == value) BasicText("✓", style = style(2, 18).copy(
                                                color = if (value == 0xFFD1D1D6) Color.Black else Color.White))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Group("Đổi tên để máy khác dễ nhận ra bạn.") { _ ->
                            BasicTextField(Share.alias, { Share.alias = it }, Modifier.fillMaxWidth().padding(20.dp, 18.dp),
                                textStyle = style(1, 17), singleLine = true)
                        }
                    }
                    item {
                        Group("Lưu nhanh nhận tệp ngay, không hỏi. Mã một lần chặn máy không chạm NFC lấy tệp.") { b ->
                            ToggleRow("Lưu nhanh", { Share.quickSave }, { Share.quickSave = it }, b)
                            Line()
                            ToggleRow("Mã một lần (NFC)", { Share.nfcCode }, { Share.nfcCode = it }, b)
                            Line()
                            ToggleRow("Nhận tệp dưới nền", { Share.bgReceive }, { Share.setBackground(it) }, b)
                        }
                    }
                    item {
                        Group(null) { _ ->
                            NavRow(titles[1]) { page = 1 }
                            Line()
                            NavRow(titles[2]) { page = 2 }
                            Line()
                            NavRow(titles[3]) { page = 3 }
                            Line()
                            NavRow(titles[4]) { page = 4 }
                        }
                    }
                }
                1 -> {
                    item {
                        Group("Tab Nhận") { b ->
                            Slide("Dịch tiêu đề xuống", Share.headerOffset, { Share.headerOffset }, { Share.headerOffset = it }, 0f..100f, b)
                            Slide("Cỡ chữ tiêu đề", Share.titleSize, { Share.titleSize }, { Share.titleSize = it }, 20f..48f, b)
                            Slide("Cỡ chữ trạng thái", Share.statusSize, { Share.statusSize }, { Share.statusSize = it }, 18f..48f, b)
                            Slide("Số giây mỗi vòng quay", Share.spinSeconds, { Share.spinSeconds }, { Share.spinSeconds = it }, 1f..30f, b)
                        }
                    }
                    item {
                        Group("Tab Gửi") { b ->
                            Slide("Dịch tiêu đề xuống", Share.sendOffset, { Share.sendOffset }, { Share.sendOffset = it }, 0f..100f, b)
                            Slide("Cỡ chữ tiêu đề", Share.sendSize, { Share.sendSize }, { Share.sendSize = it }, 20f..48f, b)
                        }
                    }
                }
                2 -> {
                    item {
                        Group("Độ dày chữ") { b ->
                            for (i in 0..3) Slide(Share.weightNames[i], Share.weights[i], { Share.weights[i] }, { Share.weights[i] = it }, 100f..900f, b)
                        }
                    }
                    item {
                        Group("Thanh dock và nút đóng") { b ->
                            Slide("Chiều rộng thanh dock", Share.dockWidth, { Share.dockWidth }, { Share.dockWidth = it }, 140f..340f, b)
                            Slide("Cỡ icon đóng", Share.closeSize, { Share.closeSize }, { Share.closeSize = it }, 10f..32f, b)
                        }
                    }
                }
                4 -> items(Share.notices.split("\n\n")) { BasicText(it, style = style(1, 13)) }
                else -> {
                    item {
                        Group(null) { b ->
                            ToggleRow("Rung khi chạm", { Share.vibOn }, { Share.vibOn = it }, b)
                            Line()
                            NavRow("Kiểu rung: ${Share.vibStyles[Share.vibStyle.toInt()]}") { Share.vibStyle = (Share.vibStyle + 1f) % 4f }
                            Line()
                            Slide("Độ mạnh", Share.vibStrength, { Share.vibStrength }, { Share.vibStrength = it }, 1f..255f, b)
                            Slide("Thời lượng (ms)", Share.vibLength, { Share.vibLength }, { Share.vibLength = it }, 200f..4000f, b)
                        }
                    }
                    item {
                        Group(null) { _ ->
                            NavRow("Thử rung") { Share.vibrate() }
                            Line()
                            NavRow("Xem hiệu ứng chạm") { Share.tap("Thiết bị mẫu") }
                            Line()
                            NavRow("Thử đảo Huawei") { Share.liveTest() }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Group(note: String?, content: @Composable ColumnScope.(com.kyant.backdrop.Backdrop) -> Unit) {
    val layer = rememberLayerBackdrop()
    val color = if (isSystemInDarkTheme()) Color(0xFF2C2C2E) else Color.White
    Column {
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))) {
            Box(Modifier.matchParentSize().layerBackdrop(layer).background(color))
            Column { content(layer) }
        }
        if (note != null) BasicText(note, Modifier.padding(20.dp, 10.dp), style = style(1, 13).copy(color = Color(0xFF8E8E93)))
    }
}

@Composable
private fun Line() = Box(Modifier.padding(horizontal = 20.dp).fillMaxWidth().height(1.dp).background(Color.Gray.copy(alpha = 0.3f)))

@Composable
private fun ToggleRow(label: String, value: () -> Boolean, set: (Boolean) -> Unit, backdrop: com.kyant.backdrop.Backdrop) {
    Row(Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
        BasicText(label, Modifier.weight(1f), style = style(1, 16))
        LiquidToggle(value, set, backdrop)
    }
}

@Composable
private fun NavRow(label: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(60.dp).clickable(interactionSource = null, indication = null, onClick = onClick)
        .padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
        BasicText(label, Modifier.weight(1f), style = style(1, 16))
        BasicText("›", style = style(1, 22).copy(color = Color(0xFF8E8E93)))
    }
}

@Composable
private fun Slide(label: String, shown: Float, get: () -> Float, set: (Float) -> Unit,
                  range: ClosedFloatingPointRange<Float>, backdrop: com.kyant.backdrop.Backdrop) {
    Box(Modifier.padding(20.dp, 10.dp)) {
        SliderRow(label, "${shown.toInt()}") { LiquidSlider(get, set, range, 1f, backdrop) }
    }
}

private fun group(name: String) = when {
    name.startsWith("sheet") -> "Thanh tiêu đề bảng"
    name.startsWith("popup") -> "Pop-up nhận tệp"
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
        item { Card("Xem thử") { b -> LiquidButton({ Share.demo() }, b) { BasicText("Mở pop-up mẫu", style = style(2)) } } }
        item { Card("Khác") { b -> LiquidButton({ tunes.forEach { it.set(it.default) } }, b) { BasicText("Đặt lại tất cả", style = style(2)) } } }
    }
}

@Composable
private fun HistorySheet(sent: Boolean, onClose: () -> Unit) {
    Sheet(if (sent) "Lịch sử gửi" else "Lịch sử nhận", onClose, Modifier.fillMaxWidth().fillMaxHeight(0.92f)
        .clip(RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp))) {
        val list = Share.history.map { Entry(it) }.filter { it.sent == sent }
        if (list.isEmpty()) item { BasicText("Chưa có tệp nào", style = style(1)) }
        items(list.size) { i -> androidx.compose.runtime.key(list[i].raw) { HistoryRow(list[i]) } }
    }
}

@Composable
private fun NearbyDevices() {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(36.dp))
        .background(if (isSystemInDarkTheme()) Color(0xFF1C1C1E) else Color.White)
        .padding(24.dp).heightIn(min = 320.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        BasicText("Thiết bị lân cận", style = style(1, 18))
        Share.peers.values.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                row.forEach { p ->
                    Column(Modifier.width(80.dp).clickable(interactionSource = null, indication = null) { Share.send(p) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(56.dp).clip(RoundedCornerShape(28.dp)).background(Color(com.kyant.backdrop.catalog.Share.accent)))
                        BasicText(p.alias, style = style(1).copy(color = Color(0xFF808080)), maxLines = 1)
                    }
                }
            }
        }
    }
}
