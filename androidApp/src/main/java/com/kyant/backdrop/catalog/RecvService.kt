package com.kyant.backdrop.catalog

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings

// Giu cong nhan khi app khong mo, co nguoi gui thi bat the pop-up
class RecvService : Service() {
    private val net by lazy { LocalSend(applicationContext) }
    private val handler = Handler(Looper.getMainLooper())
    private var listening = false
    private var shown = false

    private val tick = object : Runnable {
        override fun run() {
            sync()
            if ((Share.ask != null || Share.message != null) && !shown && holders == 0) {
                shown = true
                startActivity(Intent(this@RecvService, NfcOpenActivity::class.java)
                    .putExtra("incoming", true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            if (Share.ask == null && Share.message == null) shown = false
            handler.postDelayed(this, 500)
        }
    }

    fun sync() {
        if (holders == 0) {
            // Cong con ban (dang truyen do) thi lan sau thu lai
            if (!net.running()) net.start()
            listening = true
        } else if (listening) {
            net.stop()
            listening = false
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        current = this
        val prefs = getSharedPreferences("glass", MODE_PRIVATE)
        Share.alias = prefs.getString("alias", null) ?: Build.MODEL
        Share.quickSave = prefs.getBoolean("quickSave", false)
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel("recv", "Nhận tệp dưới nền", NotificationManager.IMPORTANCE_MIN))
            startForeground(5, Notification.Builder(this, "recv")
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle("Đang chờ nhận tệp").build())
        }
        handler.post(tick)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        if (listening) net.stop()
        current = null
        super.onDestroy()
    }

    companion object {
        private var current: RecvService? = null
        private var holders = 0

        // Man hinh cua app dang tu mo cong thi dich vu nhuong
        fun hold() { holders++; current?.sync() }
        fun release() { if (holders > 0) holders--; current?.sync() }

        fun enabled(context: Context) = Settings.canDrawOverlays(context) &&
            context.getSharedPreferences("glass", Context.MODE_PRIVATE).getBoolean("bgReceive", false)

        fun apply(context: Context) {
            val intent = Intent(context, RecvService::class.java)
            runCatching {
                if (!enabled(context)) context.stopService(intent)
                else if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(intent)
                else context.startService(intent)
            }
        }
    }
}
