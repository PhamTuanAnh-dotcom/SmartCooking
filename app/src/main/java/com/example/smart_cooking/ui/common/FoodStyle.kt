package com.example.smart_cooking.ui.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.DrawableRes
import com.example.smart_cooking.R
import com.example.smart_cooking.data.local.entity.RecipeEntity

/** Màu nền ô ảnh món ăn theo danh mục, dùng chung cho thẻ công thức và trang chi tiết. */
object FoodStyle {

    // Chọn nền màu cho ô ảnh món theo danh mục
    @DrawableRes
    fun tileFor(category: String): Int = when (category.trim().lowercase()) {
        "món canh" -> R.drawable.bg_tile_teal
        "món xào" -> R.drawable.bg_tile_orange
        "ăn kiêng", "món chay" -> R.drawable.bg_tile_lime
        "tráng miệng" -> R.drawable.bg_tile_coral
        else -> R.drawable.bg_tile_green
    }

    /**
     * Hiện ảnh người dùng chọn nếu có, không thì hiện emoji trên nền màu theo danh mục.
     * Ảnh được thu nhỏ khi đọc để danh sách không giữ nhiều ảnh gốc trong bộ nhớ.
     */
    // Hiện ảnh bìa của món, không có ảnh thì hiện emoji trên nền màu
    fun bindCover(recipe: RecipeEntity, cover: View, photo: ImageView, emoji: TextView, maxPx: Int = 720) {
        cover.setBackgroundResource(tileFor(recipe.category))
        emoji.text = recipe.iconEmoji.ifBlank { "🍳" }.replace("🤖", "👨‍🍳")

        val url = recipe.imageUrl
        val bitmap = if (url.startsWith("content://") || url.startsWith("file://") || url.startsWith("android.resource://")) {
            decodeScaled(photo.context, Uri.parse(url), maxPx)
        } else {
            null
        }

        photo.setImageBitmap(bitmap)
        photo.visibility = if (bitmap != null) View.VISIBLE else View.GONE
        emoji.visibility = if (bitmap != null) View.GONE else View.VISIBLE
    }

    // Giữ ảnh đã đọc (tối đa 1/8 bộ nhớ app) để cuộn danh sách không phải đọc lại
    private val cache = object : LruCache<String, Bitmap>((Runtime.getRuntime().maxMemory() / 8 / 1024).toInt()) {
        // Tính dung lượng (KB) một ảnh chiếm trong bộ nhớ đệm
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    /** Đọc ảnh đã thu nhỏ; trả null nếu không còn quyền đọc hoặc ảnh đã bị xóa. */
    // Lấy ảnh đã thu nhỏ, ưu tiên lấy từ bộ nhớ đệm
    fun decodeScaled(context: Context, uri: Uri, maxPx: Int): Bitmap? {
        val key = "$uri@$maxPx"
        cache.get(key)?.let { return it }
        return readScaled(context, uri, maxPx)?.also { cache.put(key, it) }
    }

    // Đọc ảnh từ máy và thu nhỏ về gần kích thước cần dùng
    private fun readScaled(context: Context, uri: Uri, maxPx: Int): Bitmap? = runCatching {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxPx && bounds.outHeight / (sample * 2) >= maxPx) {
            sample *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    }.getOrNull()
}
