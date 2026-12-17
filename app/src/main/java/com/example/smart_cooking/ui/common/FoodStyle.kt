package com.example.smart_cooking.ui.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.DrawableRes
import com.example.smart_cooking.R
import com.example.smart_cooking.data.local.entity.RecipeEntity

/** Màu nền ô ảnh món ăn theo danh mục, dùng chung cho thẻ công thức và trang chi tiết. */
object FoodStyle {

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
    fun bindCover(recipe: RecipeEntity, cover: View, photo: ImageView, emoji: TextView, maxPx: Int = 720) {
        cover.setBackgroundResource(tileFor(recipe.category))
        emoji.text = recipe.iconEmoji.ifBlank { "🍳" }.replace("🤖", "👨‍🍳")

        val url = recipe.imageUrl
        val bitmap = if (url.startsWith("content://") || url.startsWith("file://")) {
            decodeScaled(photo.context, Uri.parse(url), maxPx)
        } else {
            null
        }

        photo.setImageBitmap(bitmap)
        photo.visibility = if (bitmap != null) View.VISIBLE else View.GONE
        emoji.visibility = if (bitmap != null) View.GONE else View.VISIBLE
    }

    /** Đọc ảnh đã thu nhỏ; trả null nếu không còn quyền đọc hoặc ảnh đã bị xóa. */
    fun decodeScaled(context: Context, uri: Uri, maxPx: Int): Bitmap? = runCatching {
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
