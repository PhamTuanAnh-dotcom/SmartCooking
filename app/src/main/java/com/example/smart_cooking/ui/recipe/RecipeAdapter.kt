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

class RecipeAdapter(
    private val onItemClick: (RecipeEntity) -> Unit,
    private val onFavoriteClick: (RecipeEntity) -> Unit
) : ListAdapter<RecipeEntity, RecipeAdapter.RecipeViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val binding = ItemRecipeCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RecipeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }

    inner class RecipeViewHolder(private val binding: ItemRecipeCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(recipe: RecipeEntity) {
            binding.tvRecipeTitle.text = recipe.title
            binding.tvRecipeDescription.text = recipe.description
            binding.tvCategoryBadge.text = recipe.category
            binding.tvTimeBadge.text = "⏱️ ${recipe.prepTimeMinutes + recipe.cookTimeMinutes} phút"
            binding.tvCalorieBadge.text = "🔥 ${recipe.calories} kcal"
            binding.tvIconEmoji.text = recipe.iconEmoji

            if (recipe.isAiGenerated) {
                binding.tvAiGeneratedBadge.visibility = View.VISIBLE
            } else {
                binding.tvAiGeneratedBadge.visibility = View.GONE
            }

            if (recipe.isFavorite) {
                binding.btnFavorite.setImageResource(R.drawable.ic_star_filled)
            } else {
                binding.btnFavorite.setImageResource(R.drawable.ic_star_outline)
            }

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
            override fun areItemsTheSame(oldItem: RecipeEntity, newItem: RecipeEntity): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: RecipeEntity, newItem: RecipeEntity): Boolean {
                return oldItem == newItem
            }
        }
    }
}
