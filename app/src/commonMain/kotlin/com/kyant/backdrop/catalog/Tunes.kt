package com.kyant.backdrop.catalog

import kotlin.math.abs

class Tune(val name: String, val label: String, val get: () -> Float, val set: (Float) -> Unit, limit: Float? = null) {
    val default = get()
    val max = limit ?: maxOf(abs(default) * 3f, 1f)
    val min = if (default < 0f) -max else 0f
}

val tunes = listOf(
    Tune("rim27strength", "Độ đậm viền iOS 27 (%)", { Rim27.strength }, { Rim27.strength = it; Rim27.apply() }, 200f),
    Tune("rim27width", "Độ dày viền iOS 27 (x0,1 dp)", { Rim27.width }, { Rim27.width = it; Rim27.apply() }, 30f),
    Tune("rim27top", "Viền phía trên (%)", { Rim27.top }, { Rim27.top = it; Rim27.apply() }, 100f),
    Tune("rim27face", "Độ đục mặt kính sáng (%)", { Ios27Face.opacity * 100f }, { Ios27Face.opacity = it / 100f }, 100f),
    Tune("rim27shade", "Bóng trong của mặt kính (%)", { Ios27Face.shade * 100f }, { Ios27Face.shade = it / 100f }, 200f),
    Tune("popupwait2", "Đợi trước khi hiện thẻ (ms)", { PopupGlass.delayMs }, { PopupGlass.delayMs = it }, 3000f),
    Tune("sheetblur", "Độ mờ thanh tiêu đề", { SheetBar.blur }, { SheetBar.blur = it }, 60f),
    Tune("sheettint", "Độ đục khi cuộn (%)", { SheetBar.tint }, { SheetBar.tint = it }, 100f),
    Tune("popupblurdp", "Làm mờ màn hình phía sau (dp)", { PopupGlass.behind }, { PopupGlass.behind = it }, 60f),
    Tune("popupopacity", "Độ đục khung (%)", { PopupGlass.opacity }, { PopupGlass.opacity = it }, 100f),
    Tune("popupblur", "Độ mờ của kính", { PopupGlass.blur }, { PopupGlass.blur = it }, 64f),
    Tune("popuplensHeight", "Độ cao khúc xạ", { PopupGlass.lensHeight }, { PopupGlass.lensHeight = it }, 64f),
    Tune("popuplensAmount", "Độ mạnh khúc xạ", { PopupGlass.lensAmount }, { PopupGlass.lensAmount = it }, 64f),
    Tune("popupcorner", "Bo góc", { PopupGlass.corner }, { PopupGlass.corner = it }, 80f),
    Tune("popuppreview", "Ảnh nền trong khung (%)", { PopupGlass.preview }, { PopupGlass.preview = it }, 100f),
    Tune("shadowRim", "Độ đậm bóng đổ (%)", { com.kyant.backdrop.GlassShadow.alpha * 100f },
        { com.kyant.backdrop.GlassShadow.alpha = (it / 100f).coerceIn(0f, 1f) }, 100f),
    Tune("rimLight", "Độ sáng viền sáng (giao diện sáng)", { RimLight.light }, { RimLight.light = it }),
    Tune("rimDark", "Độ sáng viền sáng (giao diện tối)", { RimLight.dark }, { RimLight.dark = it }),
    Tune("containerAlpha", "Độ đục thanh dock", { DockSettings.containerAlpha }, { DockSettings.containerAlpha = it }),
    Tune("thumbAlpha", "Độ đục viên nổi", { DockSettings.thumbAlpha }, { DockSettings.thumbAlpha = it }),
    Tune("thumbBlack", "Viên kính nổi màu đen", { DockSettings.thumbBlack }, { DockSettings.thumbBlack = it }),
    Tune("thumbBlackAlpha", "Độ đậm viên kính đen", { DockSettings.thumbBlackAlpha }, { DockSettings.thumbBlackAlpha = it }),
    Tune("thumbBlackDark", "Độ tối nền xuyên qua kính đen", { DockSettings.thumbBlackDark }, { DockSettings.thumbBlackDark = it }),
    Tune("chromaStrength", "Độ quang sai của viên nổi", { DockSettings.chromaStrength }, { DockSettings.chromaStrength = it }),
    Tune("chromaTop", "Quang sai ở cạnh trên (so với phần còn lại)", { DockSettings.chromaTop }, { DockSettings.chromaTop = it }),
    Tune("darkRimWidth", "Độ rộng viền đen trái / phải (180°)", { DockSettings.darkRimWidth }, { DockSettings.darkRimWidth = it }),
    Tune("darkRimWidthTop", "Độ rộng viền đen trên / dưới (90°)", { DockSettings.darkRimWidthTop }, { DockSettings.darkRimWidthTop = it }),
    Tune("darkRimTopPercent", "Viền đen cạnh trên/dưới (90°)", { DockSettings.darkRimTopPercent }, { DockSettings.darkRimTopPercent = it }),
    Tune("lightRimScale", "Viền đen ở giao diện sáng", { DockSettings.lightRimScale }, { DockSettings.lightRimScale = it }),
    Tune("dockDarkRim", "Độ đen viền đen – thanh dock", { DockSettings.dockDarkRim }, { DockSettings.dockDarkRim = it }),
    Tune("dockHighlightBrightness", "Độ sáng viền sáng – thanh dock", { DockSettings.dockHighlightBrightness }, { DockSettings.dockHighlightBrightness = it }),
    Tune("dockRefractionPercent", "Độ khúc xạ – thanh dock", { DockSettings.dockRefractionPercent }, { DockSettings.dockRefractionPercent = it }),
    Tune("buttonDarkRim", "Độ đen viền đen – nút kính", { DockSettings.buttonDarkRim }, { DockSettings.buttonDarkRim = it }),
    Tune("dockBlurDp", "Độ mờ nền của thanh dock", { DockSettings.dockBlurDp }, { DockSettings.dockBlurDp = it }),
    Tune("thumbBlurDp", "Độ mờ của bóng nổi", { DockSettings.thumbBlurDp }, { DockSettings.thumbBlurDp = it }),
    Tune("dockLightLevel", "Độ sáng thanh dock (giao diện sáng)", { DockSettings.dockLightLevel }, { DockSettings.dockLightLevel = it }),
    Tune("dockDarkLevel", "Độ sáng thanh dock (giao diện tối)", { DockSettings.dockDarkLevel }, { DockSettings.dockDarkLevel = it }),
    Tune("tabFadePercent", "Độ trong suốt chữ xanh khi có ảnh phía sau dock", { DockSettings.tabFadePercent }, { DockSettings.tabFadePercent = it }),
    Tune("tabLiftPercent", "Độ sáng chữ xanh khi có ảnh phía sau dock", { DockSettings.tabLiftPercent }, { DockSettings.tabLiftPercent = it })
)

