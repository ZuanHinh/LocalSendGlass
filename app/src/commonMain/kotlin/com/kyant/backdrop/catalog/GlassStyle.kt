package com.kyant.backdrop.catalog

import androidx.compose.ui.graphics.BlendMode
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import com.kyant.backdrop.shadow.InnerShadow
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.isRuntimeShaderSupported

/** Liquid Glass 2.0: the light rim always sits at 90 degrees (top and bottom edges). */
const val GLASS_LIGHT_ANGLE = 90f

/** ...and the dark rim at 180 degrees (left and right edges). */
const val GLASS_DARK_ANGLE = 180f

/** Light rim of the glass; [brightness] 0..1 scales how bright it is. */
fun glassHighlight(brightness: Float, alpha: Float = 1f): Highlight = Highlight(
    alpha = alpha,
    style = HighlightStyle.Default(
        color = Color.White.copy(alpha = (0.5f * brightness * RimLight.factor).coerceIn(0f, 1f)),
        angle = GLASS_LIGHT_ANGLE
    )
)

/**
 * Dark rim of the glass; [darkness] 0..1 scales how dark it is. It needs the edge shader, so
 * on phones without runtime shaders (Android 12 and below) there is no dark rim.
 */
fun glassDarkRim(
    darkness: Float,
    alpha: Float = 1f,
    angle: Float = GLASS_DARK_ANGLE,
    widthDp: Float = DockSettings.darkRimWidth
): Highlight? {
    if (darkness <= 0f || !isRuntimeShaderSupported()) return null
    // A wide, soft stroke: a thin hard line lands on different pixels at the left and right edge
    // (the glass sits on half-pixels), which made one side look darker than the other.
    val w = widthDp.dp
    return Highlight(
        width = w,
        blurRadius = w,
        alpha = alpha,
        style = HighlightStyle.Default(
            color = Color.Black.copy(alpha = (0.5f * darkness).coerceIn(0f, 1f)),
            blendMode = BlendMode.SrcOver,
            angle = angle
        )
    )
}

/** The fainter dark rim on the top and bottom edges (90°): a percent of the side rim's strength. */
fun glassDarkRimTop(darkness: Float, alpha: Float = 1f): Highlight? =
    glassDarkRim(darkness * DockSettings.darkRimTopPercent / 100f, alpha, GLASS_LIGHT_ANGLE, DockSettings.darkRimWidthTop)

/**
 * The tint every Liquid Glass gets in the light theme: the same grey and opacity as the dock, so
 * on a white page no glass turns pure white. It follows the dock's brightness and transparency settings.
 */
fun glassLightTint(): Color {
    val l = DockSettings.dockLightLevel / 100f
    return Color(l, l, l, DockSettings.containerAlpha)
}

/** The custom button colour for the current theme, or null when it is off. */
fun glassButtonColor(dark: Boolean): Color? =
    if (DockSettings.buttonColor.on) DockSettings.buttonColor.color(dark) else null

fun glassCloseColor(dark: Boolean): Color? =
    if (DockSettings.closeColor.on) DockSettings.closeColor.color(dark) else null

/** Same colours, but blended between the light and dark values (0 = light style, 1 = dark style) like the dock does. */
fun glassButtonColorMix(dark: Float): Color? =
    if (DockSettings.buttonColor.on)
        androidx.compose.ui.graphics.lerp(DockSettings.buttonColor.color(false), DockSettings.buttonColor.color(true), dark.coerceIn(0f, 1f))
    else null

fun glassCloseColorMix(dark: Float): Color? =
    if (DockSettings.closeColor.on)
        androidx.compose.ui.graphics.lerp(DockSettings.closeColor.color(false), DockSettings.closeColor.color(true), dark.coerceIn(0f, 1f))
    else null

/** Sets the app-wide glass shadow strength (percent, 0 = no shadow). */
fun setGlassShadow(percent: Float) {
    com.kyant.backdrop.GlassShadow.alpha = percent / 100f
}

/** The iOS 27 hairline rim; the app module cannot see the backdrop library's object itself. */
fun setGlassRim(on: Boolean, strength: Float, widthDp: Float, topShare: Float) {
    com.kyant.backdrop.GlassRim.enabled = on
    com.kyant.backdrop.GlassRim.strength = strength
    com.kyant.backdrop.GlassRim.widthDp = widthDp
    com.kyant.backdrop.GlassRim.topShare = topShare
}

/** The slightly hazy white face of the iOS 27 glass in the light theme, with its soft inner shade. */
object Ios27Face {
    var on by mutableStateOf(true)
    var level by mutableIntStateOf(252)
    var opacity by mutableFloatStateOf(0.92f)
    var shade by mutableFloatStateOf(1f)

    fun color(): Color = Color(level, level, level).copy(alpha = opacity)

    fun innerShadow(radius: Dp): InnerShadow? =
        if (shade <= 0f) null
        else InnerShadow(
            radius = radius,
            offset = DpOffset(0.dp, radius * 0.4f),
            color = Color.Black.copy(alpha = (0.045f * shade).coerceIn(0f, 1f))
        )
}
