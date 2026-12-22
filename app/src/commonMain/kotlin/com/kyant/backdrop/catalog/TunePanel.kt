package com.kyant.backdrop.catalog

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.catalog.components.LiquidSlider
import kotlin.math.roundToInt

private class Item(val name: String, val max: Float, val step: Float, val get: () -> Float, val set: (Float) -> Unit)

private val items = listOf(
    Item("Độ mờ", 32f, 0.5f, { DockSettings.blur }, { DockSettings.blur = it }),
    Item("Cao khúc xạ", 32f, 1f, { DockSettings.lensHeight }, { DockSettings.lensHeight = it }),
    Item("Mạnh khúc xạ", 64f, 1f, { DockSettings.lensAmount }, { DockSettings.lensAmount = it }),
    Item("Độ đục thanh", 1f, 0.01f, { DockSettings.containerAlpha }, { DockSettings.containerAlpha = it }),
    Item("Độ đục ô chọn", 1f, 0.01f, { DockSettings.thumbAlpha }, { DockSettings.thumbAlpha = it }),
    Item("Cao khúc xạ ô chọn", 28f, 1f, { DockSettings.thumbLensHeight }, { DockSettings.thumbLensHeight = it }),
    Item("Mạnh khúc xạ ô chọn", 48f, 1f, { DockSettings.thumbLensAmount }, { DockSettings.thumbLensAmount = it })
)

@Composable
fun TunePanel(backdrop: Backdrop, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    val text = TextStyle(Color.White, 14.sp)
    Column(
        modifier.padding(16.dp).clip(RoundedCornerShape(20.dp))
            .background(Color.Black.copy(alpha = 0.6f)).padding(16.dp)
    ) {
        BasicText(if (open) "Đóng" else "Chỉnh", Modifier.clickable { open = !open }, style = text)
        if (open) Column(Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState())) {
            items.forEach { item ->
                fun nudge(d: Float) = item.set((item.get() + d).coerceIn(0f, item.max))
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), Arrangement.SpaceBetween) {
                    BasicText("−", Modifier.clickable { nudge(-item.step) }.padding(horizontal = 12.dp), style = text)
                    BasicText("${item.name}: ${(item.get() * 100).roundToInt() / 100f}", style = text)
                    BasicText("+", Modifier.clickable { nudge(item.step) }.padding(horizontal = 12.dp), style = text)
                }
                LiquidSlider(item.get, item.set, 0f..item.max, 0.01f, backdrop)
            }
        }
    }
}
