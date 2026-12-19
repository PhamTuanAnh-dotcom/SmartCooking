package com.example.smart_cooking.ui.recipe

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.smart_cooking.R
import com.example.smart_cooking.data.local.database.SmartCookingDatabase
import com.example.smart_cooking.data.local.entity.RecipeEntity
import com.example.smart_cooking.data.local.session.SessionManager
import com.example.smart_cooking.ui.common.FoodStyle
import com.example.smart_cooking.ui.common.GalleryAdapter
import com.example.smart_cooking.ui.common.RecipeMedia
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.launch

/**
 * Thêm công thức mới, hoặc sửa công thức của chính mình khi mở kèm "RECIPE_ID".
 */
class AddEditRecipeActivity : AppCompatActivity() {

    private val viewModel: RecipeViewModel by viewModels()
    private lateinit var sessionManager: SessionManager
    private var selectedImageUriString = ""
    private var selectedEmoji = "🍳"
    private val galleryUris = mutableListOf<String>()
    private var selectedVideoUri = ""

    /** Công thức đang sửa; null khi thêm mới. */
    private var editingRecipe: RecipeEntity? = null

    private lateinit var ivAddRecipePhoto: ImageView
    private lateinit var layoutCoverEmpty: LinearLayout
    private lateinit var frameCoverTile: FrameLayout
    private lateinit var btnRemoveCoverPhoto: TextView
    private lateinit var btnPickRecipePhoto: MaterialButton
    private lateinit var tvSelectedEmojiDisplay: TextView
    private lateinit var chipGroupEmojis: ChipGroup
    private lateinit var rvAddGallery: RecyclerView
    private lateinit var galleryAdapter: GalleryAdapter
    private lateinit var btnAddGalleryImages: MaterialButton
    private lateinit var layoutSelectedVideo: LinearLayout
    private lateinit var tvSelectedVideo: TextView
    private lateinit var btnPickVideo: MaterialButton

    private lateinit var etAddTitle: EditText
    private lateinit var etAddDescription: EditText
    private lateinit var etAddCategory: EditText
    private lateinit var etAddPrepTime: EditText
    private lateinit var etAddIngredients: EditText
    private lateinit var etAddInstructions: EditText
    private lateinit var etVideoUrl: EditText

    // Bộ chọn ảnh của hệ thống: hiện lưới ảnh trong máy, không cần quyền đọc bộ nhớ
    private val pickCoverLauncher = registerForActivityResult(PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            RecipeMedia.keepReadPermission(this, uri)
            selectedImageUriString = uri.toString()
            refreshCover()
        }
    }

    private val pickGalleryLauncher = registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(MAX_GALLERY)
    ) { uris: List<Uri> ->
        val fresh = uris.map { it.toString() }.filter { it !in galleryUris }
        if (fresh.isEmpty()) return@registerForActivityResult
        val room = MAX_GALLERY - galleryUris.size
        val added = fresh.take(room)
        added.forEach { RecipeMedia.keepReadPermission(this, Uri.parse(it)) }
        galleryUris.addAll(added)
        refreshGallery()
        if (fresh.size > room) {
            Toast.makeText(this, "Chỉ thêm $room ảnh, tối đa $MAX_GALLERY ảnh mỗi món", Toast.LENGTH_SHORT).show()
        }
    }

    private val pickVideoLauncher = registerForActivityResult(PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            RecipeMedia.keepReadPermission(this, uri)
            selectedVideoUri = uri.toString()
            refreshVideo()
        }
    }

    // Dựng màn thêm/sửa công thức; có RECIPE_ID thì nạp món để sửa
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_recipe)

        sessionManager = SessionManager(applicationContext)
        bindViews()

        val toolbarAdd: MaterialToolbar = findViewById(R.id.toolbarAdd)
        toolbarAdd.setNavigationOnClickListener { finish() }

        galleryAdapter = GalleryAdapter(
            removable = true,
            onClick = { position -> useAsCover(galleryUris[position]) },
            onRemove = { position ->
                galleryUris.removeAt(position)
                refreshGallery()
            }
        )
        rvAddGallery.adapter = galleryAdapter

        val pickCover = View.OnClickListener {
            pickCoverLauncher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
        }
        findViewById<View>(R.id.cardCoverPreview).setOnClickListener(pickCover)
        btnPickRecipePhoto.setOnClickListener(pickCover)

        btnRemoveCoverPhoto.setOnClickListener {
            selectedImageUriString = ""
            refreshCover()
        }

        btnAddGalleryImages.setOnClickListener {
            if (galleryUris.size >= MAX_GALLERY) {
                Toast.makeText(this, "Tối đa $MAX_GALLERY ảnh mỗi món", Toast.LENGTH_SHORT).show()
            } else {
                pickGalleryLauncher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
            }
        }

        btnPickVideo.setOnClickListener {
            pickVideoLauncher.launch(PickVisualMediaRequest(PickVisualMedia.VideoOnly))
        }

        findViewById<MaterialButton>(R.id.btnRemoveVideo).setOnClickListener {
            selectedVideoUri = ""
            refreshVideo()
        }

        chipGroupEmojis.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val chip = findViewById<Chip>(checkedId) ?: return@setOnCheckedStateChangeListener
            selectedEmoji = chip.text.toString().split(" ").firstOrNull() ?: "🍳"
            tvSelectedEmojiDisplay.text = selectedEmoji
        }

        findViewById<MaterialButton>(R.id.btnSaveRecipe).setOnClickListener { saveRecipe() }

        val recipeId = intent.getIntExtra(EXTRA_RECIPE_ID, -1)
        if (recipeId != -1) {
            loadForEdit(recipeId, toolbarAdd)
        } else {
            refreshCover()
        }
    }

    // Tìm và lưu tham chiếu tới các view trên màn hình
    private fun bindViews() {
        ivAddRecipePhoto = findViewById(R.id.ivAddRecipePhoto)
        layoutCoverEmpty = findViewById(R.id.layoutCoverEmpty)
        frameCoverTile = findViewById(R.id.frameCoverTile)
        btnRemoveCoverPhoto = findViewById(R.id.btnRemoveCoverPhoto)
        btnPickRecipePhoto = findViewById(R.id.btnPickRecipePhoto)
        tvSelectedEmojiDisplay = findViewById(R.id.tvSelectedEmojiDisplay)
        chipGroupEmojis = findViewById(R.id.chipGroupEmojis)
        rvAddGallery = findViewById(R.id.rvAddGallery)
        btnAddGalleryImages = findViewById(R.id.btnAddGalleryImages)
        layoutSelectedVideo = findViewById(R.id.layoutSelectedVideo)
        tvSelectedVideo = findViewById(R.id.tvSelectedVideo)
        btnPickVideo = findViewById(R.id.btnPickVideo)

        etAddTitle = findViewById(R.id.etAddTitle)
        etAddDescription = findViewById(R.id.etAddDescription)
        etAddCategory = findViewById(R.id.etAddCategory)
        etAddPrepTime = findViewById(R.id.etAddPrepTime)
        etAddIngredients = findViewById(R.id.etAddIngredients)
        etAddInstructions = findViewById(R.id.etAddInstructions)
        etVideoUrl = findViewById(R.id.etVideoUrl)
    }

    /** Nạp công thức để sửa; chỉ tác giả mới được sửa. */
    // Nạp công thức cần sửa, chặn nếu người dùng không phải tác giả
    private fun loadForEdit(recipeId: Int, toolbar: MaterialToolbar) {
        toolbar.title = "Sửa công thức"
        findViewById<MaterialButton>(R.id.btnSaveRecipe).text = "💾 Lưu thay đổi"

        lifecycleScope.launch {
            val recipe = SmartCookingDatabase.getDatabase(applicationContext).recipeDao().getRecipeById(recipeId)
            if (recipe == null || recipe.authorId != sessionManager.getUserId()) {
                Toast.makeText(
                    this@AddEditRecipeActivity,
                    if (recipe == null) "Không tìm thấy công thức" else "Bạn chỉ sửa được công thức của mình",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
                return@launch
            }
            editingRecipe = recipe
            fillForm(recipe)
        }
    }

    // Điền thông tin công thức cũ vào form
    private fun fillForm(recipe: RecipeEntity) {
        etAddTitle.setText(recipe.title)
        etAddDescription.setText(recipe.description.replace("\\n", "\n"))
        etAddCategory.setText(recipe.category)
        etAddPrepTime.setText((recipe.prepTimeMinutes + recipe.cookTimeMinutes).toString())
        etAddIngredients.setText(recipe.ingredients.replace("\\n", "\n"))
        etAddInstructions.setText(recipe.instructions.replace("\\n", "\n"))
        etVideoUrl.setText(recipe.videoUrl)

        selectedEmoji = recipe.iconEmoji.ifBlank { "🍳" }
        tvSelectedEmojiDisplay.text = selectedEmoji
        for (i in 0 until chipGroupEmojis.childCount) {
            val chip = chipGroupEmojis.getChildAt(i) as? Chip ?: continue
            if (chip.text.startsWith(selectedEmoji)) {
                chip.isChecked = true
                break
            }
        }
        // Emoji riêng (ví dụ món AI) không có chip tương ứng: giữ nguyên emoji của món
        tvSelectedEmojiDisplay.text = recipe.iconEmoji.ifBlank { "🍳" }
        selectedEmoji = recipe.iconEmoji.ifBlank { "🍳" }

        selectedImageUriString = recipe.imageUrl
        galleryUris.clear()
        galleryUris.addAll(RecipeMedia.parseGallery(recipe.galleryImages))
        selectedVideoUri = recipe.videoUri

        refreshCover()
        refreshGallery()
        refreshVideo()
    }

    /** Bấm một ảnh trong dải ảnh để đặt làm ảnh bìa. */
    // Đặt một ảnh trong dải ảnh làm ảnh bìa
    private fun useAsCover(uri: String) {
        selectedImageUriString = uri
        refreshCover()
        Toast.makeText(this, "Đã đặt làm ảnh bìa", Toast.LENGTH_SHORT).show()
    }

    // Vẽ lại khung ảnh bìa theo ảnh đang chọn
    private fun refreshCover() {
        frameCoverTile.setBackgroundResource(FoodStyle.tileFor(etAddCategory.text.toString()))
        val bitmap = selectedImageUriString.takeIf { it.isNotBlank() }?.let {
            FoodStyle.decodeScaled(this, Uri.parse(it), 1080)
        }
        if (selectedImageUriString.isNotBlank() && bitmap == null) {
            // Ảnh cũ không còn mở được (đã xóa khỏi máy hoặc mất quyền đọc)
            Toast.makeText(this, "Không mở được ảnh bìa cũ, hãy chọn lại ảnh", Toast.LENGTH_SHORT).show()
            selectedImageUriString = ""
        }
        ivAddRecipePhoto.setImageBitmap(bitmap)
        ivAddRecipePhoto.visibility = if (bitmap != null) View.VISIBLE else View.GONE
        layoutCoverEmpty.visibility = if (bitmap != null) View.GONE else View.VISIBLE
        btnRemoveCoverPhoto.visibility = if (bitmap != null) View.VISIBLE else View.GONE
        btnPickRecipePhoto.text = if (bitmap != null) "📷 Đổi ảnh bìa" else "📷 Chọn ảnh bìa"
    }

    // Vẽ lại dải ảnh và số ảnh đã chọn
    private fun refreshGallery() {
        galleryAdapter.submit(galleryUris.toList())
        rvAddGallery.visibility = if (galleryUris.isEmpty()) View.GONE else View.VISIBLE
        btnAddGalleryImages.text =
            if (galleryUris.isEmpty()) "➕ Chọn nhiều ảnh"
            else "➕ Thêm ảnh (${galleryUris.size}/$MAX_GALLERY) · chạm ảnh để đặt làm bìa"
    }

    // Hiện video đang chọn (tên file) hoặc nút chọn video
    private fun refreshVideo() {
        val hasVideo = selectedVideoUri.isNotEmpty()
        layoutSelectedVideo.visibility = if (hasVideo) View.VISIBLE else View.GONE
        btnPickVideo.text = if (hasVideo) "📹 Đổi video khác" else "📹 Chọn video từ máy"
        if (hasVideo) tvSelectedVideo.text = "▶  ${displayName(Uri.parse(selectedVideoUri))}"
    }

    // Lấy tên file của video để hiển thị
    private fun displayName(uri: Uri): String = runCatching {
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull() ?: "Video đã chọn"

    // Kiểm tra dữ liệu nhập rồi thêm công thức mới hoặc lưu thay đổi
    private fun saveRecipe() {
        val title = etAddTitle.text.toString().trim()
        val description = etAddDescription.text.toString().trim()
        val category = etAddCategory.text.toString().trim().ifBlank { "Món chính" }
        val totalTime = etAddPrepTime.text.toString().trim().toIntOrNull() ?: 15
        val ingredients = etAddIngredients.text.toString().trim()
        val instructions = etAddInstructions.text.toString().trim()
        val videoUrl = RecipeMedia.normalizeLink(etVideoUrl.text.toString())

        if (title.isBlank()) {
            etAddTitle.error = "Vui lòng nhập tên món ăn"
            etAddTitle.requestFocus()
            return
        }
        if (ingredients.isBlank()) {
            etAddIngredients.error = "Vui lòng nhập nguyên liệu"
            etAddIngredients.requestFocus()
            return
        }
        if (!RecipeMedia.isValidLink(videoUrl)) {
            etVideoUrl.error = "Link video không hợp lệ"
            etVideoUrl.requestFocus()
            return
        }

        // Không chọn ảnh bìa thì lấy ảnh phụ đầu tiên làm bìa
        val cover = selectedImageUriString.ifBlank { galleryUris.firstOrNull().orEmpty() }
        val original = editingRecipe

        if (original != null) {
            val oldTotal = original.prepTimeMinutes + original.cookTimeMinutes
            val updated = original.copy(
                title = title,
                description = description.ifBlank { original.description },
                category = category,
                // Giữ cách chia sơ chế/nấu cũ nếu tổng thời gian không đổi
                prepTimeMinutes = if (totalTime == oldTotal) original.prepTimeMinutes else totalTime / 2,
                cookTimeMinutes = if (totalTime == oldTotal) original.cookTimeMinutes else totalTime - totalTime / 2,
                ingredients = ingredients,
                instructions = instructions.ifBlank { original.instructions },
                iconEmoji = selectedEmoji,
                imageUrl = cover,
                galleryImages = RecipeMedia.joinGallery(galleryUris),
                videoUri = selectedVideoUri,
                videoUrl = videoUrl
            )
            viewModel.updateRecipe(updated)
            Toast.makeText(this, "✅ Đã lưu thay đổi!", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val newRecipe = RecipeEntity(
            title = title,
            description = description.ifBlank { "Công thức do ${sessionManager.getFullName()} đăng tải" },
            category = category,
            prepTimeMinutes = totalTime / 2,
            cookTimeMinutes = totalTime - totalTime / 2,
            servings = 2,
            calories = 280,
            difficulty = "Dễ",
            ingredients = ingredients,
            instructions = instructions.ifBlank { "Các bước nấu ăn đơn giản" },
            iconEmoji = selectedEmoji,
            imageUrl = cover,
            galleryImages = RecipeMedia.joinGallery(galleryUris),
            videoUri = selectedVideoUri,
            videoUrl = videoUrl,
            authorId = sessionManager.getUserId(),
            authorName = sessionManager.getFullName(),
            authorAvatar = sessionManager.getAvatar(),
            isPublic = true,
            likeCount = 0,
            isFavorite = false,
            isAiGenerated = false
        )

        viewModel.insertRecipe(newRecipe)
        Toast.makeText(this, "✅ Đã đăng công thức mới lên diễn đàn!", Toast.LENGTH_SHORT).show()
        finish()
    }

    companion object {
        const val EXTRA_RECIPE_ID = "RECIPE_ID"
        private const val MAX_GALLERY = 10
    }
}
