package com.kyant.backdrop.catalog

import androidx.compose.runtime.*

object RimLight {
    var light by mutableFloatStateOf(100f)
    var dark by mutableFloatStateOf(100f)
    var isDark by mutableStateOf(false)
    val factor get() = (if (isDark) dark else light) / 100f
}
