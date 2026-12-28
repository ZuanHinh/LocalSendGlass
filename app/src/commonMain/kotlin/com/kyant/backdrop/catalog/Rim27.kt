package com.kyant.backdrop.catalog

import androidx.compose.runtime.*

object Rim27 {
    var strength by mutableFloatStateOf(100f)
    var width by mutableFloatStateOf(5f)
    var top by mutableFloatStateOf(30f)
    fun apply() = setGlassRim(strength > 0f, strength / 100f, width / 10f, top / 100f)
}
