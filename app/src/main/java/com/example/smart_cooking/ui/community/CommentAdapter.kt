package com.example.smart_cooking.ui.community

import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smart_cooking.R
import com.example.smart_cooking.data.local.entity.CommentEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CommentAdapter : ListAdapter<CommentEntity, CommentAdapter.CommentViewHolder>(DiffCallback) {

    // Tạo ô hiển thị một bình luận
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_comment,
            parent,
            false
        )
        return CommentViewHolder(view)
    }

    // Gắn bình luận vào ô ở vị trí tương ứng
    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class CommentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvCommentUserName: TextView = itemView.findViewById(R.id.tvCommentUserName)
        private val tvCommentText: TextView = itemView.findViewById(R.id.tvCommentText)
        private val tvCommentAvatar: TextView = itemView.findViewById(R.id.tvCommentAvatar)
        private val tvCommentTime: TextView = itemView.findViewById(R.id.tvCommentTime)
        private val tvCommentStars: TextView = itemView.findViewById(R.id.tvCommentStars)

        // Hiện tên, chữ cái đại diện, số sao, nội dung và thời gian bình luận
        fun bind(comment: CommentEntity) {
            tvCommentUserName.text = comment.userName
            tvCommentText.text = comment.commentText
            tvCommentAvatar.text = comment.userName.trim().firstOrNull()?.uppercase() ?: "?"

            val stars = comment.ratingScore.coerceIn(0, 5)
            tvCommentStars.text = "★".repeat(stars) + "☆".repeat(5 - stars)

            tvCommentTime.text = timeAgo(comment.createdAt)
        }

        // Đổi thời điểm bình luận thành dạng "x phút trước"
        private fun timeAgo(createdAt: Long): String {
            val diff = System.currentTimeMillis() - createdAt
            return when {
                diff < DateUtils.MINUTE_IN_MILLIS -> "Vừa xong"
                diff < DateUtils.HOUR_IN_MILLIS -> "${diff / DateUtils.MINUTE_IN_MILLIS} phút trước"
                diff < DateUtils.DAY_IN_MILLIS -> "${diff / DateUtils.HOUR_IN_MILLIS} giờ trước"
                diff < DateUtils.WEEK_IN_MILLIS -> "${diff / DateUtils.DAY_IN_MILLIS} ngày trước"
                else -> SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(createdAt))
            }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<CommentEntity>() {
            // So sánh hai bình luận có phải cùng một bình luận không
            override fun areItemsTheSame(oldItem: CommentEntity, newItem: CommentEntity): Boolean {
                return oldItem.id == newItem.id
            }

            // So sánh nội dung hai bình luận để biết có cần vẽ lại ô không
            override fun areContentsTheSame(oldItem: CommentEntity, newItem: CommentEntity): Boolean {
                return oldItem == newItem
            }
        }
    }
}
