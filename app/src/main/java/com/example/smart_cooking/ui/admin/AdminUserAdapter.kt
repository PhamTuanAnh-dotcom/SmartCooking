package com.example.smart_cooking.ui.admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smart_cooking.R
import com.example.smart_cooking.data.local.entity.UserEntity
import com.google.android.material.button.MaterialButton

class AdminUserAdapter(
    private val onToggleLock: (UserEntity) -> Unit
) : ListAdapter<UserEntity, AdminUserAdapter.UserViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_admin_user,
            parent,
            false
        )
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvUserAvatar: TextView = itemView.findViewById(R.id.tvUserAvatar)
        private val tvAdminFullName: TextView = itemView.findViewById(R.id.tvAdminFullName)
        private val tvAdminUsernameEmail: TextView = itemView.findViewById(R.id.tvAdminUsernameEmail)
        private val btnToggleLock: MaterialButton = itemView.findViewById(R.id.btnToggleLock)

        fun bind(user: UserEntity) {
            tvUserAvatar.text = user.avatarUri.ifBlank { "👨‍🍳" }
            tvAdminFullName.text = "${user.fullName} (${user.role})"
            tvAdminUsernameEmail.text = "${user.username} | ${user.email}"

            if (user.isLocked) {
                btnToggleLock.text = "Mở khóa"
                btnToggleLock.setTextColor("#2E7D32".toColorInt())
            } else {
                btnToggleLock.text = "Khóa TK"
                btnToggleLock.setTextColor("#E53935".toColorInt())
            }

            btnToggleLock.setOnClickListener {
                onToggleLock(user)
            }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<UserEntity>() {
            override fun areItemsTheSame(oldItem: UserEntity, newItem: UserEntity): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: UserEntity, newItem: UserEntity): Boolean {
                return oldItem == newItem
            }
        }
    }
}
