package com.kyant.backdrop.catalog

import android.graphics.Typeface
import android.content.ComponentName
import android.content.Intent
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.nfc.cardemulation.CardEmulation
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.asImageBitmap

private var loaded = false
@Volatile private var demoRun = 0

abstract class BaseActivity : ComponentActivity() {
    protected val prefs by lazy { getSharedPreferences("glass", MODE_PRIVATE) }
    private val faces = HashMap<Int, FontFamily>()

    @Composable
    protected fun AutoSave() {
        LaunchedEffect(Unit) {
            snapshotFlow {
                tunes.map { it.name to it.get() } + (0..3).map { "weight$it" to Share.weights[it] } +
                    ("dockWidth" to Share.dockWidth) + ("alias" to Share.alias) + ("quickSave" to Share.quickSave) + ("liveColor" to Share.liveColor) + ("vibOn" to Share.vibOn) + ("vibStrength" to Share.vibStrength) + ("vibLength" to Share.vibLength) + ("vibStyle" to Share.vibStyle) + ("sendOffset" to Share.sendOffset) + ("sendSize" to Share.sendSize) + ("nfcRequireCode" to Share.nfcCode) + ("recvOffset" to Share.headerOffset) + ("recvSize" to Share.titleSize) + ("statusSize" to Share.statusSize) + ("spinSeconds" to Share.spinSeconds) + ("closeSize" to Share.closeSize) + ("history" to Share.history.joinToString("\n"))
            }.collect { values ->
                val e = prefs.edit()
                values.forEach { (k, v) ->
                    when (v) {
                        is Float -> e.putFloat(k, v)
                        is String -> e.putString(k, v)
                        is Boolean -> e.putBoolean(k, v)
                    }
                }
                e.apply()
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun clearBars() {
        window.statusBarColor = 0
        window.navigationBarColor = 0
        if (Build.VERSION.SDK_INT >= 28) {
            window.navigationBarDividerColor = 0
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        if (Build.VERSION.SDK_INT >= 29) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
    }

    private fun vibrate() {
        if (!Share.vibOn) return
        @Suppress("DEPRECATION")
        val v = getSystemService(VIBRATOR_SERVICE) as android.os.Vibrator
        val length = Share.vibLength.toLong()
        if (Build.VERSION.SDK_INT < 26) return v.vibrate(length)
        val style = Share.vibStyle.toInt()
        // May khong chinh duoc bien do: muc nhe duoc gia lap bang bat tat nhanh
        // May khong chinh duoc bien do: nhe dan bang cach rut ngan moi nhip rung
        if (style == 0 && !v.hasAmplitudeControl()) {
            val slots = (length / 40).toInt().coerceAtLeast(1)
            val times = LongArray(slots * 2)
            for (i in 0 until slots) {
                val on = (8 + 32 * kotlin.math.sin(Math.PI * (i + 0.5) / slots)).toLong().coerceAtMost(40L)
                times[i * 2] = 40L - on
                times[i * 2 + 1] = on
            }
            return v.vibrate(android.os.VibrationEffect.createWaveform(times, -1))
        }
        if (style == 3) {
            // nghi, rung, nghi, rung... : go don dap dan, roi mot cu "thup" va hai nhip doi
            val times = longArrayOf(0, 8, 110, 8, 90, 10, 70, 10, 54, 12, 40, 12, 28, 14, 18, 16, 10, 18,
                110, 70, 90, 16, 120, 10)
            val levels = intArrayOf(0, 40, 0, 55, 0, 70, 0, 90, 0, 110, 0, 135, 0, 160, 0, 185, 0, 210,
                0, 255, 0, 120, 0, 60)
            return v.vibrate(android.os.VibrationEffect.createWaveform(times, levels, -1))
        }
        val soft = !v.hasAmplitudeControl() && Share.vibStrength < 128f
        val step = if (soft) 7L else if (style == 2) 120L else length / 22
        val count = (length / step).toInt().coerceAtLeast(1)
        val levels = IntArray(count) { i ->
            val level = when {
                soft -> if (i % 2 == 0) 255f else 0f
                style == 2 -> if (i % 2 == 0) Share.vibStrength else 0f
                style == 1 -> Share.vibStrength
                else -> Share.vibStrength * (0.15f + 0.85f * kotlin.math.sin(Math.PI * (i + 0.5) / count).toFloat())
            }
            level.toInt().coerceIn(0, 255)
        }
        v.vibrate(android.os.VibrationEffect.createWaveform(LongArray(count) { step }, levels, -1))
    }

    protected fun load() {
        enableEdgeToEdge(
            androidx.activity.SystemBarStyle.auto(0, 0),
            androidx.activity.SystemBarStyle.auto(0, 0)
        )
        clearBars()
        @Suppress("DEPRECATION")
        val d = windowManager.defaultDisplay
        d.supportedModes
            .filter { it.physicalWidth == d.mode.physicalWidth && it.physicalHeight == d.mode.physicalHeight }
            .maxByOrNull { it.refreshRate }
            ?.let { m -> window.attributes = window.attributes.apply { preferredDisplayModeId = m.modeId } }
        if (!loaded) {
            loaded = true
            tunes.forEach { if (prefs.contains(it.name)) it.set(prefs.getFloat(it.name, it.default)) }
            val deviceName = android.provider.Settings.Global.getString(contentResolver, "device_name")
                ?.takeIf { it.isNotBlank() } ?: Build.MODEL
            Share.alias = prefs.getString("alias", null)
                ?.takeIf { it.isNotBlank() && it != Build.MODEL } ?: deviceName
            Share.quickSave = prefs.getBoolean("quickSave", false)
            Share.dockWidth = prefs.getFloat("dockWidth", 220f)
            for (i in 0..3) Share.weights[i] = prefs.getFloat("weight$i", Share.weights[i])
        }
        if (Share.history.isEmpty()) Share.history.addAll(prefs.getString("history", "")!!.split("\n").filter { it.isNotEmpty() })
        Share.closeSize = prefs.getFloat("closeSize", Share.closeSize)
        Share.headerOffset = prefs.getFloat("recvOffset", Share.headerOffset)
        Share.titleSize = prefs.getFloat("recvSize", Share.titleSize)
        Share.statusSize = prefs.getFloat("statusSize", Share.statusSize)
        Share.spinSeconds = prefs.getFloat("spinSeconds", Share.spinSeconds)
        Share.nfcCode = prefs.getBoolean("nfcRequireCode", false)
        Share.sendOffset = prefs.getFloat("sendOffset", 0f)
        Share.sendSize = prefs.getFloat("sendSize", 30f)
        Share.vibrate = { vibrate() }
        Share.vibOn = prefs.getBoolean("vibOn", true)
        Share.vibStrength = prefs.getFloat("vibStrength", 160f)
        Share.vibLength = prefs.getFloat("vibLength", 1800f)
        Share.vibStyle = prefs.getFloat("vibStyle", 0f)
        Share.thumb = { android.graphics.BitmapFactory.decodeFile(it)?.asImageBitmap() }
        Share.forget = { java.io.File(it).delete() }
        Share.formatTime = { java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT, java.text.DateFormat.SHORT)
            .format(java.util.Date(it)) }
        Share.liveTest = {
            if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
            val app = applicationContext
            keepAlive(app, true)
            val token = ++demoRun
            Live.cancelled = false
            Live.peer = "iPhone 18 Pro"; Live.total = 12_400_000L; Live.count = 3
            Live.kinds.clear(); Live.kinds.add("ảnh")
            kotlin.concurrent.thread {
                Thread.sleep(3000) // kip vuot ra man hinh chinh
                for (i in 0..100) {
                    if (demoRun != token) return@thread
                    if (Live.cancelled) {
                        app.getSystemService(android.app.NotificationManager::class.java).run { cancel(1); cancel(4) }
                        keepAlive(app, false)
                        return@thread
                    }
                    showLive(app, "Đang nhận tệp", "anh.jpg", i, angle = i * 45f % 360f, first = i == 0)
                    if (i < 100) Thread.sleep(500)
                }
                showLive(app, "Đã nhận", "anh.jpg", 100, done = true, first = false)
                Thread.sleep(3000)
                showReceived(app, "anh.jpg")
                keepAlive(app, false)
            }
        }
        Share.liveColor = prefs.getFloat("liveColor", 0f)
        Share.accent = prefs.getLong("accent", 0xFF0088FF)
        Share.notices = assets.open("notices.txt").bufferedReader().use { it.readText() }
        Share.copy = { value ->
            (getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager)
                .setPrimaryClip(android.content.ClipData.newPlainText("LocalSend", value))
        }
        Share.openLink = { value ->
            val uri = android.net.Uri.parse(value)
            runCatching {
                startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW)
                    .setDataAndType(uri, if (uri.scheme == "content") contentResolver.getType(uri) else null)
                    .apply { if (uri.scheme != "content") data = uri }
                    .addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION))
            }
        }
        Share.logo = assets.open("logo.png").use { android.graphics.BitmapFactory.decodeStream(it) }.asImageBitmap()
        Share.face = { w -> faces.getOrPut(w) {
            val t = if (Build.VERSION.SDK_INT >= 26) Typeface.Builder(assets, "fonts/pretendard.ttf")
                .setFontVariationSettings("'wght' $w").setWeight(w).build() else Typeface.DEFAULT
            FontFamily(androidx.compose.ui.text.font.Typeface(t))
        } }
    }
}

class MainActivity : BaseActivity() {
    private val net by lazy { LocalSend(applicationContext) }
    private val picker = Picker(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        load()
        Share.pickKind = picker::pick
        Share.send = { net.send(it, picker.items) }
        Share.scan = { net.scan() }
        Share.setBackground = { on ->
            if (on && !android.provider.Settings.canDrawOverlays(this)) {
                Share.status = "Bật quyền vẽ trên ứng dụng khác rồi bật lại công tắc"
                startActivity(Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            } else {
                Share.bgReceive = on
                prefs.edit().putBoolean("bgReceive", on).commit()
                RecvService.apply(this)
            }
        }
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
        applyIcon(Share.accent)
        Share.pickAccent = { color ->
            if (color != Share.accent) android.app.AlertDialog.Builder(this)
                .setTitle("Đổi màu ứng dụng").setMessage("Khởi động lại app để áp dụng.")
                .setPositiveButton("Khởi động lại") { _, _ ->
                    prefs.edit().putLong("accent", color).commit()
                    applyIcon(color)
                    startActivity(Intent.makeRestartActivityTask(ComponentName(this, MainActivity::class.java)))
                    Runtime.getRuntime().exit(0)
                }.setNegativeButton("Hủy", null).show()
        }
        Share.clear = { picker.clear() }
        Share.nfc = {
            when {
                card?.isEnabled != true -> Share.status = "Hãy bật NFC"
                picker.items.isEmpty() -> { NfcShare.until = 0; Share.status = "" }
                else -> net.share(picker.items)
            }
        }
                setContent { AutoSave(); WithAppleOverscroll { TapEffect { MainContent(); GallerySheet() } } }
    }

    private val card by lazy { NfcAdapter.getDefaultAdapter(this) }
    private val service by lazy { ComponentName(this, NfcService::class.java) }

    private var reading = false
    private val roles = object : Runnable {
        override fun run() {
            val want = NfcShare.active
            if (want != reading) card?.let {
                reading = want
                if (want) it.enableReaderMode(this@MainActivity, { tag -> read(tag) },
                    NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_NFC_B or NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK, null)
                else it.disableReaderMode(this@MainActivity)
            }
            window.decorView.postDelayed(this, 500)
        }
    }

    private fun read(tag: Tag) {
        val iso = android.nfc.tech.IsoDep.get(tag) ?: return
        fun ok(r: ByteArray) = r.size >= 2 && r[r.size - 2] == 0x90.toByte() && r[r.size - 1] == 0.toByte()
        runCatching {
            iso.connect()
            iso.timeout = 3000
            val aid = byteArrayOf(0xF0.toByte(), 0x4C, 0x53, 0x47, 0x4C, 0x41, 0x53, 0x53)
            if (!ok(iso.transceive(byteArrayOf(0, 0xA4.toByte(), 4, 0, 8) + aid))) {
                Share.status = "Máy kia chưa cài bản LocalSend Glass mới"
                return
            }
            // Link phai vua mot goi NFC (duoi 256 byte)
            val link = NfcShare.link.replace(Regex("name=.*"), "name=" + Uri.encode(Share.alias.take(12))).toByteArray()
            val reply = iso.transceive(byteArrayOf(0x80.toByte(), 1, 0, 0, link.size.toByte()) + link)
            Share.status = if (ok(reply)) "Đã chạm, chờ máy kia nhận" else "Máy kia không nhận, hãy chạm lại"
            if (ok(reply)) Share.vibrate()
            iso.close()
        }.onFailure { Share.status = "Chạm chưa đủ lâu, hãy thử lại" }
    }

    private fun applyIcon(color: Long) {
        val chosen = Share.accents.indexOfFirst { it.second == color }.coerceAtLeast(0)
        // Bat cai moi truoc de luc nao cung con mot bieu tuong
        for (i in listOf(chosen) + (Share.accents.indices - chosen)) packageManager.setComponentEnabledSetting(
            ComponentName(packageName, "com.kyant.backdrop.catalog.Icon$i"),
            if (i == chosen) android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            else android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            android.content.pm.PackageManager.DONT_KILL_APP)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        Share.inApp = true
        keepAlive(applicationContext, false)
        getSystemService(android.app.NotificationManager::class.java).run { cancel(1); cancel(4) }
        card?.let { CardEmulation.getInstance(it).setPreferredService(this, service) }
        if (picker.items.isNotEmpty()) Share.nfc()
        roles.run()
        intent?.data?.takeIf { it.scheme == "lsglass" }?.let {
            intent.data = null
            net.pull(it)
        }
    }

    override fun onStart() {
        super.onStart()
        load()
        RecvService.hold()
        Share.bgReceive = RecvService.enabled(this)
        RecvService.apply(this)
        net.start()
        net.watch()
    }

    override fun onStop() {
        super.onStop()
        Share.inApp = false
        if (Live.busy) keepAlive(applicationContext, true)
        if (!Live.busy) {
            net.stop()
            RecvService.release()
        } else RecvService.release()
        NfcShare.until = 0
    }

    override fun onPause() {
        super.onPause()
        card?.let { CardEmulation.getInstance(it).unsetPreferredService(this) }
        window.decorView.removeCallbacks(roles)
        if (reading) card?.disableReaderMode(this)
        reading = false
        val e = prefs.edit().putString("alias", Share.alias).putBoolean("quickSave", Share.quickSave).putFloat("dockWidth", Share.dockWidth)
        for (i in 0..3) e.putFloat("weight$i", Share.weights[i])
        e.apply()
    }
}

class GlassSettingsActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        load()
        Share.demo = { startActivity(android.content.Intent(this, NfcOpenActivity::class.java).putExtra("demo", true)) }
        setContent { AutoSave(); WithAppleOverscroll { GlassSettings() } }
    }

    override fun onPause() {
        super.onPause()
        val e = prefs.edit()
        tunes.forEach { e.putFloat(it.name, it.get()) }
        e.apply()
    }
}
