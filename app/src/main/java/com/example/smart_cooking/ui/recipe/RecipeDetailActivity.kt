package com.example.smart_cooking.ui.recipe

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.ImageView
import android.widget.MediaController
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
import com.example.smart_cooking.ui.common.GalleryAdapter
import com.example.smart_cooking.ui.common.RecipeMedia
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
    // Quay lại từ màn Sửa thì nạp lại để hiện nội dung mới
    private var reloadOnResume = false
    private lateinit var commentRepo: CommentRepository

    // Dựng trang chi tiết món: nạp dữ liệu, nút bấm và bình luận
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

    // Quay lại từ màn Sửa thì nạp lại công thức để hiện nội dung mới
    override fun onResume() {
        super.onResume()
        if (reloadOnResume) {
            reloadOnResume = false
            portionMultiplier = 1
            binding.tvPortionScale.text = "Khẩu phần x1 (2 người)"
            loadRecipeData()
        }
    }

    /** Bình luận dùng chung bảng với tab Cộng đồng nên hai nơi luôn khớp nhau. */
    // Hiện danh sách bình luận, điểm trung bình và xử lý gửi bình luận mới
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
    // Chừa chỗ cho thanh trạng thái, thanh điều hướng và bàn phím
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

    // Ẩn bàn phím
    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etNewComment.windowToken, 0)
        binding.etNewComment.clearFocus()
    }

    // Đọc công thức từ database rồi hiển thị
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

    // Hiện toàn bộ thông tin món; nút Sửa/Xóa theo quyền người dùng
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
        bindMedia(recipe)

        updateFavoriteButton(recipe.isFavorite)

        // Chỉ tác giả được sửa; admin chỉ được xóa
        binding.btnDetailEdit.visibility =
            if (recipe.authorId == currentUserId) View.VISIBLE else View.GONE

        // Deletion Restriction: Show delete button ONLY if recipe author is current user OR user is Admin!
        if (recipe.authorId == currentUserId || isUserAdmin) {
            binding.btnDetailDelete.visibility = View.VISIBLE
        } else {
            binding.btnDetailDelete.visibility = View.GONE
        }
    }

    /** Ảnh phụ, video trong máy và link video. Thẻ chỉ hiện khi món có ít nhất một thứ. */
    // Hiện ảnh phụ, video trong máy và link video của món
    private fun bindMedia(recipe: RecipeEntity) {
        val gallery = RecipeMedia.parseGallery(recipe.galleryImages)
        val hasLocalVideo = recipe.videoUri.isNotBlank()
        val hasLink = recipe.videoUrl.isNotBlank()

        binding.cardDetailMedia.visibility =
            if (gallery.isNotEmpty() || hasLocalVideo || hasLink) View.VISIBLE else View.GONE
        binding.tvMediaHeader.text = when {
            gallery.isEmpty() -> "Video hướng dẫn"
            !hasLocalVideo && !hasLink -> "Ảnh món ăn (${gallery.size})"
            else -> "Ảnh & video"
        }

        // Dải ảnh: bấm để xem toàn màn hình
        binding.rvDetailGallery.visibility = if (gallery.isNotEmpty()) View.VISIBLE else View.GONE
        if (gallery.isNotEmpty()) {
            binding.rvDetailGallery.adapter = GalleryAdapter(
                removable = false,
                onClick = { position -> showImageFullScreen(gallery[position]) }
            ).also { it.submit(gallery) }
        }

        // Link ngoài: mở bằng YouTube hoặc trình duyệt
        binding.btnOpenVideoLink.visibility = if (hasLink) View.VISIBLE else View.GONE
        binding.btnOpenVideoLink.setOnClickListener {
            runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(recipe.videoUrl))) }
                .onFailure { Toast.makeText(this, "Không mở được link video", Toast.LENGTH_SHORT).show() }
        }

        binding.cardVideo.visibility = if (hasLocalVideo) View.VISIBLE else View.GONE
        if (hasLocalVideo) setupVideo(Uri.parse(recipe.videoUri))
    }

    // Chuẩn bị khung phát video: ảnh xem trước, nút phát, báo lỗi
    private fun setupVideo(uri: Uri) {
        binding.tvVideoError.visibility = View.GONE
        binding.btnPlayVideo.visibility = View.VISIBLE
        val video = binding.vvRecipeVideo
        val controller = MediaController(this).apply { setAnchorView(binding.cardVideo) }
        video.setMediaController(controller)
        video.setVideoURI(uri)
        video.setOnPreparedListener { player ->
            player.isLooping = false
            // Hiện khung hình đầu làm ảnh xem trước
            if (!video.isPlaying) video.seekTo(1)
        }
        video.setOnCompletionListener { binding.btnPlayVideo.visibility = View.VISIBLE }
        video.setOnErrorListener { _, _, _ ->
            binding.btnPlayVideo.visibility = View.GONE
            binding.tvVideoError.visibility = View.VISIBLE
            true
        }
        binding.btnPlayVideo.setOnClickListener {
            binding.btnPlayVideo.visibility = View.GONE
            video.start()
            controller.show()
        }
    }

    // Mở ảnh toàn màn hình, chạm để đóng
    private fun showImageFullScreen(uri: String) {
        val bitmap = FoodStyle.decodeScaled(this, Uri.parse(uri), 1600)
        if (bitmap == null) {
            Toast.makeText(this, "Không mở được ảnh, có thể ảnh đã bị xóa khỏi máy", Toast.LENGTH_SHORT).show()
            return
        }
        val dialog = Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        val image = ImageView(this).apply {
            setImageBitmap(bitmap)
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(Color.BLACK)
            contentDescription = "Ảnh món ăn"
            setOnClickListener { dialog.dismiss() }
        }
        dialog.setContentView(image)
        dialog.show()
    }

    // Tạm dừng video khi rời màn hình
    override fun onPause() {
        super.onPause()
        if (binding.vvRecipeVideo.isPlaying) {
            binding.vvRecipeVideo.pause()
            binding.btnPlayVideo.visibility = View.VISIBLE
        }
    }

    // Đổi chữ nút yêu thích theo trạng thái
    private fun updateFavoriteButton(isFav: Boolean) {
        if (isFav) {
            binding.btnDetailFavorite.text = "❤️ Đã yêu thích"
        } else {
            binding.btnDetailFavorite.text = "🤍 Yêu thích"
        }
    }

    // Gắn sự kiện cho các nút: sửa, hỏi AI, chế độ nấu, khẩu phần, yêu thích, xóa
    private fun setupButtons() {
        binding.btnDetailEdit.setOnClickListener {
            reloadOnResume = true
            startActivity(
                Intent(this, AddEditRecipeActivity::class.java)
                    .putExtra(AddEditRecipeActivity.EXTRA_RECIPE_ID, recipeId)
            )
        }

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
