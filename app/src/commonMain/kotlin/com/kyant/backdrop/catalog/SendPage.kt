package com.kyant.backdrop.catalog

import androidx.compose.foundation.*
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.catalog.components.LiquidButton

private fun cupertino(d: String) = ImageVector.Builder("s", 24.dp, 24.dp, 24f, 24f)
    .addPath(PathParser().parsePathString(d).toNodes(), fill = SolidColor(Color.Black)).build()

private val kinds = listOf("Tệp" to cupertino("M6.5 23Q3.4 23 3.4 19.8V4.3Q3.4 1 6.5 1H11.3V8.6Q11.3 10.5 13.2 10.5H20.6V19.8Q20.6 23 17.5 23ZM13.2 9.1Q12.7 9.1 12.7 8.5V1.1Q13.3 1.3 14 2L19.7 7.7Q20.5 8.6 20.5 9.1Z"), "Ảnh, video" to cupertino("M3.9 20.6Q1 20.6 1 17.7V6.3Q1 3.4 3.9 3.4H20Q23 3.4 23 6.3V17.7Q23 20.6 20 20.6ZM6.4 11.5Q7 12.2 8 12.2Q9 12.2 9.6 11.5Q10.3 10.9 10.3 9.9Q10.3 9 9.6 8.3Q9 7.6 8 7.6Q7 7.6 6.4 8.3Q5.7 9 5.7 9.9Q5.7 10.9 6.4 11.5ZM4 19.1H20Q21.5 19.1 21.5 17.7V16.2L17.2 12.2Q16.6 11.7 15.7 11.7Q14.9 11.7 14.2 12.2L9.7 16.2L8 14.6Q7.4 14 6.7 14Q6 14 5.3 14.6L2.5 17V17.6Q2.5 19.1 4 19.1Z"),
    "Dán" to cupertino("M17.9 18.7V13.5Q17.9 11.7 16.5 10.4L11.6 5.5Q10.3 4.1 8.5 4.1H7.3V3.7Q7.3 1 10 1H18.4Q21 1 21 3.7V16Q21 18.7 18.4 18.7ZM12.1 4.1H16.3Q16.9 4.1 16.9 3.5V3.4Q16.9 2.8 16.3 2.8H12.1Q11.5 2.8 11.5 3.4V3.5Q11.5 4.1 12.1 4.1ZM5.6 23Q3 23 3 20.3V8Q3 5.3 5.6 5.3H8.8V11.7Q8.8 13.3 10.4 13.3H16.7V20.3Q16.7 23 14 23ZM10.4 12.1Q10 12.1 10 11.7V5.8Q10.4 5.9 11 6.5L15.5 11.1Q16.1 11.7 16.2 12.1Z"), "Văn bản" to cupertino("M6.9 22.3Q6 22.3 6 21.3V18.4H5.6Q3.3 18.4 2.2 17.2Q1 16.1 1 13.9V6.2Q1 4 2.2 2.8Q3.3 1.7 5.6 1.7H18.4Q20.7 1.7 21.8 2.8Q23 4 23 6.2V13.9Q23 16.1 21.8 17.2Q20.7 18.4 18.4 18.4H11.7L8.1 21.7Q7.4 22.3 6.9 22.3ZM6.4 7.2H17.6Q18.2 7.2 18.2 6.6Q18.2 6.4 18.1 6.2Q17.9 5.9 17.6 5.9H6.4Q5.8 5.9 5.8 6.6Q5.8 7.2 6.4 7.2ZM6.4 10.8H17.6Q18.2 10.8 18.2 10.2Q18.2 9.9 18.1 9.7Q17.9 9.5 17.6 9.5H6.4Q5.8 9.5 5.8 10.2Q5.8 10.8 6.4 10.8ZM6.4 14.4H13.7Q14.3 14.4 14.3 13.8Q14.3 13.5 14.1 13.3Q13.9 13.1 13.7 13.1H6.4Q5.8 13.1 5.8 13.8Q5.8 14.4 6.4 14.4Z"),
    "Thư mục" to cupertino("M20 4.9Q23 4.9 23 7.8V8.6H1V6Q1 3.1 3.6 3.1H6.5Q7.7 3.1 8.6 3.8L9.1 4.3Q9.9 4.9 10.7 4.9ZM4 20.9Q1 20.9 1 17.9V9.9H23V17.9Q23 20.9 20.3 20.9Z"), "Ứng dụng" to cupertino("M15.3 11Q13 11 13 8.7V3.4Q13 1 15.3 1H20.7Q23 1 23 3.4V8.7Q23 11 20.7 11ZM3.3 11Q1 11 1 8.7V3.4Q1 1 3.3 1H8.7Q11 1 11 3.4V8.7Q11 11 8.7 11ZM3.3 23Q1 23 1 20.6V15.3Q1 13 3.3 13H8.7Q11 13 11 15.3V20.6Q11 23 8.7 23ZM15.3 23Q13 23 13 20.6V15.3Q13 13 15.3 13H20.7Q23 13 23 15.3V20.6Q23 23 20.7 23Z"))
private val refresh = cupertino("M11.6 11.2Q10.8 11.2 10.8 10.4Q10.8 10 11.1 9.8L14.1 6.8Q13.3 6.6 12 6.6Q8.9 6.6 6.7 8.7Q4.6 10.9 4.6 14Q4.6 17 6.7 19.2Q8.9 21.3 12 21.3Q15.1 21.3 17.2 19.2Q19.4 17 19.4 14Q19.4 13.1 20.2 13.1Q21 13.1 21 14Q21 17.7 18.4 20.4Q15.7 23 12 23Q8.2 23 5.6 20.4Q3 17.7 3 14Q3 10.2 5.6 7.6Q8.2 5 12 5Q12.9 5 13.7 5.1L11 2.4Q10.8 2.2 10.8 1.9Q10.8 1 11.6 1Q12 1 12.2 1.2L16.4 5.5Q16.7 5.8 16.7 6.1Q16.7 6.5 16.4 6.8L12.2 11Q12 11.2 11.6 11.2Z")
private val gray = Color(0xFF8E8E93)

@Composable
private fun Section(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
        .background(if (isSystemInDarkTheme()) Color(0xFF1C1C1E) else Color.White)
        .padding(16.dp), Arrangement.spacedBy(12.dp), content = content)
}

@Composable
fun SendPicker(backdrop: Backdrop) {
    val fg = if (isSystemInDarkTheme()) Color.White else Color.Black
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BasicText("Chọn nội dung", Modifier.padding(start = 8.dp), style = style(0, 15))
        kinds.chunked(3).forEachIndexed { r, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEachIndexed { i, (label, icon) ->
                    LiquidButton({ Share.pickKind(r * 3 + i) }, backdrop, Modifier.weight(1f).height(84.dp), horizontalPadding = 4.dp) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Image(icon, null, Modifier.size(26.dp), colorFilter = ColorFilter.tint(Color(Share.accent)))
                            BasicText(label, style = style(2, 13), maxLines = 1)
                        }
                    }
                }
            }
        }
        if (Share.picked > 0) Section {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicText("Đã chọn ${Share.picked} mục", Modifier.weight(1f), style = style(1, 15))
                BasicText("Bỏ chọn", Modifier.clickable(interactionSource = null, indication = null) { Share.clear() }.padding(8.dp),
                    style = style(2, 15).copy(color = Color(Share.accent)))
            }
        }
    }
}

@Composable
fun NearbyList(backdrop: Backdrop) {
    val fg = if (isSystemInDarkTheme()) Color.White else Color.Black
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth().padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            BasicText("Thiết bị lân cận (${Share.peers.size})", Modifier.weight(1f), style = style(0, 15))
            LiquidButton({ Share.scan() }, backdrop, Modifier.size(44.dp), horizontalPadding = 0.dp) {
                Image(refresh, "Làm mới", Modifier.size(20.dp), colorFilter = ColorFilter.tint(fg))
            }
        }
        Section {
            if (Share.peers.isEmpty()) BasicText("Chưa thấy máy nào. Mở LocalSend trên máy kia, cùng mạng Wi-Fi, rồi bấm làm mới.",
                style = style(1, 14).copy(color = gray))
            Share.peers.values.sortedBy { it.alias.lowercase() }.forEach { p ->
                Row(Modifier.fillMaxWidth().clickable(interactionSource = null, indication = null) { Share.send(p) },
                    Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    Box(Modifier.size(46.dp).clip(RoundedCornerShape(23.dp)).background(Color(Share.accent)), Alignment.Center) {
                        BasicText(p.alias.take(1).uppercase(), style = style(0, 19).copy(
                            color = if (Share.accent == 0xFFD1D1D6) Color.Black else Color.White))
                    }
                    Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
                        BasicText(p.alias, style = style(0, 16), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        BasicText("#${p.ip.substringAfterLast('.')} · ${p.ip}", style = style(1, 13).copy(color = gray))
                    }
                    BasicText("Gửi", style = style(2, 15).copy(color = Color(Share.accent)))
                }
            }
        }
    }
}
