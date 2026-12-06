package com.example.smart_cooking.ui.community

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smart_cooking.R
import com.example.smart_cooking.data.local.entity.CommentEntity

class CommentAdapter : ListAdapter<CommentEntity, CommentAdapter.CommentViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_comment,
            parent,
            false
        )
        return CommentViewHolder(view)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class CommentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvCommentUserName: TextView = itemView.findViewById(R.id.tvCommentUserName)
        private val tvCommentText: TextView = itemView.findViewById(R.id.tvCommentText)

        fun bind(comment: CommentEntity) {
            tvCommentUserName.text = comment.userName
            tvCommentText.text = comment.commentText
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<CommentEntity>() {
            override fun areItemsTheSame(oldItem: CommentEntity, newItem: CommentEntity): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: CommentEntity, newItem: CommentEntity): Boolean {
                return oldItem == newItem
            }
        }
    }
}
