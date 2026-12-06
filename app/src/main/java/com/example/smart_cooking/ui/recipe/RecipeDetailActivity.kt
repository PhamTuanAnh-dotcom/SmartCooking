package com.example.smart_cooking.ui.recipe

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.smart_cooking.data.local.database.SmartCookingDatabase
import com.example.smart_cooking.data.local.entity.RecipeEntity
import com.example.smart_cooking.data.local.session.SessionManager
import com.example.smart_cooking.databinding.ActivityRecipeDetailBinding
import com.example.smart_cooking.ui.cooking.CookingStepActivity
import kotlinx.coroutines.launch

class RecipeDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecipeDetailBinding
    private lateinit var sessionManager: SessionManager
    private val viewModel: RecipeViewModel by viewModels()
    private var currentRecipe: RecipeEntity? = null
    private var recipeId: Int = -1
    private var portionMultiplier = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecipeDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(applicationContext)

        recipeId = intent.getIntExtra("RECIPE_ID", -1)
        if (recipeId == -1) {
            finish()
            return
        }

        binding.toolbarDetail.setNavigationOnClickListener {
            finish()
        }

        loadRecipeData()
        setupButtons()
    }

    private fun loadRecipeData() {
        lifecycleScope.launch {
            val db = SmartCookingDatabase.getDatabase(applicationContext)
            val recipe = db.recipeDao().getRecipeById(recipeId)
            if (recipe != null) {
                currentRecipe = recipe
                bindRecipe(recipe)
            } else {
                Toast.makeText(this@RecipeDetailActivity, "Không tìm thấy công thức", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun bindRecipe(recipe: RecipeEntity) {
        val currentUserId = sessionManager.getUserId()
        val isUserAdmin = sessionManager.getRole() == "ADMIN"

        binding.toolbarDetail.title = recipe.title
        binding.tvDetailTitle.text = recipe.title
        binding.tvDetailDescription.text = recipe.description.replace("\\n", "\n")
        binding.tvDetailCategory.text = recipe.category
        binding.tvDetailTime.text = "⏱️ ${recipe.prepTimeMinutes + recipe.cookTimeMinutes} phút"
        binding.tvDetailCalories.text = "🔥 ${recipe.calories} kcal"
        binding.tvDetailIngredientsText.text = recipe.ingredients.replace("\\n", "\n")
        binding.tvDetailInstructionsText.text = recipe.instructions.replace("\\n", "\n")

        // Render photo from gallery if present, else show Emoji
        if (recipe.imageUrl.isNotBlank() && (recipe.imageUrl.startsWith("content://") || recipe.imageUrl.startsWith("file://"))) {
            try {
                binding.ivDetailPhoto.setImageURI(Uri.parse(recipe.imageUrl))
                binding.ivDetailPhoto.visibility = View.VISIBLE
                binding.tvDetailEmoji.visibility = View.GONE
            } catch (e: Exception) {
                binding.tvDetailEmoji.text = recipe.iconEmoji.ifBlank { "🍳" }
                binding.tvDetailEmoji.visibility = View.VISIBLE
            }
        } else {
            binding.tvDetailEmoji.text = recipe.iconEmoji.ifBlank { "🍳" }
            binding.tvDetailEmoji.visibility = View.VISIBLE
            binding.ivDetailPhoto.visibility = View.GONE
        }

        updateFavoriteButton(recipe.isFavorite)

        // Deletion Restriction: Show delete button ONLY if recipe author is current user OR user is Admin!
        if (recipe.authorId == currentUserId || isUserAdmin) {
            binding.btnDetailDelete.visibility = View.VISIBLE
        } else {
            binding.btnDetailDelete.visibility = View.GONE
        }
    }

    private fun updateFavoriteButton(isFav: Boolean) {
        if (isFav) {
            binding.btnDetailFavorite.text = "❤️ Đã Yêu Thích"
        } else {
            binding.btnDetailFavorite.text = "🤍 Thêm Yêu Thích"
        }
    }

    private fun setupButtons() {
        binding.btnStartCookingMode.setOnClickListener {
            val intent = Intent(this, CookingStepActivity::class.java).apply {
                putExtra("RECIPE_ID", recipeId)
            }
            startActivity(intent)
        }

        binding.tvPortionScale.setOnClickListener {
            portionMultiplier = if (portionMultiplier >= 3) 1 else portionMultiplier + 1
            binding.tvPortionScale.text = "Khẩu phần x$portionMultiplier (${portionMultiplier * 2} người)"
            Toast.makeText(this, "Đã quy đổi nguyên liệu cho x$portionMultiplier khẩu phần!", Toast.LENGTH_SHORT).show()
        }

        binding.btnDetailFavorite.setOnClickListener {
            currentRecipe?.let { recipe ->
                viewModel.toggleFavorite(recipe)
                val newFavState = !recipe.isFavorite
                currentRecipe = recipe.copy(isFavorite = newFavState)
                updateFavoriteButton(newFavState)
                Toast.makeText(
                    this,
                    if (newFavState) "Đã thêm vào yêu thích" else "Đã xóa khỏi yêu thích",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        binding.btnDetailDelete.setOnClickListener {
            currentRecipe?.let { recipe ->
                val currentUserId = sessionManager.getUserId()
                val isUserAdmin = sessionManager.getRole() == "ADMIN"

                if (recipe.authorId == currentUserId || isUserAdmin) {
                    viewModel.deleteRecipe(recipe)
                    Toast.makeText(this, "Đã xóa công thức: ${recipe.title}", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Bạn không có quyền xóa công thức của người khác!", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
