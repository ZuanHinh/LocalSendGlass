package com.kyant.backdrop.catalog

import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.cardemulation.HostApduService
import android.os.Bundle
import android.os.SystemClock

object NfcShare {
    @Volatile var items = listOf<Outgoing>()
    @Volatile var code = ""
    @Volatile var link = ""
    @Volatile var until = 0L
    // Chỉ chia sẻ trong 60 giây sau khi bấm nút
    val active get() = SystemClock.elapsedRealtime() < until
}

// Giả lập thẻ NFC Forum Type 4 chứa một link
class NfcService : HostApduService() {
    private val ok = byteArrayOf(0x90.toByte(), 0)
    private val fail = byteArrayOf(0x6A, 0x82.toByte())
    private var file = ByteArray(0)

    private fun hex(s: String) = s.chunked(2).map { it.toInt(16).toByte() }.toByteArray()

    override fun processCommandApdu(apdu: ByteArray, extras: Bundle?): ByteArray {
        if (apdu.size < 5) return fail
        val raw = apdu.joinToString("") { "%02X".format(it) }
        if (raw.startsWith("00A4040008F04C53474C415353")) return ok
        if (raw.startsWith("8001")) {
            val length = apdu[4].toInt() and 0xFF
            if (apdu.size < 5 + length) return fail
            val link = android.net.Uri.parse(String(apdu, 5, length))
            if (link.scheme != "lsglass") return fail
            openReceiver(link)
            return ok
        }
        if (!NfcShare.active) return fail
        val data = apdu.joinToString("") { "%02X".format(it) }
        return when {
            data.startsWith("00A4040007D2760000850101") -> ok
            data.startsWith("00A4000C02E103") -> { file = hex("000F2000FF00FF0406E104040000FF"); ok }
            data.startsWith("00A4000C02E104") -> {
                val msg = NdefMessage(arrayOf(NdefRecord.createUri(NfcShare.link), NdefRecord.createApplicationRecord(packageName))).toByteArray()
                file = byteArrayOf((msg.size shr 8).toByte(), msg.size.toByte()) + msg
                ok
            }
            data.startsWith("00B0") -> {
                val from = ((apdu[2].toInt() and 0xFF) shl 8) or (apdu[3].toInt() and 0xFF)
                val len = (apdu[4].toInt() and 0xFF).let { if (it == 0) 256 else it }
                if (from > file.size) fail else file.copyOfRange(from, minOf(from + len, file.size)) + ok
            }
            else -> fail
        }
    }

    private fun openReceiver(link: android.net.Uri) {
        val open = android.content.Intent(android.content.Intent.ACTION_VIEW, link, this, NfcOpenActivity::class.java)
            .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_NO_ANIMATION)
        // Mo thang duoc khi co quyen ve tren ung dung khac; khong co thi bam vao thong bao
        runCatching { startActivity(open) }
        if (!android.provider.Settings.canDrawOverlays(this) && android.os.Build.VERSION.SDK_INT >= 26) {
            val manager = getSystemService(android.app.NotificationManager::class.java)
            manager.createNotificationChannel(android.app.NotificationChannel("tap", "Chạm NFC",
                android.app.NotificationManager.IMPORTANCE_HIGH))
            manager.notify(6, android.app.Notification.Builder(this, "tap")
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle("Có máy muốn gửi tệp").setContentText("Bấm để nhận").setAutoCancel(true)
                .setContentIntent(android.app.PendingIntent.getActivity(this, 6, open,
                    android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE))
                .build())
        }
    }

    override fun onDeactivated(reason: Int) = Unit
}
