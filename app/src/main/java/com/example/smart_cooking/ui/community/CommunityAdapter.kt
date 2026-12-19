package com.example.smart_cooking.ui.community

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smart_cooking.R
import com.example.smart_cooking.data.local.entity.RecipeEntity
import com.google.android.material.button.MaterialButton

class CommunityAdapter(
    private val currentUserId: Int,
    private val isUserAdmin: Boolean,
    private val onItemClick: (RecipeEntity) -> Unit,
    private val onLikeClick: (RecipeEntity) -> Unit,
    private val onCommentClick: (RecipeEntity) -> Unit,
    private val onDeleteClick: (RecipeEntity) -> Unit
) : ListAdapter<RecipeEntity, CommunityAdapter.PostViewHolder>(DiffCallback) {

    // Tạo ô hiển thị một bài đăng cộng đồng
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_community_post,
            parent,
            false
        )
        return PostViewHolder(view)
    }

    // Gắn bài đăng vào ô ở vị trí tương ứng
    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvPostAuthorAvatar: TextView = itemView.findViewById(R.id.tvPostAuthorAvatar)
        private val tvPostAuthorName: TextView = itemView.findViewById(R.id.tvPostAuthorName)
        private val tvPostCategoryTime: TextView = itemView.findViewById(R.id.tvPostCategoryTime)
        private val tvPostTitle: TextView = itemView.findViewById(R.id.tvPostTitle)
        private val tvPostDescription: TextView = itemView.findViewById(R.id.tvPostDescription)
        private val tvPostEmoji: TextView = itemView.findViewById(R.id.tvPostEmoji)
        private val ivPostPhoto: ImageView = itemView.findViewById(R.id.ivPostPhoto)
        private val btnLikePost: MaterialButton = itemView.findViewById(R.id.btnLikePost)
        private val btnCommentPost: MaterialButton = itemView.findViewById(R.id.btnCommentPost)
        private val btnDeletePost: ImageButton = itemView.findViewById(R.id.btnDeletePost)

        // Hiện bài đăng: tác giả, món, lượt thích và các nút thích, bình luận, xóa
        fun bind(post: RecipeEntity) {
            tvPostAuthorAvatar.text = if (post.authorAvatar.isBlank()) "👨‍🍳" else post.authorAvatar
            tvPostAuthorName.text = post.authorName
            tvPostCategoryTime.text = "${post.category} • ⏱️ ${post.prepTimeMinutes + post.cookTimeMinutes} phút"
            tvPostTitle.text = post.title
            tvPostDescription.text = post.description
            tvPostEmoji.text = post.iconEmoji.replace("🤖", "👨‍🍳")

            btnLikePost.text = "❤️ Thả tim (${post.likeCount})"

            // Post Deletion Restriction: Show delete button ONLY if post author is current user or user is Admin!
            if (post.authorId == currentUserId || isUserAdmin) {
                btnDeletePost.visibility = View.VISIBLE
            } else {
                btnDeletePost.visibility = View.GONE
            }

            itemView.setOnClickListener {
                onItemClick(post)
            }

            btnLikePost.setOnClickListener {
                onLikeClick(post)
            }

            btnCommentPost.setOnClickListener {
                onCommentClick(post)
            }

            btnDeletePost.setOnClickListener {
                onDeleteClick(post)
            }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<RecipeEntity>() {
            // So sánh hai bài đăng có phải cùng một món không
            override fun areItemsTheSame(oldItem: RecipeEntity, newItem: RecipeEntity): Boolean {
                return oldItem.id == newItem.id
            }

            // So sánh nội dung hai bài đăng để biết có cần vẽ lại ô không
            override fun areContentsTheSame(oldItem: RecipeEntity, newItem: RecipeEntity): Boolean {
                return oldItem == newItem
            }
        }
    }
}
