package com.kyant.backdrop.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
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

class Tune(val name: String, val get: () -> Float, val set: (Float) -> Unit) {
    val default = get()
    val max = maxOf(abs(default) * 3f, 1f)
    val min = if (default < 0f) -max else 0f
}

val tunes = listOf(
    Tune("containerAlpha", { DockSettings.containerAlpha }, { DockSettings.containerAlpha = it }),
    Tune("thumbAlpha", { DockSettings.thumbAlpha }, { DockSettings.thumbAlpha = it }),
    Tune("thumbBlack", { DockSettings.thumbBlack }, { DockSettings.thumbBlack = it }),
    Tune("thumbBlackAlpha", { DockSettings.thumbBlackAlpha }, { DockSettings.thumbBlackAlpha = it }),
    Tune("thumbBlackDark", { DockSettings.thumbBlackDark }, { DockSettings.thumbBlackDark = it }),
    Tune("chromaStrength", { DockSettings.chromaStrength }, { DockSettings.chromaStrength = it }),
    Tune("chromaTop", { DockSettings.chromaTop }, { DockSettings.chromaTop = it }),
    Tune("darkRimWidth", { DockSettings.darkRimWidth }, { DockSettings.darkRimWidth = it }),
    Tune("darkRimWidthTop", { DockSettings.darkRimWidthTop }, { DockSettings.darkRimWidthTop = it }),
    Tune("darkRimTopPercent", { DockSettings.darkRimTopPercent }, { DockSettings.darkRimTopPercent = it }),
    Tune("lightRimScale", { DockSettings.lightRimScale }, { DockSettings.lightRimScale = it }),
    Tune("dockDarkRim", { DockSettings.dockDarkRim }, { DockSettings.dockDarkRim = it }),
    Tune("dockHighlightBrightness", { DockSettings.dockHighlightBrightness }, { DockSettings.dockHighlightBrightness = it }),
    Tune("dockRefractionPercent", { DockSettings.dockRefractionPercent }, { DockSettings.dockRefractionPercent = it }),
    Tune("buttonDarkRim", { DockSettings.buttonDarkRim }, { DockSettings.buttonDarkRim = it }),
    Tune("dockBlurDp", { DockSettings.dockBlurDp }, { DockSettings.dockBlurDp = it }),
    Tune("thumbBlurDp", { DockSettings.thumbBlurDp }, { DockSettings.thumbBlurDp = it }),
    Tune("dockLightLevel", { DockSettings.dockLightLevel }, { DockSettings.dockLightLevel = it }),
    Tune("dockDarkLevel", { DockSettings.dockDarkLevel }, { DockSettings.dockDarkLevel = it }),
    Tune("tabFadePercent", { DockSettings.tabFadePercent }, { DockSettings.tabFadePercent = it }),
    Tune("tabLiftPercent", { DockSettings.tabLiftPercent }, { DockSettings.tabLiftPercent = it })
)

private val titles = listOf("Nhận", "Gửi", "Cài đặt")

@Composable
fun MainContent() {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val background = rememberLayerBackdrop()
    val content = rememberLayerBackdrop()
    val white = TextStyle(Color.White, 15.sp)
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().layerBackdrop(background)
            .background(Brush.linearGradient(listOf(Color(0xFF1B2A6B), Color(0xFF7A3E9D), Color(0xFF0F7C8A)))))
        Column(Modifier.fillMaxSize().layerBackdrop(content).statusBarsPadding().padding(horizontal = 20.dp)) {
            BasicText(titles[tab], Modifier.padding(vertical = 16.dp), style = TextStyle(Color.White, 34.sp))
            when (tab) {
                0 -> BasicText("Chức năng nhận file chưa làm", style = white)
                1 -> LiquidButton({}, background) { BasicText("Chọn file (chưa hoạt động)", style = white) }
                else -> LazyColumn(contentPadding = PaddingValues(bottom = 140.dp)) {
                    item {
                        LiquidButton({ tunes.forEach { it.set(it.default) } }, background) {
                            BasicText("Đặt lại tất cả", style = white)
                        }
                    }
                    items(tunes, key = { it.name }) { t ->
                        fun nudge(d: Float) = t.set((t.get() + d * (t.max - t.min) / 200f).coerceIn(t.min, t.max))
                        Row(Modifier.fillMaxWidth().padding(top = 16.dp), Arrangement.SpaceBetween) {
                            LiquidButton({ nudge(-1f) }, background) { BasicText("−", style = white) }
                            BasicText("${t.name}\n${(t.get() * 100).roundToInt() / 100f}", style = white)
                            LiquidButton({ nudge(1f) }, background) { BasicText("+", style = white) }
                        }
                        LiquidSlider(t.get, t.set, t.min..t.max, 0.01f, background, Modifier.padding(vertical = 12.dp))
                    }
                }
            }
        }
        LiquidBottomTabs(
            selectedTabIndex = { tab },
            onTabSelected = { tab = it },
            backdrop = rememberCombinedBackdrop(background, content),
            tabsCount = titles.size,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(36.dp, 0.dp, 36.dp, 24.dp)
        ) {
            titles.forEachIndexed { i, title -> LiquidBottomTab({ tab = i }) { BasicText(title, style = white) } }
        }
    }
}
