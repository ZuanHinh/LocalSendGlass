package com.kyant.backdrop.catalog

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle

// Cac truong "live window" cua HarmonyOS 4; may khac chi thay thong bao thuong
fun showLive(context: Context, title: String, text: String, progress: Int) {
    if (Build.VERSION.SDK_INT < 26) return
    val manager = context.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(NotificationChannel("live", "Tiến trình", NotificationManager.IMPORTANCE_HIGH))
    val icon = Icon.createWithResource(context, android.R.drawable.stat_sys_download)
    val color = Share.liveColors[Share.liveColor.toInt().coerceIn(0, Share.liveColors.lastIndex)].toInt()
    val capsule = Bundle().apply {
        putInt("notification.live.capsuleStatus", 1)
        putInt("notification.live.capsuleType", 1)
        putParcelable("notification.live.capsuleIcon", icon)
        putInt("notification.live.capsuleBgColor", color)
        putString("notification.live.capsuleTitle", "$progress%")
        putString("notification.live.capsuleContent", title)
    }
    val feature = Bundle().apply {
        putInt("notification.live.feature.indicatorType", 1)
        putInt("notification.live.feature.progress", progress)
        putInt("notification.live.feature.progressColor", color)
    }
    val live = Bundle().apply {
        putInt("notification.live.operation", 0)
        putString("notification.live.event", "DELIVERY")
        putInt("notification.live.type", 3)
        putCharSequence("notification.live.titleOverlay", title)
        putBundle("notification.live.capsule", capsule)
        putBundle("notification.live.feature", feature)
    }
    val notification = Notification.Builder(context, "live")
        .setSmallIcon(icon).setContentTitle(title).setContentText(text)
        .setProgress(100, progress, false).setOngoing(false).addExtras(live).build()
    manager.notify(1, notification)
}
