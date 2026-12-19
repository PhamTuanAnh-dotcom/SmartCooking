package com.example.smart_cooking.ui.recipe

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smart_cooking.R
import com.example.smart_cooking.data.local.entity.RecipeEntity
import com.example.smart_cooking.databinding.ItemRecipeCardBinding
import com.example.smart_cooking.ui.common.FoodStyle

class RecipeAdapter(
    private val onItemClick: (RecipeEntity) -> Unit,
    private val onFavoriteClick: (RecipeEntity) -> Unit
) : ListAdapter<RecipeEntity, RecipeAdapter.RecipeViewHolder>(DiffCallback) {

    // Tạo thẻ hiển thị một công thức
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val binding = ItemRecipeCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RecipeViewHolder(binding)
    }

    // Gắn công thức vào thẻ ở vị trí tương ứng
    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }

    inner class RecipeViewHolder(private val binding: ItemRecipeCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        // Hiện ảnh, tên, danh mục, thời gian, calo và nút yêu thích của món
        fun bind(recipe: RecipeEntity) {
            binding.tvRecipeTitle.text = recipe.title
            binding.tvRecipeDescription.text = recipe.description
            binding.tvCategoryBadge.text = recipe.category
            binding.tvTimeBadge.text = "⏱️ ${recipe.prepTimeMinutes + recipe.cookTimeMinutes} phút"
            binding.tvCalorieBadge.text = "🔥 ${recipe.calories} kcal"
            FoodStyle.bindCover(recipe, binding.cardIcon, binding.ivRecipePhoto, binding.tvIconEmoji, maxPx = 400)

            binding.tvAiGeneratedBadge.visibility = if (recipe.isAiGenerated) View.VISIBLE else View.GONE

            binding.btnFavorite.setImageResource(
                if (recipe.isFavorite) R.drawable.ic_heart else R.drawable.ic_heart_outline
            )

            binding.root.setOnClickListener {
                onItemClick(recipe)
            }

            binding.btnFavorite.setOnClickListener {
                onFavoriteClick(recipe)
            }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<RecipeEntity>() {
            // So sánh hai công thức có phải cùng một món không
            override fun areItemsTheSame(oldItem: RecipeEntity, newItem: RecipeEntity): Boolean {
                return oldItem.id == newItem.id
            }

            // So sánh nội dung hai công thức để biết có cần vẽ lại thẻ không
            override fun areContentsTheSame(oldItem: RecipeEntity, newItem: RecipeEntity): Boolean {
                return oldItem == newItem
            }
        }
    }
}
