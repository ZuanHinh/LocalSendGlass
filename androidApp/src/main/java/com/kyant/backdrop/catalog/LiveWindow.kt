package com.kyant.backdrop.catalog

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle

private var logo: Bitmap? = null

private fun spinning(context: Context, angle: Float): Bitmap {
    val source = logo ?: context.assets.open("logo.png").use { BitmapFactory.decodeStream(it) }.also { logo = it }
    val out = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    canvas.rotate(angle, source.width / 2f, source.height / 2f)
    canvas.drawBitmap(source, 0f, 0f, Paint(Paint.FILTER_BITMAP_FLAG).apply {
        colorFilter = PorterDuffColorFilter(-1, PorterDuff.Mode.SRC_IN)
    })
    return out
}

private fun tick(): Bitmap {
    val out = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
    val path = androidx.core.graphics.PathParser.createPathFromPathData("M12 23Q7.5 23 4.3 19.8Q1 16.5 1 12Q1 7.5 4.2 4.2Q7.5 1 12 1Q16.4 1 19.7 4.3Q23 7.5 23 12Q23 16.5 19.7 19.8Q16.5 23 12 23ZM11.4 17 16.9 8.4Q17.2 8 17.2 7.7Q17.2 7.3 16.9 7.1Q16.6 6.8 16.2 6.8Q15.8 6.8 15.5 7.3L10.5 15.4L7.9 12Q7.6 11.5 7.1 11.5Q6.7 11.5 6.4 11.8Q6.2 12.1 6.2 12.5Q6.2 12.8 6.4 13.2L9.6 17Q10 17.5 10.5 17.5Q11 17.5 11.4 17Z")
    Canvas(out).apply { scale(4f, 4f) }.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = -1 })
    return out
}

fun showLive(context: Context, title: String, text: String, progress: Int,
             sending: Boolean = false, angle: Float = 0f, done: Boolean = false, first: Boolean = true) {
    if (Build.VERSION.SDK_INT < 26) return
    val manager = context.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(NotificationChannel("live", "Tiến trình", NotificationManager.IMPORTANCE_HIGH))
    val icon = Icon.createWithBitmap(if (done) tick() else spinning(context, angle))
    val color = Share.accent.toInt()
    val short = if (done) "Xong" else "$progress% ${if (sending) "↑" else "↓"}"
    val capsule = Bundle().apply {
        putInt("notification.live.capsuleStatus", 1)
        putInt("notification.live.capsuleType", 1)
        putParcelable("notification.live.capsuleIcon", icon)
        putInt("notification.live.capsuleBgColor", color)
        putString("notification.live.capsuleTitle", short)
        putString("notification.live.capsuleContent", title)
    }
    val feature = Bundle().apply {
        putInt("notification.live.feature.indicatorType", 1)
        putInt("notification.live.feature.progress", progress)
        putInt("notification.live.feature.progressColor", color)
    }
    val live = Bundle().apply {
        putInt("notification.live.operation", if (first) 0 else 1)
        putString("notification.live.event", "DELIVERY")
        putInt("notification.live.type", 3)
        putCharSequence("notification.live.titleOverlay", title)
        putBundle("notification.live.capsule", capsule)
        putBundle("notification.live.feature", feature)
    }
    val notification = Notification.Builder(context, "live")
        .setSmallIcon(icon).setContentTitle(title).setContentText(text).setColor(color)
        .setProgress(100, progress, false).setOnlyAlertOnce(true).addExtras(live).build()
    manager.notify(1, notification)
}

// Cap nhat vien theo Share.progress cho den khi truyen xong hoac dung
object Live {
    @Volatile private var run = 0
    @Volatile var busy = false

    fun start(context: Context, name: String, sending: Boolean) {
        val mine = ++run
        busy = true
        keepAlive(context, true)
        kotlin.concurrent.thread {
            var angle = 0f
            var first = true
            while (run == mine) {
                runCatching {
                    showLive(context, if (sending) "Đang gửi tệp" else "Đang nhận tệp", name,
                        (Share.progress * 100).toInt().coerceIn(0, 100), sending, angle, first = first)
                }
                first = false
                angle = (angle + 45f) % 360f
                Thread.sleep(400)
            }
        }
    }

    fun finish(context: Context, ok: Boolean, sending: Boolean) {
        run++
        busy = false
        val manager = context.getSystemService(NotificationManager::class.java)
        kotlin.concurrent.thread {
            Thread.sleep(450)
            if (!ok) {
                keepAlive(context, false)
                return@thread manager.cancel(1)
            }
            val mine = run
            showLive(context, if (sending) "Đã gửi" else "Đã nhận", "Hoàn tất", 100, sending, done = true, first = false)
            Thread.sleep(4000)
            if (run == mine) {
                manager.cancel(1)
                keepAlive(context, false)
            }
        }
    }
}

// An vien va de lai thong bao thuong
fun showReceived(context: Context, name: String) {
    if (Build.VERSION.SDK_INT < 26) return
    val manager = context.getSystemService(NotificationManager::class.java)
    manager.cancel(1)
    manager.notify(2, Notification.Builder(context, "live").setSmallIcon(Icon.createWithBitmap(tick()))
        .setContentTitle("Đã nhận tệp").setContentText(name).setColor(Share.accent.toInt()).setAutoCancel(true).build())
}
