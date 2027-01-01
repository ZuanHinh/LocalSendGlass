package com.kyant.backdrop.catalog

import androidx.compose.runtime.*
import androidx.compose.ui.text.font.FontFamily

data class Peer(val alias: String, val ip: String, val port: Int, val https: Boolean, val fingerprint: String)

object Share {
    var alias by mutableStateOf("LocalSend Glass")
    var quickSave by mutableStateOf(false)
    var status by mutableStateOf("")
    var ask by mutableStateOf<String?>(null)
    var answer: (Boolean) -> Unit = {}
    val peers = mutableStateMapOf<String, Peer>()
    var dockWidth by mutableStateOf(220f)
    var logo: androidx.compose.ui.graphics.ImageBitmap? = null
    val history = mutableStateListOf<String>()
    fun log(text: String) {
        history.add(0, text.replace("\n", " "))
        while (history.size > 100) history.removeAt(history.lastIndex)
    }
    var tags by mutableStateOf("")
    var closeSize by mutableStateOf(16f)
    var headerOffset by mutableStateOf(50f)
    var sendOffset by mutableStateOf(0f)
    var sendSize by mutableStateOf(30f)
    var titleSize by mutableStateOf(40f)
    var statusSize by mutableStateOf(32f)
    var spinSeconds by mutableStateOf(8f)
    var state by mutableStateOf("Chưa sẵn sàng")
    var pickKind: (Int) -> Unit = {}
    var nfcCode by mutableStateOf(true)
    var nfc: () -> Unit = {}
    var tapName by mutableStateOf("")
    var tapId by mutableStateOf(0)
    fun tap(name: String) {
        tapName = name
        tapId += 1
    }
    var vibrate: () -> Unit = {}
    var clear: () -> Unit = {}
    var preview by mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null)
    var received by mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null)
    var progress by mutableStateOf(0f)
    var done by mutableStateOf(false)
    var isVideo by mutableStateOf(false)
    var lastUri = ""
    var demo: () -> Unit = {}
    var vibOn by mutableStateOf(true)
    var vibStrength by mutableStateOf(160f)
    var vibLength by mutableStateOf(1800f)
    var vibStyle by mutableStateOf(0f)
    val vibStyles = listOf("Mạnh dần rồi nhẹ", "Đều liên tục", "Nhịp đập", "NameDrop")
    var formatTime: (Long) -> String = { "" }
    var thumb: (String) -> androidx.compose.ui.graphics.ImageBitmap? = { null }
    var forget: (String) -> Unit = {}
    var liveTest: () -> Unit = {}
    var liveColor by mutableStateOf(0f)
    val liveColorNames = listOf("Đen", "Xám", "Tím", "Hồng", "Cam", "Xanh lá", "Xanh dương", "Xanh đồng hồ")
    val liveColors = listOf(0xFF000000, 0xFF5A5A5E, 0xFF7D4CDB, 0xFFE0457B, 0xFFE8701A, 0xFF2E9E4F, 0xFF0088FF, 0xFF3879EF)
    var accent by mutableStateOf(0xFF0088FF)
    // Den va trang tuyen khong hien tren vien Huawei nen dung xam
    val accents = listOf("Xanh dương" to 0xFF0088FF, "Xanh đồng hồ" to 0xFF3879EF, "Xanh đêm" to 0xFF1C2D5A,
        "Tím" to 0xFF7D4CDB, "Hồng" to 0xFFE0457B, "Cam" to 0xFFE8701A, "Xanh lá" to 0xFF2E9E4F,
        "Đen" to 0xFF2C2C2E, "Trắng" to 0xFFD1D1D6)
    var pickAccent: (Long) -> Unit = {}
    var notices = ""
    var bgReceive by mutableStateOf(false)
    var setBackground: (Boolean) -> Unit = {}
    var message by mutableStateOf<String?>(null)
    var from by mutableStateOf("")
    var fileLabel by mutableStateOf("")
    var fileCount by mutableStateOf(1)
    var fileSize by mutableStateOf(0L)
    var cardOpen by mutableStateOf(false)
    var copy: (String) -> Unit = {}
    var openLink: (String) -> Unit = {}
    var inApp = false
    var dismissing: () -> Unit = {}
    var picked by mutableStateOf(0)
    var pick: () -> Unit = {}
    var send: (Peer) -> Unit = {}
    var scan: () -> Unit = {}
    var face: (Int) -> FontFamily = { FontFamily.Default }
    val weightNames = listOf("Tiêu đề", "Nội dung", "Chữ trên nút", "Chữ thanh dưới")
    val weights = mutableStateListOf(700f, 500f, 500f, 500f)
}
