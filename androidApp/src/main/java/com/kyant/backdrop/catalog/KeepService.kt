package com.kyant.backdrop.catalog

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.PowerManager

// Giu app thuc trong luc truyen tep khi nguoi dung thoat ra
class KeepService : Service() {
    private var lock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel("live", "Tiến trình", NotificationManager.IMPORTANCE_HIGH))
            startForeground(1, Live.last ?: Notification.Builder(this, "live")
                .setSmallIcon(android.R.drawable.stat_sys_download).setOnlyAlertOnce(true)
                .setContentTitle("Đang chuẩn bị truyền tệp").build())
        }
        if (lock == null) lock = (getSystemService(Context.POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "lsglass:transfer").apply { acquire(10 * 60 * 1000L) }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        lock?.let { if (it.isHeld) it.release() }
        super.onDestroy()
    }
}

fun keepAlive(context: Context, on: Boolean) {
    val intent = Intent(context, KeepService::class.java)
    runCatching {
        if (!on) context.stopService(intent)
        else if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(intent)
        else context.startService(intent)
    }
}
