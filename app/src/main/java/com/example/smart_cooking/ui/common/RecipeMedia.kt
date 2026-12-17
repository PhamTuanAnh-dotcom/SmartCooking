package com.example.smart_cooking.ui.common

import android.content.Context
import android.content.Intent
import android.net.Uri

/** Tiện ích cho ảnh phụ và video của công thức. */
object RecipeMedia {

    fun parseGallery(value: String): List<String> =
        value.split("\n").map { it.trim() }.filter { it.isNotEmpty() }

    fun joinGallery(uris: List<String>): String = uris.joinToString("\n")

    /**
     * Giữ quyền đọc lâu dài với tệp người dùng chọn, để ảnh và video vẫn mở được
     * sau khi khởi động lại app.
     */
    fun keepReadPermission(context: Context, uri: Uri) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    /** Thêm https:// nếu người dùng chỉ gõ "youtube.com/..." */
    fun normalizeLink(raw: String): String {
        val link = raw.trim()
        if (link.isEmpty()) return ""
        return if (link.startsWith("http://") || link.startsWith("https://")) link else "https://$link"
    }

    fun isValidLink(link: String): Boolean =
        link.isEmpty() || android.util.Patterns.WEB_URL.matcher(link).matches()
}
