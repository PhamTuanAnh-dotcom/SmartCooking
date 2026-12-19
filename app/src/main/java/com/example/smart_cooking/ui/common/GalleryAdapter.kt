package com.example.smart_cooking.ui.common

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.smart_cooking.R

/** Dải ảnh ngang: ở màn Thêm món có nút xóa, ở trang chi tiết bấm để xem lớn. */
class GalleryAdapter(
    private val removable: Boolean,
    private val onClick: (position: Int) -> Unit = {},
    private val onRemove: (position: Int) -> Unit = {}
) : RecyclerView.Adapter<GalleryAdapter.Holder>() {

    private var items: List<String> = emptyList()

    // Thay danh sách ảnh đang hiển thị
    fun submit(uris: List<String>) {
        items = uris
        notifyDataSetChanged()
    }

    // Tạo ô hiển thị một ảnh
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_gallery_image, parent, false))

    // Gắn ảnh vào ô ở vị trí tương ứng
    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(items[position])

    // Số ảnh trong dải ảnh
    override fun getItemCount(): Int = items.size

    inner class Holder(view: View) : RecyclerView.ViewHolder(view) {
        private val image: ImageView = view.findViewById(R.id.ivGalleryImage)
        private val missing: TextView = view.findViewById(R.id.tvGalleryMissing)
        private val remove: View = view.findViewById(R.id.btnRemoveGalleryImage)

        // Hiện ảnh thu nhỏ, nút xóa (khi được phép) và xử lý khi bấm
        fun bind(uri: String) {
            val bitmap = FoodStyle.decodeScaled(itemView.context, Uri.parse(uri), 320)
            image.setImageBitmap(bitmap)
            missing.visibility = if (bitmap == null) View.VISIBLE else View.GONE
            remove.visibility = if (removable) View.VISIBLE else View.GONE
            remove.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) onRemove(pos)
            }
            itemView.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) onClick(pos)
            }
        }
    }
}
