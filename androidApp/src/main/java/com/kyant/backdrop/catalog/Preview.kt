package com.kyant.backdrop.catalog

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream
import java.io.InputStream

fun decode(side: Int, open: () -> InputStream): Bitmap? = runCatching {
    val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    open().use { BitmapFactory.decodeStream(it, null, o) }
    var sample = 1
    while (maxOf(o.outWidth, o.outHeight) / (sample * 2) >= side) sample *= 2
    o.inJustDecodeBounds = false
    o.inSampleSize = sample
    open().use { BitmapFactory.decodeStream(it, null, o) }
}.getOrNull()

// Anh cuc nho gui kem loi xin gui
fun thumbnail(f: Outgoing): String? {
    if (!f.type.startsWith("image/")) return null
    val big = decode(48, f.open) ?: return null
    val k = 40f / maxOf(big.width, big.height)
    val small = Bitmap.createScaledBitmap(big, maxOf(1, (big.width * k).toInt()), maxOf(1, (big.height * k).toInt()), true)
    val out = ByteArrayOutputStream()
    small.compress(Bitmap.CompressFormat.JPEG, 60, out)
    return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
}

fun fromBase64(text: String): ImageBitmap? = runCatching {
    val b = Base64.decode(text, Base64.DEFAULT)
    BitmapFactory.decodeByteArray(b, 0, b.size)?.asImageBitmap()
}.getOrNull()
