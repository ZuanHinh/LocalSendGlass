package com.kyant.backdrop.catalog

import android.content.Intent
import android.net.Uri
import android.nfc.NdefMessage
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.ui.graphics.asImageBitmap

// The nho nhan tep tren nen trong suot, khong mo giao dien chinh
class NfcOpenActivity : BaseActivity() {
    private val net by lazy { LocalSend(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val demo = intent.getBooleanExtra("demo", false)
        val incoming = intent.getBooleanExtra("incoming", false)
        val link = if (demo || incoming) null else find()
        if (!demo && !incoming && link?.scheme != "lsglass") return finish()
        load()
        if (!incoming) {
            Share.preview = null
            Share.received = null
            Share.progress = 0f
            Share.done = false
            Share.isVideo = false
            Share.lastUri = ""
            Share.status = ""
            Share.ask = null
        }
        if (link != null) {
            RecvService.hold()
            holding = true
            net.start()
        }
        androidx.core.view.WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(androidx.core.view.WindowInsetsCompat.Type.statusBars())
        }
        window.decorView.setOnApplyWindowInsetsListener { view, insets ->
            if (android.os.Build.VERSION.SDK_INT >= 28) insets.displayCutout?.boundingRects
                ?.firstOrNull { it.top < view.resources.displayMetrics.heightPixels / 4 }
                ?.let { Notch.rect = androidx.compose.ui.geometry.Rect(it.left.toFloat(), it.top.toFloat(), it.right.toFloat(), it.bottom.toFloat()) }
            view.onApplyWindowInsets(insets)
        }
        setContent { TapEffect { IslandCard(!incoming, { open() }, { leave() }) } }
        if (demo) {
            showDemo()
            Share.tap("Thiết bị mẫu")
        } else if (!incoming) net.pull(link!!)
    }

    private var holding = false

    override fun onDestroy() {
        super.onDestroy()
        if (holding) {
            net.stop()
            RecvService.release()
        }
    }

    // Xem thu de chinh kinh, khong truyen tep
    private fun showDemo() {
        val bitmap = android.graphics.Bitmap.createBitmap(32, 40, android.graphics.Bitmap.Config.ARGB_8888)
        for (x in 0 until 32) for (y in 0 until 40)
            bitmap.setPixel(x, y, android.graphics.Color.rgb(60 + x * 6, 90 + y * 3, 220 - y * 3))
        Share.preview = bitmap.asImageBitmap()
        Share.ask = "Thiết bị mẫu muốn gửi 1 ảnh"
        Share.answer = { yes -> if (yes) { Share.ask = null; Share.status = "Đã nhận"; Share.progress = 1f; Share.received = Share.preview } }
    }

    // Dang nhan do thi chi an di de khong ngat truyen tep
    private fun leave() {
        if (Share.ask == null && Share.progress > 0f && !Share.done) moveTaskToBack(true) else finish()
    }

    private fun open() {
        val uri = Uri.parse(Share.lastUri)
        runCatching {
            startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri, contentResolver.getType(uri))
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
        }
        finish()
    }

    @Suppress("DEPRECATION")
    private fun find(): Uri? {
        intent.data?.let { return it }
        val message = intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES)?.firstOrNull() as? NdefMessage
            ?: intent.getParcelableExtra<Tag>(NfcAdapter.EXTRA_TAG)?.let { Ndef.get(it)?.cachedNdefMessage }
        return message?.records?.firstOrNull()?.toUri()
    }
}
