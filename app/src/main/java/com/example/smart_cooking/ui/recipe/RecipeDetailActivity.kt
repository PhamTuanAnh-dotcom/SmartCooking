package com.example.smart_cooking.ui.recipe

import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smart_cooking.data.local.database.SmartCookingDatabase
import com.example.smart_cooking.data.local.entity.CommentEntity
import com.example.smart_cooking.data.local.entity.RecipeEntity
import com.example.smart_cooking.data.local.session.SessionManager
import com.example.smart_cooking.data.repository.CommentRepository
import com.example.smart_cooking.databinding.ActivityRecipeDetailBinding
import com.example.smart_cooking.ui.common.FoodStyle
import com.example.smart_cooking.ui.ai.AiChatbotActivity
import com.example.smart_cooking.ui.community.CommentAdapter
import com.example.smart_cooking.ui.cooking.CookingStepActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class RecipeDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecipeDetailBinding
    private lateinit var sessionManager: SessionManager
    private val viewModel: RecipeViewModel by viewModels()
    private var currentRecipe: RecipeEntity? = null
    private var recipeId: Int = -1
    private var portionMultiplier = 1
    private lateinit var commentRepo: CommentRepository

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

        applyWindowInsets()

        commentRepo = CommentRepository(SmartCookingDatabase.getDatabase(applicationContext).commentDao())

        loadRecipeData()
        setupButtons()
        setupComments()
    }

    /** Bình luận dùng chung bảng với tab Cộng đồng nên hai nơi luôn khớp nhau. */
    private fun setupComments() {
        val commentAdapter = CommentAdapter()
        binding.rvDetailComments.layoutManager = LinearLayoutManager(this)
        binding.rvDetailComments.adapter = commentAdapter

        lifecycleScope.launch {
            commentRepo.getCommentsByRecipeId(recipeId).collectLatest { comments ->
                commentAdapter.submitList(comments)
                binding.tvCommentHeader.text = "Bình luận (${comments.size})"
                binding.tvNoComments.visibility = if (comments.isEmpty()) View.VISIBLE else View.GONE

                if (comments.isEmpty()) {
                    binding.tvAverageRating.visibility = View.GONE
                } else {
                    val average = comments.map { it.ratingScore }.average()
                    binding.tvAverageRating.text = "⭐ %.1f".format(average)
                    binding.tvAverageRating.visibility = View.VISIBLE
                }
            }
        }

        binding.btnSendComment.setOnClickListener {
            val text = binding.etNewComment.text.toString().trim()
            if (text.isBlank()) {
                binding.etNewComment.error = "Bạn hãy nhập nội dung bình luận"
                return@setOnClickListener
            }

            val comment = CommentEntity(
                recipeId = recipeId,
                userName = sessionManager.getFullName(),
                commentText = text,
                ratingScore = binding.ratingNewComment.rating.toInt().coerceIn(1, 5)
            )
            binding.btnSendComment.isEnabled = false
            lifecycleScope.launch {
                try {
                    commentRepo.addComment(comment)
                    binding.etNewComment.setText("")
                    binding.ratingNewComment.rating = 5f
                    hideKeyboard()
                    Toast.makeText(this@RecipeDetailActivity, "Đã gửi bình luận!", Toast.LENGTH_SHORT).show()
                } finally {
                    binding.btnSendComment.isEnabled = true
                }
            }
        }
    }

    /**
     * Ứng dụng vẽ tràn dưới thanh trạng thái (edge-to-edge), nên tự chừa chỗ:
     * thanh tiêu đề cao thêm phần thanh trạng thái, nội dung chừa chỗ cho bàn phím
     * và thanh điều hướng để ô bình luận không bị che.
     */
    private fun applyWindowInsets() {
        val toolbarHeight = TypedValue().let {
            theme.resolveAttribute(androidx.appcompat.R.attr.actionBarSize, it, true)
            TypedValue.complexToDimensionPixelSize(it.data, resources.displayMetrics)
        }
        val scroll = binding.scrollDetail
        val baseBottom = scroll.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val statusTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            binding.toolbarDetail.updatePadding(top = statusTop)
            binding.toolbarDetail.updateLayoutParams { height = toolbarHeight + statusTop }

            val imeBottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            val navBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            scroll.updatePadding(bottom = baseBottom + maxOf(imeBottom, navBottom))

            // Khi bàn phím mở cho ô bình luận, cuộn để ô nhập nằm ngay trên bàn phím
            if (imeBottom > 0 && binding.etNewComment.hasFocus()) {
                scroll.post {
                    val rect = Rect()
                    binding.btnSendComment.getDrawingRect(rect)
                    scroll.offsetDescendantRectToMyCoords(binding.btnSendComment, rect)
                    val target = rect.bottom - (scroll.height - scroll.paddingBottom) + rect.height()
                    if (target > scroll.scrollY) scroll.smoothScrollTo(0, target)
                }
            }
            insets
        }
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etNewComment.windowToken, 0)
        binding.etNewComment.clearFocus()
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
        binding.collapsingDetail.title = recipe.title
        binding.tvDetailTitle.text = recipe.title
        binding.tvDetailDescription.text = recipe.description.replace("\\n", "\n")
        binding.tvDetailCategory.text = recipe.category
        binding.tvDetailTime.text = "⏱️ ${recipe.prepTimeMinutes + recipe.cookTimeMinutes} phút"
        binding.tvDetailCalories.text = "🔥 ${recipe.calories} kcal"
        binding.tvDetailIngredientsText.text = recipe.ingredients.replace("\\n", "\n")
        binding.tvDetailInstructionsText.text = recipe.instructions.replace("\\n", "\n")

        // Ảnh bìa: ảnh từ thư viện nếu có, không thì emoji trên nền màu theo danh mục
        FoodStyle.bindCover(recipe, binding.heroCover, binding.ivDetailPhoto, binding.tvDetailEmoji, maxPx = 1080)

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
            binding.btnDetailFavorite.text = "❤️ Đã yêu thích"
        } else {
            binding.btnDetailFavorite.text = "🤍 Yêu thích"
        }
    }

    private fun setupButtons() {
        binding.btnAskAi.setOnClickListener {
            startActivity(Intent(this, AiChatbotActivity::class.java).putExtra("RECIPE_ID", recipeId))
        }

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
