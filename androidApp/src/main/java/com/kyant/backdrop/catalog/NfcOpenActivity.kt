package com.kyant.backdrop.catalog

import android.content.Intent
import android.net.Uri
import android.nfc.NdefMessage
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.os.Bundle
import androidx.activity.compose.setContent

// The nho nhan tep tren nen trong suot, khong mo giao dien chinh
class NfcOpenActivity : BaseActivity() {
    private val net by lazy { LocalSend(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val link = find()
        if (link?.scheme != "lsglass") return finish()
        load()
        Share.preview = null
        Share.received = null
        Share.progress = 0f
        Share.done = false
        Share.lastUri = ""
        Share.status = ""
        net.start()
        setContent { TapEffect { ReceiveCard({ open() }, { finish() }) } }
        net.pull(link)
    }

    override fun onDestroy() {
        super.onDestroy()
        net.stop()
    }

    private fun open() {
        val uri = Uri.parse(Share.lastUri)
        runCatching {
            startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri, contentResolver.getType(uri))
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
        }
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
