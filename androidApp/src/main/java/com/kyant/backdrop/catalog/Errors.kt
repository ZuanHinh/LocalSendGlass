package com.kyant.backdrop.catalog

// Doi loi ky thuat thanh cau de hieu
fun explain(e: Throwable): String {
    val m = e.message.orEmpty()
    fun has(vararg words: String) = words.any { m.contains(it, ignoreCase = true) }
    return when {
        has("Đã hủy") -> "Đã hủy"
        e is java.net.BindException || has("EADDRINUSE", "already in use") -> "Cổng đang bị app khác dùng, hãy tắt LocalSend gốc"
        e is java.net.SocketTimeoutException || has("timed out", "timeout") -> "Máy kia không phản hồi, đã hết thời gian chờ"
        e is java.net.ConnectException || has("ECONNREFUSED", "refused") -> "Không kết nối được, hãy mở app ở máy kia"
        e is java.net.NoRouteToHostException || e is java.net.UnknownHostException || has("unreachable", "EHOSTUNREACH") ->
            "Không tìm thấy máy kia, hãy kiểm tra hai máy cùng Wi-Fi"
        e is javax.net.ssl.SSLException || e is java.security.cert.CertificateException -> "Lỗi bảo mật kết nối, hãy bấm Làm mới rồi thử lại"
        has("ENOSPC", "No space") -> "Máy đã hết bộ nhớ trống"
        e is SecurityException || e is java.io.FileNotFoundException || has("EACCES", "EPERM", "permission") ->
            "Không đọc được tệp hoặc thiếu quyền"
        has("reset", "Broken pipe", "abort", "mất kết nối", "end of stream") || e is java.io.EOFException -> "Mất kết nối giữa chừng"
        has("mã ") -> "Máy kia báo: " + explain(m.substringAfter("mã ").trim().toIntOrNull() ?: 0)
        else -> "Đã xảy ra lỗi, hãy thử lại (${e.javaClass.simpleName})"
    }
}

fun explain(code: Int) = when (code) {
    400 -> "yêu cầu không hợp lệ"
    401 -> "cần mã PIN, app này chưa hỗ trợ"
    403 -> "đã từ chối"
    404 -> "không tìm thấy, có thể máy kia dùng bản khác"
    409 -> "đang bận nhận tệp khác"
    429 -> "gửi quá nhiều lần, hãy đợi một lát"
    500 -> "máy kia gặp lỗi"
    else -> "không nhận được (mã $code)"
}
