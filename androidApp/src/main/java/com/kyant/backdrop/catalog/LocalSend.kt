package com.kyant.backdrop.catalog

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.util.Date
import javax.security.auth.x500.X500Principal
import org.json.JSONObject
import java.io.*
import java.net.*
import java.security.MessageDigest
import java.security.cert.X509Certificate
import java.util.UUID
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import javax.net.ssl.*
import kotlin.concurrent.thread

private const val PORT = 53317
private const val API = "/api/localsend/v2/"

class LocalSend(private val context: Context) {
    // Khóa và chứng chỉ riêng của máy, dùng khi máy nhận đòi chứng chỉ phía gửi
    private val keys = KeyStore.getInstance("AndroidKeyStore").apply {
        load(null)
        if (!containsAlias("localsend")) KeyPairGenerator.getInstance("RSA", "AndroidKeyStore").apply {
            initialize(KeyGenParameterSpec.Builder("localsend",
                KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_DECRYPT)
                .setKeySize(2048)
                .setDigests(KeyProperties.DIGEST_NONE, KeyProperties.DIGEST_SHA256, KeyProperties.DIGEST_SHA384, KeyProperties.DIGEST_SHA512)
                .setSignaturePaddings(KeyProperties.SIGNATURE_PADDING_RSA_PKCS1, KeyProperties.SIGNATURE_PADDING_RSA_PSS)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE, KeyProperties.ENCRYPTION_PADDING_RSA_PKCS1)
                .setRandomizedEncryptionRequired(false)
                .setCertificateSubject(X500Principal("CN=LocalSend User"))
                .setCertificateNotAfter(Date(System.currentTimeMillis() + 3650L * 86400000))
                .build())
        }.generateKeyPair()
    }
    private val me = MessageDigest.getInstance("SHA-256").digest(keys.getCertificate("localsend").encoded)
        .joinToString("") { "%02X".format(it) }
    private val group = InetAddress.getByName("224.0.0.167")
    private var server: ServerSocket? = null
    private var total = 0L
    private var lastByte = 0L
    private var sender = ""
    private var got = 0L
    private var left = 0
    private var udp: MulticastSocket? = null
    private val lock = (context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager).createMulticastLock("ls")
    private var session = ""
    private val files = HashMap<String, Pair<String, String>>() // id -> token, name

    private fun info() = JSONObject().put("alias", Share.alias).put("version", "2.1")
        .put("deviceModel", Build.MODEL).put("deviceType", "mobile").put("fingerprint", me)
        .put("port", PORT).put("protocol", "https").put("download", false)

    fun start() = guard {
        if (server?.isClosed == false) return@guard
        lock.acquire()
        val tls = SSLContext.getInstance("TLS").apply {
            init(KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm()).apply { init(keys, null) }.keyManagers, null, null)
        }
        val s = tls.serverSocketFactory.createServerSocket(PORT).also { server = it }
        thread { while (!s.isClosed) guard { val c = s.accept(); thread { guard { c.use(::serve) } } } }
        val u = MulticastSocket(PORT).also { u0 -> udp = u0; for (n in interfaces()) guard { u0.joinGroup(InetSocketAddress(group, PORT), n) } }
        thread {
            val buf = ByteArray(8192)
            while (!u.isClosed) guard {
                val p = DatagramPacket(buf, buf.size)
                u.receive(p)
                val j = JSONObject(String(p.data, 0, p.length))
                val peer = add(j, p.address.hostAddress!!)
                if (peer != null && j.optBoolean("announce")) guard { post(peer, "register", info()) }
            }
        }
        scan()
    }

    fun running() = server?.isClosed == false

    fun stop() {
        server?.close(); udp?.close()
        if (lock.isHeld) lock.release()
    }

    fun scan() { thread { guard {
        val b = info().put("announce", true).put("announcement", true).toString().toByteArray()
        val u = udp ?: return@guard
        val nets = interfaces()
        Share.tags = nets.flatMap { it.inetAddresses.toList() }.filterIsInstance<Inet4Address>()
            .joinToString { "#" + it.hostAddress!!.substringAfterLast('.') }
        if (nets.isEmpty()) Share.status = "Chưa kết nối Wi-Fi"
        for (n in nets) guard {
            u.networkInterface = n
            u.send(DatagramPacket(b, b.size, group, PORT))
        }
    } } }

    // Wi-Fi và điểm phát sóng, bỏ qua mạng di động và VPN
    private fun interfaces() = NetworkInterface.getNetworkInterfaces().toList().filter { n ->
        n.isUp && (n.name.startsWith("wlan") || n.name.startsWith("ap") || n.name.startsWith("swlan") || n.name.startsWith("eth")) &&
            n.inetAddresses.toList().any { it is Inet4Address }
    }

    private fun guard(block: () -> Unit) {
        try { block() } catch (e: Exception) {
            if (e !is SocketException) Share.status = explain(e)
        }
    }

    private fun add(j: JSONObject, ip: String): Peer? {
        val id = j.optString("fingerprint")
        if (id.isEmpty() || id == me) return null
        return Peer(j.optString("alias", ip), ip, j.optInt("port", PORT), j.optString("protocol") == "https", id)
            .also { Share.peers[id] = it }
    }

    private fun InputStream.line(): String {
        val out = ByteArrayOutputStream()
        while (true) { val c = read(); if (c < 0 || c == '\n'.code) break; if (c != '\r'.code) out.write(c) }
        return out.toString("UTF-8")
    }

    private fun InputStream.copy(out: OutputStream, size: Long) {
        val buf = ByteArray(65536)
        var left = size
        while (left > 0) {
            val n = read(buf, 0, minOf(left, buf.size.toLong()).toInt())
            if (n < 0) throw IOException("mất kết nối")
            out.write(buf, 0, n); left -= n
        }
    }

    private fun serve(c: Socket) {
        val input = BufferedInputStream(c.getInputStream())
        val target = input.line().split(" ").getOrElse(1) { return }
        val headers = HashMap<String, String>()
        while (true) { val l = input.line(); if (l.isEmpty()) break; headers[l.substringBefore(':').lowercase()] = l.substringAfter(':').trim() }
        fun body(out: OutputStream) {
            if (headers["transfer-encoding"] == "chunked") while (true) {
                val n = input.line().substringBefore(';').trim().toLong(16)
                if (n == 0L) break
                input.copy(out, n); input.line()
            } else input.copy(out, headers["content-length"]?.toLong() ?: 0)
        }
        fun json() = ByteArrayOutputStream().also { body(it) }.toString("UTF-8")
        fun reply(code: Int, text: String = "{}") {
            val b = text.toByteArray()
            c.getOutputStream().apply {
                write("HTTP/1.1 $code OK\r\nContent-Type: application/json\r\nContent-Length: ${b.size}\r\nConnection: close\r\n\r\n".toByteArray())
                write(b); flush()
            }
        }
        val ip = c.inetAddress.hostAddress!!
        val q = Uri.parse(target)
        when (q.path?.removePrefix(API)) {
            "register" -> { add(JSONObject(json()), ip); reply(200, info().toString()) }
            "info" -> reply(200, info().toString())
            "pull" -> {
                val j = JSONObject(json())
                if (!NfcShare.active || (Share.nfcCode && q.getQueryParameter("code") != NfcShare.code)) return reply(403)
                val peer = add(j, ip) ?: return reply(400)
                Share.tap(peer.alias)
                reply(200)
                send(peer, NfcShare.items)
            }
            "prepare-upload" -> {
                val j = JSONObject(json())
                val list = j.getJSONObject("files")
                if (Share.ask != null || (left > 0 && System.currentTimeMillis() - lastByte < 30000)) return reply(409)
                val from = j.getJSONObject("info").optString("alias", ip)
                sender = from
                Share.from = from
                Share.message = null
                val all = list.keys().asSequence().map { list.getJSONObject(it) }.toList()
                val text = all.singleOrNull()?.takeIf { it.optString("fileType").startsWith("text") }?.optString("preview").orEmpty()
                if (text.isNotEmpty()) {
                    Share.cardOpen = false
                    Share.message = text.take(20000)
                    record("R", text.take(60), text.toByteArray().size.toLong(), from, null)
                    return reply(204, "")
                }
                Share.fileCount = all.size
                Share.fileLabel = all.firstOrNull()?.optString("fileName").orEmpty()
                Share.fileSize = all.sumOf { it.optLong("size") }
                Share.lastUri = ""
                Share.cardOpen = Share.quickSave
                total = 0; got = 0; left = list.length()
                Live.count = list.length(); Live.kinds.clear()
                Share.progress = 0f; Share.done = false; Share.isVideo = false; Share.received = null; Share.preview = null
                for (id in list.keys()) list.getJSONObject(id).let { f ->
                    total += f.optLong("size")
                    Live.addKind(f.optString("fileName"))
                    if (Share.preview == null && f.optString("fileType").startsWith("video")) Share.isVideo = true
                    if (Share.preview == null) f.optString("preview").takeIf { it.length in 1..20000 }?.let { Share.preview = fromBase64(it) }
                }
                if (!Share.quickSave) {
                    if (Share.ask != null) return reply(409)
                    val answers = LinkedBlockingQueue<Boolean>()
                    Share.answer = { answers.offer(it) }
                    val types = list.keys().asSequence().map { list.getJSONObject(it).let { f ->
                        val name = f.optString("fileName").lowercase()
                        when {
                            f.optString("fileType").startsWith("video") || Regex(".*\\.(mp4|mov|mkv|webm|3gp)$").matches(name) -> "video"
                            f.optString("fileType").startsWith("image") -> "ảnh"
                            else -> "tệp"
                        }
                    } }.toSet()
                    Share.ask = "$from muốn gửi ${list.length()} ${types.singleOrNull() ?: "tệp"}"
                    val ok = answers.poll(60, TimeUnit.SECONDS)
                    Share.ask = null
                    if (ok != true) { left = 0; return reply(403) }
                }
                session = UUID.randomUUID().toString()
                lastByte = System.currentTimeMillis()
                files.clear()
                val tokens = JSONObject()
                for (id in list.keys()) {
                    val token = UUID.randomUUID().toString()
                    files[id] = token to File(list.getJSONObject(id).getString("fileName")).name
                    tokens.put(id, token)
                }
                reply(200, JSONObject().put("sessionId", session).put("files", tokens).toString())
            }
            "upload" -> {
                val f = files[q.getQueryParameter("fileId")]
                if (f == null || f.first != q.getQueryParameter("token") || session != q.getQueryParameter("sessionId")) return reply(403)
                Share.status = "Đang nhận ${f.second}"
                val before = got
                if (Share.progress == 0f) run { Live.peer = sender; Live.total = total; Live.thumb = Share.preview?.asAndroidBitmap(); Live.start(context, f.second, false) }
                try {
                save(f.second) { out ->
                    body(object : FilterOutputStream(out) {
                        override fun write(b: ByteArray, off: Int, len: Int) {
                            if (Live.cancelled) throw IOException("Đã hủy")
                            out.write(b, off, len)
                            got += len
                            lastByte = System.currentTimeMillis()
                            Share.progress = got.toFloat() / maxOf(total, 1L)
                        }
                    })
                }
                } catch (e: Exception) {
                    Live.finish(context, false, false)
                    left = 0
                    throw e
                }
                if (--left == 0) {
                    Live.finish(context, true, false)
                    Share.progress = 1f
                    Share.done = true
                    if (Share.lastUri.isNotEmpty()) picture(800) { context.contentResolver.openInputStream(Uri.parse(Share.lastUri))!! }
                        ?.let { Share.received = it.asImageBitmap() }
                }
                Share.status = "Đã nhận ${f.second}"
                val saved = Share.lastUri
                record("R", f.second, got - before, sender,
                    if (saved.isEmpty()) null else ({ context.contentResolver.openInputStream(Uri.parse(saved))!! }))
                reply(200)
            }
            "cancel" -> { files.clear(); left = 0; reply(200) }
            else -> reply(404)
        }
    }

    // Ghi lich su kem anh thu nho luu rieng trong app
    private fun record(kind: String, name: String, size: Long, peer: String, open: (() -> InputStream)?) {
        val time = System.currentTimeMillis()
        var path = ""
        if (open != null && (isImage(name) || isVideo(name))) runCatching {
            picture(96, open)?.let { bitmap ->
                val dir = File(context.filesDir, "history").apply { mkdirs() }
                val file = File(dir, "$time-${name.hashCode()}.jpg")
                file.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 80, it) }
                path = file.absolutePath
            }
        }
        fun clean(t: String) = t.replace('\t', ' ').replace('\n', ' ')
        Share.log(listOf(kind, clean(name), time, size, clean(peer), path).joinToString("\t"))
    }

    private fun save(name: String, write: (OutputStream) -> Unit) {
        if (Build.VERSION.SDK_INT < 29) {
            File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), name).outputStream().use(write)
            return
        }
        val v = ContentValues().apply { put(MediaStore.Downloads.DISPLAY_NAME, name) }
        val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v)!!
        Share.lastUri = uri.toString()
        try { context.contentResolver.openOutputStream(uri)!!.use(write) }
        catch (e: Exception) { context.contentResolver.delete(uri, null, null); throw e }
    }

    // Luon dua chung chi ra, khong phu thuoc danh sach CA ma may nhan goi y
    private val clientKey = object : X509ExtendedKeyManager() {
        override fun chooseClientAlias(types: Array<String>?, issuers: Array<java.security.Principal>?, socket: Socket?) = "localsend"
        override fun getClientAliases(type: String?, issuers: Array<java.security.Principal>?) = arrayOf("localsend")
        override fun chooseServerAlias(type: String?, issuers: Array<java.security.Principal>?, socket: Socket?): String? = null
        override fun getServerAliases(type: String?, issuers: Array<java.security.Principal>?): Array<String>? = null
        override fun getCertificateChain(alias: String?) = arrayOf(keys.getCertificate("localsend") as X509Certificate)
        override fun getPrivateKey(alias: String?) = keys.getKey("localsend", null) as java.security.PrivateKey
    }

    private fun open(p: Peer, path: String): HttpURLConnection {
        val c = URL("${if (p.https) "https" else "http"}://${p.ip}:${p.port}$API$path").openConnection() as HttpURLConnection
        if (c is HttpsURLConnection) {
            // Chỉ tin chứng chỉ có SHA-256 trùng fingerprint của thiết bị
            val trust = object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<X509Certificate>, type: String) = Unit
                override fun checkServerTrusted(chain: Array<X509Certificate>, type: String) {
                    val hash = MessageDigest.getInstance("SHA-256").digest(chain[0].encoded).joinToString("") { "%02x".format(it) }
                    if (!hash.equals(p.fingerprint, true)) throw java.security.cert.CertificateException("Sai chứng chỉ")
                }
                override fun getAcceptedIssuers() = arrayOf<X509Certificate>()
            }
            c.sslSocketFactory = SSLContext.getInstance("TLS").apply { init(arrayOf(clientKey), arrayOf(trust), null) }.socketFactory
            c.hostnameVerifier = HostnameVerifier { _, _ -> true }
        }
        c.requestMethod = "POST"
        c.doOutput = true
        c.connectTimeout = 5000
        return c
    }

    private fun post(p: Peer, path: String, j: JSONObject): Pair<Int, String> {
        val c = open(p, path)
        c.setRequestProperty("Content-Type", "application/json")
        c.outputStream.use { it.write(j.toString().toByteArray()) }
        val code = c.responseCode
        return code to if (code == 200) c.inputStream.bufferedReader().readText() else ""
    }

    fun send(p: Peer, items: List<Outgoing>) { thread { guard {
        if (items.isEmpty()) { Share.status = "Chưa chọn gì để gửi"; return@guard }
        val meta = JSONObject()
        items.forEachIndexed { i, f ->
            meta.put("$i", JSONObject().put("id", "$i").put("fileName", f.name).put("size", f.size).put("fileType", f.type).apply { (f.message ?: if (i == 0) thumbnail(f) else null)?.let { put("preview", it) } })
        }
        Share.status = "Chờ ${p.alias} đồng ý"
        val (code, text) = post(p, "prepare-upload", JSONObject().put("info", info()).put("files", meta))
        if (code == 204) {
            Share.status = "Đã gửi"
            record("S", items.first().message?.take(60) ?: items.first().name, items.first().size, p.alias, null)
            return@guard
        }
        if (code != 200) { Share.status = "Không gửi được: máy kia ${explain(code)}"; return@guard }
        val r = JSONObject(text)
        val tokens = r.getJSONObject("files")
        var sentBytes = 0L
        val allBytes = items.sumOf { it.size }.coerceAtLeast(1L)
        Share.progress = 0f
        Live.peer = p.alias; Live.total = allBytes; Live.count = items.size; Live.kinds.clear(); items.forEach { Live.addKind(it.name) }; Live.thumb = picture(96, items.first().open)
        Live.start(context, items.first().name, true)
        for (id in tokens.keys()) {
            val f = items[id.toInt()]
            Share.status = "Đang gửi ${f.name}"
            val c = open(p, "upload?sessionId=${r.getString("sessionId")}&fileId=$id&token=${tokens.getString(id)}")
            c.setFixedLengthStreamingMode(f.size)
            try {
                c.outputStream.use { out -> f.open().use { input ->
                    val buffer = ByteArray(65536)
                    while (true) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        if (Live.cancelled) throw IOException("Đã hủy")
                        out.write(buffer, 0, n)
                        sentBytes += n
                        Share.progress = sentBytes.toFloat() / allBytes
                    }
                } }
            } catch (e: Exception) {
                Live.finish(context, false, true)
                throw e
            }
            if (c.responseCode != 200) { Live.finish(context, false, true); throw IOException("mã ${c.responseCode}") }
            record("S", f.name.substringAfterLast('/'), f.size, p.alias, f.open)
        }
        Live.finish(context, true, true)
        Share.status = "Đã gửi xong"
    } } }

    fun share(items: List<Outgoing>) {
        val ip = interfaces().flatMap { it.inetAddresses.toList() }.filterIsInstance<Inet4Address>().firstOrNull()?.hostAddress
        if (ip == null) { Share.status = "Chưa kết nối Wi-Fi"; return }
        NfcShare.items = items
        NfcShare.code = UUID.randomUUID().toString()
        NfcShare.link = "lsglass://share?ip=$ip&port=$PORT&fp=$me&code=${NfcShare.code}&name=${Uri.encode(Share.alias)}"
        NfcShare.until = Long.MAX_VALUE
        Share.status = "Chạm máy nhận để gửi"
    }

    // Máy nhận: báo cho máy gửi biết để nó gửi tệp sang
    fun pull(link: Uri) { thread { guard {
        val ip = link.getQueryParameter("ip") ?: return@guard
        val port = link.getQueryParameter("port")?.toIntOrNull() ?: return@guard
        val p = Peer("Máy gửi", ip, port, true, link.getQueryParameter("fp") ?: return@guard)
        Share.status = "Đang kết nối qua NFC"
        val (status, _) = post(p, "pull?code=${link.getQueryParameter("code")}", info())
        if (status == 200) Share.tap(link.getQueryParameter("name") ?: "Máy gửi")
        else Share.status = "Máy gửi ${explain(status)}"
    } } }

    // Cập nhật trạng thái hiển thị mỗi 2 giây
    fun watch() {
        val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        thread { while (server?.isClosed == false) {
            guard {
                val nets = interfaces()
                Share.tags = nets.flatMap { it.inetAddresses.toList() }.filterIsInstance<Inet4Address>()
                    .joinToString { "#" + it.hostAddress!!.substringAfterLast('.') }
                Share.state = when {
                    nets.isNotEmpty() && udp != null -> "Sẵn sàng nhận"
                    nets.isEmpty() && !wifi.isWifiEnabled -> "Wi-Fi tắt"
                    else -> "Chưa sẵn sàng"
                }
            }
            Thread.sleep(2000)
        } }
    }
}

class Outgoing(val name: String, val size: Long, val type: String, val open: () -> InputStream) {
    var message: String? = null
}
