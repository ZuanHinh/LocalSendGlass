package com.kyant.backdrop.catalog

import androidx.compose.foundation.Image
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
    icon("M12 14.6Q11.7 14.6 11.4 14.4L8.3 11.3Q8.1 11.1 8.1 10.8Q8.1 10.2 8.7 10.2Q9 10.2 9.3 10.4L10.7 11.9L11.3 12.6L11.3 11.2V2Q11.3 1.7 11.5 1.4Q11.7 1.2 12 1.2Q12.3 1.2 12.5 1.4Q12.7 1.7 12.7 2V11.2L12.7 12.6L13.3 11.9L14.7 10.4Q15 10.2 15.2 10.2Q15.9 10.2 15.9 10.8Q15.9 11.1 15.7 11.3L12.5 14.4Q12.3 14.6 12 14.6ZM3.9 22.8Q1 22.8 1 19.9V14.7Q1 13.7 1.5 13L4.7 9Q5.6 7.9 6.1 7.5Q6.7 7.2 7.9 7.2H9.5V8.5H7.8Q6.8 8.5 6.1 9.4L2.9 13.5Q2.4 14.2 3.2 14.2H8.9Q9.7 14.2 9.7 15Q9.7 15.9 10.3 16.7Q11 17.4 12 17.4Q13 17.4 13.7 16.7Q14.3 15.9 14.3 15Q14.3 14.2 15 14.2H20.8Q21.6 14.2 21.1 13.5L17.9 9.3Q17.3 8.5 16.2 8.5H14.4V7.2H16.1Q17.3 7.2 17.9 7.5Q18.4 7.9 19.3 9L22.4 13Q23 13.7 23 14.7V19.9Q23 22.8 20 22.8Z"),
    icon("M14.1 23Q13 23 12.5 21.2L10.8 15.6Q10.6 14.7 11.1 14.1L21.8 2.5Q22 2.3 21.8 2.2Q21.7 2 21.4 2.2L9.9 12.9Q9.4 13.5 8.4 13.2L2.8 11.5Q1 11 1 9.8Q1 8.8 2.6 8.2L20.6 1.3Q21.4 1 21.9 1Q23 1 23 2.1Q23 2.6 22.7 3.4L15.8 21.4Q15.2 23 14.1 23Z"),
    icon("M9.6 23Q7.7 22.6 6.3 21.8L6.4 20.6Q6.5 19.4 5.6 18.6Q4.8 17.8 3.7 17.9L2.4 18Q1.5 16.6 1.1 14.9L2.1 14Q3 13.3 3 12.1Q3 11 2.1 10.2L1 9.3Q1.4 7.6 2.2 6.3L3.7 6.4Q4.8 6.4 5.6 5.6Q6.5 4.9 6.4 3.7L6.3 2.2Q7.6 1.4 9.3 1L10.3 2Q11 2.9 12.2 2.9Q13.3 2.9 14 2L14.9 1.1Q16.6 1.5 18 2.4L18 3.7Q17.9 4.9 18.7 5.6Q19.4 6.4 20.6 6.4L21.8 6.3Q22.6 7.7 23 9.5L22.2 10.2Q21.4 11 21.4 12.1Q21.4 13.3 22.2 14L22.9 14.7Q22.5 16.5 21.6 18L20.6 17.9Q19.4 17.8 18.7 18.6Q17.9 19.4 18 20.6L18 21.6Q16.6 22.5 14.7 22.9L14 22.2Q13.3 21.4 12.2 21.4Q11 21.4 10.3 22.2ZM12 16.7Q13.9 16.7 15.3 15.3Q16.7 13.9 16.7 12Q16.7 10.1 15.3 8.7Q13.9 7.3 12 7.3Q10.1 7.3 8.7 8.7Q7.3 10 7.3 12Q7.3 13.9 8.7 15.3Q10.1 16.7 12 16.7Z")
)

private val titles = listOf("Nhận", "Gửi", "Cài đặt")

@Composable
fun style(kind: Int, size: Int = 15): TextStyle {
    val w = Share.weights[kind].toInt()
    return TextStyle(if (isSystemInDarkTheme()) Color.White else Color.Black, size.sp,
        fontWeight = FontWeight(w), fontFamily = Share.face(w))
}

@Composable
fun MainContent() {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val background = rememberLayerBackdrop()
    val content = rememberLayerBackdrop()
    val dark = isSystemInDarkTheme()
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
                    else -> {
                        item { BasicText("Tên thiết bị", style = style(1)) }
                        item { BasicTextField(Share.alias, { Share.alias = it }, Modifier.fillMaxWidth(), textStyle = style(1, 20), singleLine = true) }
                        item { button(if (Share.quickSave) "Lưu nhanh: Bật" else "Lưu nhanh: Tắt") { Share.quickSave = !Share.quickSave } }
                        items(4) { i ->
                            BasicText("Độ dày chữ – ${Share.weightNames[i]}: ${Share.weights[i].toInt()}", style = style(1))
                            LiquidSlider({ Share.weights[i] }, { Share.weights[i] = it }, 100f..900f, 1f, background, Modifier.padding(vertical = 12.dp))
                        }
                    }
                }
                item { BasicText(Share.status, style = style(1)) }
            }
        }
        LiquidBottomTabs(
            selectedTabIndex = { tab }, onTabSelected = { tab = it },
            backdrop = rememberCombinedBackdrop(background, content), tabsCount = titles.size,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(36.dp, 0.dp, 36.dp, 24.dp)
        ) {
            titles.forEachIndexed { i, title ->
                LiquidBottomTab({ tab = i }) {
                    Image(icons[i], title, Modifier.size(24.dp), colorFilter = ColorFilter.tint(if (dark) Color.White else Color.Black))
                    BasicText(title, style = style(3, 12))
                }
            }
        }
    }
}

@Composable
fun GlassSettings() {
    val background = rememberLayerBackdrop()
    val dark = isSystemInDarkTheme()
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().layerBackdrop(background).background(if (dark) Color.Black else Color.White))
        LazyColumn(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 20.dp)) {
            item { BasicText("Liquid Glass", Modifier.padding(vertical = 16.dp), style = style(0, 30)) }
            item { LiquidButton({ tunes.forEach { it.set(it.default) } }, background) { BasicText("Đặt lại tất cả", style = style(2)) } }
            items(tunes, key = { it.name }) { t ->
                BasicText("${t.label}: ${(t.get() * 100).roundToInt() / 100f}", Modifier.padding(top = 16.dp), style = style(1))
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    listOf("−" to -1f, "+" to 1f).forEach { (sign, d) ->
                        BasicText(sign, Modifier.clickable { t.set((t.get() + d * (t.max - t.min) / 200f).coerceIn(t.min, t.max)) }.padding(16.dp, 4.dp), style = style(2, 22))
                    }
                }
                LiquidSlider(t.get, t.set, t.min..t.max, 0.01f, background, Modifier.padding(vertical = 8.dp))
            }
        }
    }
}
