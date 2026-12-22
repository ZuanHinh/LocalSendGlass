package com.kyant.backdrop.catalog

import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import androidx.compose.ui.text.font.FontFamily
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    private val prefs by lazy { getSharedPreferences("glass", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        tunes.forEach { if (prefs.contains(it.name)) it.set(prefs.getFloat(it.name, it.default)) }
        val face = if (Build.VERSION.SDK_INT >= 26) Typeface.Builder(assets, "fonts/pretendard.ttf")
            .setFontVariationSettings("'wght' 500").build() else Typeface.DEFAULT
        val font = FontFamily(androidx.compose.ui.text.font.Typeface(face))
        setContent { MainContent(font) }
    }

    override fun onStop() {
        super.onStop()
        val e = prefs.edit()
        tunes.forEach { e.putFloat(it.name, it.get()) }
        e.apply()
    }
}
