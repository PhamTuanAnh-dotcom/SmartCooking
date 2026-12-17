package com.example.smart_cooking.ui.recipe

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.smart_cooking.R
import com.example.smart_cooking.data.local.entity.RecipeEntity
import com.example.smart_cooking.data.local.session.SessionManager
import com.example.smart_cooking.ui.common.GalleryAdapter
import com.example.smart_cooking.ui.common.RecipeMedia
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class AddEditRecipeActivity : AppCompatActivity() {

    private val viewModel: RecipeViewModel by viewModels()
    private lateinit var sessionManager: SessionManager
    private var selectedImageUriString = ""
    private var selectedEmoji = "🍳"
    private val galleryUris = mutableListOf<String>()
    private var selectedVideoUri = ""

    private lateinit var ivAddRecipePhoto: ImageView
    private lateinit var tvSelectedEmojiDisplay: TextView
    private lateinit var rvAddGallery: RecyclerView
    private lateinit var galleryAdapter: GalleryAdapter
    private lateinit var layoutSelectedVideo: LinearLayout
    private lateinit var tvSelectedVideo: TextView
    private lateinit var btnPickVideo: MaterialButton

    // OpenDocument cho phép giữ quyền đọc lâu dài, ảnh vẫn hiện sau khi mở lại app
    private val getRecipePhotoLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            RecipeMedia.keepReadPermission(this, uri)
            selectedImageUriString = uri.toString()
            ivAddRecipePhoto.setImageURI(uri)
            ivAddRecipePhoto.visibility = View.VISIBLE
            tvSelectedEmojiDisplay.visibility = View.GONE
            Toast.makeText(this, "📸 Đã chọn ảnh món ăn từ thư viện!", Toast.LENGTH_SHORT).show()
        }
    }

    private val pickGalleryLauncher = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        val fresh = uris.map { it.toString() }.filter { it !in galleryUris }
        if (fresh.isEmpty()) return@registerForActivityResult
        val room = MAX_GALLERY - galleryUris.size
        if (room <= 0) {
            Toast.makeText(this, "Tối đa $MAX_GALLERY ảnh mỗi món", Toast.LENGTH_SHORT).show()
            return@registerForActivityResult
        }
        val added = fresh.take(room)
        added.forEach { RecipeMedia.keepReadPermission(this, Uri.parse(it)) }
        galleryUris.addAll(added)
        refreshGallery()
        if (fresh.size > room) {
            Toast.makeText(this, "Chỉ thêm $room ảnh, tối đa $MAX_GALLERY ảnh mỗi món", Toast.LENGTH_SHORT).show()
        }
    }

    private val pickVideoLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            RecipeMedia.keepReadPermission(this, uri)
            selectedVideoUri = uri.toString()
            refreshVideo()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_recipe)

        sessionManager = SessionManager(applicationContext)

        val toolbarAdd: MaterialToolbar = findViewById(R.id.toolbarAdd)
        val btnSaveRecipe: MaterialButton = findViewById(R.id.btnSaveRecipe)
        val btnPickRecipePhoto: MaterialButton = findViewById(R.id.btnPickRecipePhoto)
        val btnAddGalleryImages: MaterialButton = findViewById(R.id.btnAddGalleryImages)
        val btnRemoveVideo: MaterialButton = findViewById(R.id.btnRemoveVideo)
        val chipGroupEmojis: ChipGroup = findViewById(R.id.chipGroupEmojis)

        ivAddRecipePhoto = findViewById(R.id.ivAddRecipePhoto)
        tvSelectedEmojiDisplay = findViewById(R.id.tvSelectedEmojiDisplay)
        rvAddGallery = findViewById(R.id.rvAddGallery)
        layoutSelectedVideo = findViewById(R.id.layoutSelectedVideo)
        tvSelectedVideo = findViewById(R.id.tvSelectedVideo)
        btnPickVideo = findViewById(R.id.btnPickVideo)

        galleryAdapter = GalleryAdapter(
            removable = true,
            onRemove = { position ->
                galleryUris.removeAt(position)
                refreshGallery()
            }
        )
        rvAddGallery.adapter = galleryAdapter

        toolbarAdd.setNavigationOnClickListener {
            finish()
        }

        btnPickRecipePhoto.setOnClickListener {
            getRecipePhotoLauncher.launch(arrayOf("image/*"))
        }

        btnAddGalleryImages.setOnClickListener {
            pickGalleryLauncher.launch(arrayOf("image/*"))
        }

        btnPickVideo.setOnClickListener {
            pickVideoLauncher.launch(arrayOf("video/*"))
        }

        btnRemoveVideo.setOnClickListener {
            selectedVideoUri = ""
            refreshVideo()
        }

        chipGroupEmojis.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val chip = findViewById<Chip>(checkedId)
            if (chip != null) {
                // Extract emoji character from chip text
                val fullText = chip.text.toString()
                selectedEmoji = fullText.split(" ").firstOrNull() ?: "🍳"
                tvSelectedEmojiDisplay.text = selectedEmoji
            }
        }

        btnSaveRecipe.setOnClickListener {
            saveRecipe()
        }
    }

    private fun refreshGallery() {
        galleryAdapter.submit(galleryUris.toList())
        rvAddGallery.visibility = if (galleryUris.isEmpty()) View.GONE else View.VISIBLE
        findViewById<MaterialButton>(R.id.btnAddGalleryImages).text =
            if (galleryUris.isEmpty()) "➕ Chọn nhiều ảnh"
            else "➕ Thêm ảnh (${galleryUris.size}/$MAX_GALLERY)"
    }

    private fun refreshVideo() {
        val hasVideo = selectedVideoUri.isNotEmpty()
        layoutSelectedVideo.visibility = if (hasVideo) View.VISIBLE else View.GONE
        btnPickVideo.text = if (hasVideo) "📹 Đổi video khác" else "📹 Chọn video từ máy"
        if (hasVideo) tvSelectedVideo.text = "▶  ${displayName(Uri.parse(selectedVideoUri))}"
    }

    private fun displayName(uri: Uri): String = runCatching {
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull() ?: "Video đã chọn"

    private fun saveRecipe() {
        val etAddTitle: EditText = findViewById(R.id.etAddTitle)
        val etAddDescription: EditText = findViewById(R.id.etAddDescription)
        val etAddCategory: EditText = findViewById(R.id.etAddCategory)
        val etAddPrepTime: EditText = findViewById(R.id.etAddPrepTime)
        val etAddIngredients: EditText = findViewById(R.id.etAddIngredients)
        val etAddInstructions: EditText = findViewById(R.id.etAddInstructions)
        val etVideoUrl: EditText = findViewById(R.id.etVideoUrl)

        val title = etAddTitle.text.toString().trim()
        val description = etAddDescription.text.toString().trim()
        val category = etAddCategory.text.toString().trim().ifBlank { "Món chính" }
        val prepTimeStr = etAddPrepTime.text.toString().trim()
        val ingredients = etAddIngredients.text.toString().trim()
        val instructions = etAddInstructions.text.toString().trim()
        val videoUrl = RecipeMedia.normalizeLink(etVideoUrl.text.toString())

        if (title.isBlank()) {
            Toast.makeText(this, "Vui lòng nhập tên món ăn", Toast.LENGTH_SHORT).show()
            return
        }

        if (ingredients.isBlank()) {
            Toast.makeText(this, "Vui lòng nhập nguyên liệu", Toast.LENGTH_SHORT).show()
            return
        }

        if (!RecipeMedia.isValidLink(videoUrl)) {
            etVideoUrl.error = "Link video không hợp lệ"
            etVideoUrl.requestFocus()
            return
        }

        val prepTime = prepTimeStr.toIntOrNull() ?: 15

        val newRecipe = RecipeEntity(
            title = title,
            description = if (description.isBlank()) "Công thức do ${sessionManager.getFullName()} đăng tải" else description,
            category = category,
            prepTimeMinutes = prepTime / 2,
            cookTimeMinutes = prepTime / 2,
            servings = 2,
            calories = 280,
            difficulty = "Dễ",
            ingredients = ingredients,
            instructions = if (instructions.isBlank()) "Các bước nấu ăn đơn giản" else instructions,
            iconEmoji = selectedEmoji,
            // Không chọn ảnh bìa thì lấy ảnh phụ đầu tiên làm bìa
            imageUrl = selectedImageUriString.ifBlank { galleryUris.firstOrNull().orEmpty() },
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
        private const val MAX_GALLERY = 10
    }
}
