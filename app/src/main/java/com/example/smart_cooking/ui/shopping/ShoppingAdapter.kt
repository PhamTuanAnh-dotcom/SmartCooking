package com.example.smart_cooking.ui.shopping

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smart_cooking.data.local.entity.ShoppingItemEntity
import com.example.smart_cooking.databinding.ItemShoppingBinding

class ShoppingAdapter(
    private val onToggleCheck: (ShoppingItemEntity) -> Unit,
    private val onDelete: (ShoppingItemEntity) -> Unit
) : ListAdapter<ShoppingItemEntity, ShoppingAdapter.ShoppingViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShoppingViewHolder {
        val binding = ItemShoppingBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ShoppingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ShoppingViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ShoppingViewHolder(private val binding: ItemShoppingBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ShoppingItemEntity) {
            binding.tvItemName.text = item.name
            binding.tvItemQuantity.text = item.quantity
            binding.cbShoppingItem.isChecked = item.isChecked

            if (item.isChecked) {
                binding.tvItemName.paintFlags = binding.tvItemName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                binding.tvItemName.paintFlags = binding.tvItemName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }

            binding.cbShoppingItem.setOnClickListener {
                onToggleCheck(item)
            }

            binding.btnDeleteItem.setOnClickListener {
                onDelete(item)
            }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<ShoppingItemEntity>() {
            override fun areItemsTheSame(oldItem: ShoppingItemEntity, newItem: ShoppingItemEntity): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: ShoppingItemEntity, newItem: ShoppingItemEntity): Boolean {
                return oldItem == newItem
            }
        }
    }
}
