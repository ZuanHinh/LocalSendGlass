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

abstract class BaseActivity : ComponentActivity() {
    protected val prefs by lazy { getSharedPreferences("glass", MODE_PRIVATE) }
    private val faces = HashMap<Int, FontFamily>()

    @Composable
    protected fun AutoSave() {
        LaunchedEffect(Unit) {
            snapshotFlow {
                tunes.map { it.name to it.get() } + (0..3).map { "weight$it" to Share.weights[it] } +
                    ("dockWidth" to Share.dockWidth) + ("alias" to Share.alias) + ("quickSave" to Share.quickSave) + ("sendOffset" to Share.sendOffset) + ("sendSize" to Share.sendSize) + ("nfcRequireCode" to Share.nfcCode) + ("recvOffset" to Share.headerOffset) + ("recvSize" to Share.titleSize) + ("statusSize" to Share.statusSize) + ("spinSeconds" to Share.spinSeconds) + ("closeSize" to Share.closeSize) + ("history" to Share.history.joinToString("\n"))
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
        Share.clear = { picker.clear() }
        Share.nfc = {
            when {
                card?.isEnabled != true -> Share.status = "Hãy bật NFC"
                picker.items.isEmpty() -> { NfcShare.until = 0; Share.status = "" }
                else -> net.share(picker.items)
            }
        }
        Share.vibrate = {
            @Suppress("DEPRECATION")
            val v = getSystemService(VIBRATOR_SERVICE) as android.os.Vibrator
            if (Build.VERSION.SDK_INT >= 26) v.vibrate(android.os.VibrationEffect.createWaveform(
                LongArray(11) { 164L }, intArrayOf(40, 80, 130, 190, 255, 255, 210, 160, 110, 70, 30), -1))
            else v.vibrate(1800L)
        }
        setContent { AutoSave(); TapEffect { MainContent() } }
    }

    private val card by lazy { NfcAdapter.getDefaultAdapter(this) }
    private val service by lazy { ComponentName(this, NfcService::class.java) }

    private var reading = false
    private val roles = object : Runnable {
        override fun run() {
            val want = !NfcShare.active
            if (want != reading) card?.let {
                reading = want
                if (want) it.enableReaderMode(this@MainActivity, { tag -> read(tag) },
                    NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_NFC_B, null)
                else it.disableReaderMode(this@MainActivity)
            }
            window.decorView.postDelayed(this, 500)
        }
    }

    private fun read(tag: Tag) {
        val link = Ndef.get(tag)?.cachedNdefMessage?.records?.firstOrNull()?.toUri()
        if (link?.scheme == "lsglass") runOnUiThread { net.pull(link) }
        else Share.status = "Máy kia chưa bấm Chạm NFC, hãy thử lại"
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    override fun onResume() {
        super.onResume()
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
        net.start()
        net.watch()
    }

    override fun onStop() {
        super.onStop()
        net.stop()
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
        setContent { AutoSave(); GlassSettings() }
    }

    override fun onPause() {
        super.onPause()
        val e = prefs.edit()
        tunes.forEach { e.putFloat(it.name, it.get()) }
        e.apply()
    }
}
