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
        if (!NfcShare.active || apdu.size < 5) return fail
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

    override fun onDeactivated(reason: Int) = Unit
}
