package com.kyant.backdrop.catalog

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.nfc.NdefMessage
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.os.Bundle
import android.widget.Toast

class NfcOpenActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val link = find()
        if (link?.scheme == "lsglass") {
            Toast.makeText(this, "NFC: đang mở để nhận tệp", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, MainActivity::class.java).setData(link)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP))
        } else Toast.makeText(this, "NFC: không đọc được dữ liệu (${intent.action})", Toast.LENGTH_LONG).show()
        finish()
    }

    @Suppress("DEPRECATION")
    private fun find(): Uri? {
        intent.data?.let { return it }
        val message = intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES)?.firstOrNull() as? NdefMessage
            ?: intent.getParcelableExtra<Tag>(NfcAdapter.EXTRA_TAG)?.let { Ndef.get(it)?.cachedNdefMessage }
        return message?.records?.firstOrNull()?.toUri()
    }
}
