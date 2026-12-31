package com.kyant.backdrop.catalog

import android.app.AlertDialog
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.graphics.asImageBitmap
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import android.provider.OpenableColumns
import android.widget.EditText
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import java.io.File

class Picker(private val a: ComponentActivity) {
    var items = listOf<Outgoing>()
        private set

    private fun set(list: List<Outgoing>) { items = list; Share.picked = list.size; Share.nfc() }

    fun clear() = set(emptyList())

    private val files = a.registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) set(uris.mapNotNull(::fromUri))
    }
    private val folder = a.registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { tree ->
        if (tree != null) set(walk(tree, DocumentsContract.getTreeDocumentId(tree), ""))
    }

    private val photos = a.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        val data = r.data ?: return@registerForActivityResult
        val uris = data.clipData?.let { c -> List(c.itemCount) { c.getItemAt(it).uri } } ?: listOfNotNull(data.data)
        if (uris.isNotEmpty()) set(uris.mapNotNull(::fromUri))
    }

    // Mo Google Photos; may khong co thi dung trinh chon cua he thong
    private val permission = a.registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { load() }

    private fun openGallery() {
        Gallery.chosen.clear()
        Gallery.open = true
        Gallery.hasPhotos = a.packageManager.getLaunchIntentForPackage("com.google.android.apps.photos") != null
        Gallery.photos = { pickMedia() }
        Gallery.done = { list -> set(list.mapNotNull { fromUri(Uri.parse(it)) }) }
        Gallery.thumb = { thumbnail(Uri.parse(it)) }
        val wanted = if (android.os.Build.VERSION.SDK_INT >= 33) arrayOf("android.permission.READ_MEDIA_IMAGES",
            "android.permission.READ_MEDIA_VIDEO") else arrayOf("android.permission.READ_EXTERNAL_STORAGE")
        if (wanted.all { a.checkSelfPermission(it) == android.content.pm.PackageManager.PERMISSION_GRANTED }) load()
        else permission.launch(if (android.os.Build.VERSION.SDK_INT >= 34)
            wanted + "android.permission.READ_MEDIA_VISUAL_USER_SELECTED" else wanted)
    }

    private fun load() {
        Gallery.loading = true
        kotlin.concurrent.thread {
            val base = android.provider.MediaStore.Files.getContentUri("external")
            val list = mutableListOf<Media>()
            runCatching {
                a.contentResolver.query(base, arrayOf("_id", "media_type"), "media_type IN (1, 3)", null, "date_added DESC")?.use {
                    while (it.moveToNext() && list.size < 3000) {
                        val video = it.getInt(1) == 3
                        val root = if (video) android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                            else android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                        list.add(Media(android.content.ContentUris.withAppendedId(root, it.getLong(0)).toString(), video))
                    }
                }
            }
            a.runOnUiThread { Gallery.items = list; Gallery.loading = false }
        }
    }

    private fun thumbnail(uri: Uri) = runCatching {
        val bitmap = if (android.os.Build.VERSION.SDK_INT >= 29) a.contentResolver.loadThumbnail(uri, android.util.Size(320, 320), null)
            else picture(320) { a.contentResolver.openInputStream(uri)!! }
        bitmap?.asImageBitmap()
    }.getOrNull()

    private fun pickMedia() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).setType("*/*")
            .setPackage("com.google.android.apps.photos")
            .putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/*", "video/*"))
            .putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        runCatching { photos.launch(intent) }.onFailure {
            Share.status = "Không mở được Google Photos"
            files.launch(arrayOf("image/*", "video/*"))
        }
    }

    private fun fromUri(uri: Uri) = a.contentResolver.query(uri, null, null, null, null)?.use {
        it.moveToFirst()
        Outgoing(it.getString(it.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME)),
            it.getLong(it.getColumnIndexOrThrow(OpenableColumns.SIZE)),
            a.contentResolver.getType(uri) ?: "application/octet-stream") { a.contentResolver.openInputStream(uri)!! }
    }

    private fun walk(tree: Uri, id: String, path: String): List<Outgoing> {
        val dir = DocumentsContract.buildDocumentUriUsingTree(tree, id)
        val name = a.contentResolver.query(dir, arrayOf(Document.COLUMN_DISPLAY_NAME), null, null, null)
            ?.use { it.moveToFirst(); it.getString(0) } ?: "folder"
        val out = mutableListOf<Outgoing>()
        a.contentResolver.query(DocumentsContract.buildChildDocumentsUriUsingTree(tree, id),
            arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_MIME_TYPE), null, null, null)?.use {
            while (it.moveToNext()) {
                val child = it.getString(0)
                if (it.getString(1) == Document.MIME_TYPE_DIR) out += walk(tree, child, "$path$name/")
                else fromUri(DocumentsContract.buildDocumentUriUsingTree(tree, child))
                    ?.let { f -> out += Outgoing("$path$name/${f.name}", f.size, f.type, f.open) }
            }
        }
        return out
    }

    private fun text(value: String) {
        if (value.isEmpty()) return
        val bytes = value.toByteArray()
        set(listOf(Outgoing("tin-nhan.txt", bytes.size.toLong(), "text/plain") { bytes.inputStream() }.apply { message = value }))
    }

    fun pick(kind: Int) {
        when (kind) {
            0 -> files.launch(arrayOf("*/*"))
            1 -> openGallery()
            2 -> {
                val clip = (a.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).primaryClip?.getItemAt(0)
                val value = clip?.coerceToText(a)?.toString().orEmpty()
                if (value.isEmpty()) Share.status = "Bộ nhớ tạm trống" else text(value)
            }
            3 -> {
                val input = EditText(a)
                AlertDialog.Builder(a).setTitle("Văn bản").setView(input)
                    .setPositiveButton("Xong") { _, _ -> text(input.text.toString()) }.setNegativeButton("Hủy", null).show()
            }
            4 -> folder.launch(null)
            else -> {
                val pm = a.packageManager
                val apps = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
                    .map { it.loadLabel(pm).toString() to File(it.activityInfo.applicationInfo.sourceDir) }
                    .sortedBy { it.first.lowercase() }
                AlertDialog.Builder(a).setTitle("Ứng dụng")
                    .setItems(apps.map { it.first }.toTypedArray()) { _, i ->
                        val (label, apk) = apps[i]
                        set(listOf(Outgoing("$label.apk", apk.length(), "application/vnd.android.package-archive") { apk.inputStream() }))
                    }.show()
            }
        }
    }
}
