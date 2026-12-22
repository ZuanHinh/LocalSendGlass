package com.kyant.backdrop.catalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    private val prefs by lazy { getSharedPreferences("glass", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        tunes.forEach { if (prefs.contains(it.name)) it.set(prefs.getFloat(it.name, it.default)) }
        setContent { MainContent() }
    }

    override fun onStop() {
        super.onStop()
        val e = prefs.edit()
        tunes.forEach { e.putFloat(it.name, it.get()) }
        e.apply()
    }
}
