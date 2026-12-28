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
    if (Share.inApp) {
        context.getSystemService(NotificationManager::class.java).run { cancel(1); cancel(4) }
        return
    }
    val manager = context.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(NotificationChannel("live", "Tiến trình", NotificationManager.IMPORTANCE_HIGH))
    if (!Build.MANUFACTURER.equals("HUAWEI", true)) {
        showStandard(context, manager, progress, sending, done, angle)
        return
    }
    val icon = Icon.createWithBitmap(if (done) tick() else spinning(context, angle))
    val color = Share.accent.toInt()
    val short = if (done) "Xong" else "$progress% ${if (sending) "↑" else "↓"}"
    val capsule = Bundle().apply {
        putInt("notification.live.capsuleStatus", 1)
        putInt("notification.live.capsuleType", 1)
        putParcelable("notification.live.capsuleIcon", icon)
        putInt("notification.live.capsuleBgColor", color)
        putString("notification.live.capsuleTitle", short)
        putString("notification.live.capsuleContent", Live.heading(sending, done))
    }
    val feature = Bundle().apply {
        putInt("notification.live.feature.indicatorType", 1)
        putInt("notification.live.feature.progress", progress)
        putInt("notification.live.feature.progressColor", color)
    }
    val live = Bundle().apply {
        putInt("notification.live.operation", if (first) 0 else 1)
        putString("notification.live.event", "DELIVERY")
        putInt("notification.live.type", 1)
        putCharSequence("notification.live.titleOverlay", Live.heading(sending, done))
        putBundle("notification.live.capsule", capsule)
    }
    val notification = Notification.Builder(context, "live")
        .setSmallIcon(icon).setContentTitle(Live.heading(sending, done)).setContentText(android.text.SpannableStringBuilder(textBar(progress, color))
            .append(if (Live.peer.isEmpty()) "" else " · " + Live.peer)).setColor(color)
        .setOnlyAlertOnce(true).addExtras(live)
        .apply {
            Live.thumb?.let { setLargeIcon(it) }
            if (!done) addAction(Notification.Action.Builder(Icon.createWithBitmap(closeIcon(context)), android.text.Html.fromHtml("<span>Hủy</span>"),
                android.app.PendingIntent.getBroadcast(context, 1,
                    android.content.Intent(context, CancelReceiver::class.java),
                    android.app.PendingIntent.FLAG_IMMUTABLE)).build())
        }
        .build()
    manager.notify(1, notification)
    Live.last = notification
}

// Cap nhat vien theo Share.progress cho den khi truyen xong hoac dung
object Live {
    @Volatile private var run = 0
    @Volatile var cancelled = false
    var last: Notification? = null
    var count = 1
    val kinds = mutableSetOf<String>()

    fun addKind(file: String) {
        kinds.add(if (isImage(file)) "ảnh" else if (isVideo(file)) "video" else "tệp")
    }

    // Vi du: Đang nhận 3 ảnh · 12,4 MB
    fun heading(sending: Boolean, done: Boolean): String {
        val verb = (if (done) "Đã " else "Đang ") + (if (sending) "gửi " else "nhận ")
        val number = if (count > 1) "$count " else ""
        val size = if (total <= 0) "" else if (total < 1048576) " · ${maxOf(1L, total / 1024)} KB"
            else " · %.1f MB".format(total / 1048576f)
        return verb + number + (kinds.singleOrNull() ?: "tệp") + size
    }
    var name = ""
    var peer = ""
    var total = 0L
    var thumb: Bitmap? = null
    @Volatile var busy = false

    fun start(context: Context, name: String, sending: Boolean) {
        this.name = name
        cancelled = false
        val mine = ++run
        busy = true
        if (!Share.inApp) keepAlive(context, true)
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
                Thread.sleep(500)
            }
        }
    }

    fun finish(context: Context, ok: Boolean, sending: Boolean) {
        run++
        busy = false
        val manager = context.getSystemService(NotificationManager::class.java)
        kotlin.concurrent.thread {
            Thread.sleep(600)
            if (!ok) {
                keepAlive(context, false)
                return@thread manager.run { cancel(1); cancel(4) }
            }
            val mine = run
            showLive(context, if (sending) "Đã gửi" else "Đã nhận", "Hoàn tất", 100, sending, done = true, first = false)
            Thread.sleep(4000)
            // Giu lai the Hoan tat co nut Mo
            if (run == mine) keepCard(context, sending)
            if (run == mine) {
                manager.cancel(1)
                keepAlive(context, false)
            }
        }
    }
}

// An vien va de lai thong bao thuong
fun showReceived(context: Context, name: String) {
    if (Share.inApp) return
    if (Build.VERSION.SDK_INT < 26) return
    val manager = context.getSystemService(NotificationManager::class.java)
    manager.cancel(1)
    manager.cancel(4)
    manager.notify(2, Notification.Builder(context, "live").setSmallIcon(Icon.createWithBitmap(tick()))
        .setContentTitle("Đã nhận tệp").setContentText(name).setColor(Share.accent.toInt()).setAutoCancel(true).build())
}

private fun rounded(source: Bitmap?, context: Context): Bitmap {
    val out = Bitmap.createBitmap(144, 144, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Share.accent.toInt() }
    val box = android.graphics.RectF(0f, 0f, 144f, 144f)
    canvas.drawRoundRect(box, 36f, 36f, paint)
    if (source != null) {
        paint.xfermode = android.graphics.PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        val side = minOf(source.width, source.height)
        val from = android.graphics.Rect((source.width - side) / 2, (source.height - side) / 2,
            (source.width + side) / 2, (source.height + side) / 2)
        canvas.drawBitmap(source, from, box, paint)
    } else canvas.drawBitmap(spinning(context, 0f), null, android.graphics.RectF(28f, 28f, 116f, 116f), null)
    return out
}

private fun bar(progress: Int): Bitmap {
    val out = Bitmap.createBitmap(600, 14, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x55888888 }
    canvas.drawRoundRect(0f, 0f, 600f, 14f, 7f, 7f, paint)
    paint.color = Share.accent.toInt()
    if (progress > 0) canvas.drawRoundRect(0f, 0f, maxOf(14f, progress * 6f), 14f, 7f, 7f, paint)
    return out
}

private fun button(done: Boolean): Bitmap {
    val out = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (done) Share.accent.toInt() else 0x44888888 }
    canvas.drawCircle(60f, 60f, 60f, paint)
    paint.color = if (done) -1 else 0xFF8E8E93.toInt()
    paint.strokeWidth = 10f
    paint.strokeCap = Paint.Cap.ROUND
    if (done) { // mui ten mo tep
        canvas.drawLine(44f, 76f, 76f, 44f, paint)
        canvas.drawLine(52f, 44f, 76f, 44f, paint)
        canvas.drawLine(76f, 44f, 76f, 68f, paint)
    } else {
        canvas.drawLine(44f, 44f, 76f, 76f, paint)
        canvas.drawLine(76f, 44f, 44f, 76f, paint)
    }
    return out
}

private fun card(context: Context, builder: Notification.Builder, name: String, progress: Int, sending: Boolean, done: Boolean) {
    fun mb(v: Long) = "%.1f".format(v / 1048576f)
    val who = if (Live.peer.isEmpty()) "" else (if (sending) "Đến " else "Từ ") + Live.peer + " · "
    val amount = if (Live.total <= 0) "$progress%" else if (done) "${mb(Live.total)} MB"
        else "$progress% · ${mb(Live.total * progress / 100)}/${mb(Live.total)} MB"
    val flags = android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
    val action = if (!done) android.app.PendingIntent.getBroadcast(context, 1,
            android.content.Intent(context, CancelReceiver::class.java), flags)
        else if (!sending && Share.lastUri.isNotEmpty()) {
            val uri = android.net.Uri.parse(Share.lastUri)
            android.app.PendingIntent.getActivity(context, 2, android.content.Intent(android.content.Intent.ACTION_VIEW)
                .setDataAndType(uri, context.contentResolver.getType(uri))
                .addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION), flags)
        } else null
    fun view(big: Boolean) = android.widget.RemoteViews(context.packageName, R.layout.transfer_card).apply {
        setImageViewBitmap(R.id.thumb, rounded(Live.thumb, context))
        setTextViewText(R.id.name, name)
        setTextViewText(R.id.sub, who + amount)
        setImageViewBitmap(R.id.bar, bar(progress))
        setViewVisibility(R.id.bar, if (big && !done) android.view.View.VISIBLE else android.view.View.GONE)
        setImageViewBitmap(R.id.button, button(done))
        setViewVisibility(R.id.button, if (action != null) android.view.View.VISIBLE else android.view.View.GONE)
        if (action != null) setOnClickPendingIntent(R.id.button, action)
    }
    builder.setCustomContentView(view(false)).setCustomBigContentView(view(true))
    if (Build.VERSION.SDK_INT >= 31) builder.setStyle(Notification.DecoratedCustomViewStyle())
}

private fun keepCard(context: Context, sending: Boolean) {
    if (Share.inApp) return
    val manager = context.getSystemService(NotificationManager::class.java)
    val builder = Notification.Builder(context, "live").setSmallIcon(Icon.createWithBitmap(tick()))
        .setOnlyAlertOnce(true).setAutoCancel(true)
    card(context, builder, Live.name, 100, sending, true)
    manager.cancel(4)
    manager.notify(2, builder.build())
}

class CancelReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(context: Context, intent: android.content.Intent) {
        Live.cancelled = true
    }
}

private fun closeIcon(context: Context): Bitmap {
    val dark = context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK ==
        android.content.res.Configuration.UI_MODE_NIGHT_YES
    val out = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (dark) 0x26FFFFFF else 0x14000000 }
    canvas.drawCircle(48f, 48f, 46f, paint)
    paint.color = if (dark) 0xE6FFFFFF.toInt() else 0xE6000000.toInt()
    paint.strokeWidth = 6f
    paint.strokeCap = Paint.Cap.ROUND
    canvas.drawLine(34f, 34f, 62f, 62f, paint)
    canvas.drawLine(62f, 34f, 34f, 62f, paint)
    return out
}

private fun textBar(progress: Int, color: Int): CharSequence {
    val cells = 10
    val filled = (progress * cells / 100).coerceIn(0, cells)
    val text = android.text.SpannableString("━".repeat(cells) + "  " + progress + "%")
    text.setSpan(android.text.style.ForegroundColorSpan(color), 0, filled, 0)
    text.setSpan(android.text.style.ForegroundColorSpan(0xFFD1D1D6.toInt()), filled, cells, 0)
    return text
}

private fun showStandard(context: Context, manager: NotificationManager, progress: Int, sending: Boolean, done: Boolean, angle: Float) {
    // Mau theo bang mau he thong (Android 12+), may cu dung mau cua app
    val color = if (Build.VERSION.SDK_INT >= 31) context.getColor(android.R.color.system_accent1_600) else Share.accent.toInt()
    val builder = Notification.Builder(context, "live")
        .setSmallIcon(Icon.createWithBitmap(if (done) tick() else spinning(context, angle)))
        .setContentTitle(android.text.SpannableString(Live.heading(sending, done)).apply { setSpan(android.text.style.StyleSpan(android.graphics.Typeface.BOLD), 0, length, 0) })
        .setContentText(if (Live.peer.isEmpty()) "$progress%" else "$progress% · ${Live.peer}")
        .setColor(color).setOnlyAlertOnce(true).setOngoing(!done)
    Live.thumb?.let { builder.setLargeIcon(it) }
    if (!done) builder.addAction(Notification.Action.Builder(null as Icon?, android.text.Html.fromHtml("<span>Hủy</span>"),
        android.app.PendingIntent.getBroadcast(context, 1, android.content.Intent(context, CancelReceiver::class.java),
            android.app.PendingIntent.FLAG_IMMUTABLE)).build())
    if (Build.VERSION.SDK_INT >= 36) {
        builder.setStyle(Notification.ProgressStyle()
            .setStyledByProgress(false)
            .setProgressSegments(listOf(progress to color, (100 - progress) to (if (Build.VERSION.SDK_INT < 31) 0xFFC7C7CC.toInt() else context.getColor(if ((context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES) android.R.color.system_accent2_700 else android.R.color.system_accent2_100)))
                .filter { it.first > 0 }
                .map { Notification.ProgressStyle.Segment(it.first).setColor(it.second) })
            .setProgress(progress))
        builder.setShortCriticalText(if (done) "Xong" else "$progress%" + (if (sending) "↑" else "↓"))
        builder.extras.putBoolean("android.requestPromotedOngoing", !done)
    } else if (!done) builder.setProgress(100, progress, false)
    val notification = builder.build()
    manager.notify(1, notification)
    Live.last = notification
}
