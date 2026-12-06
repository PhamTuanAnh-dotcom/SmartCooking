package com.example.smart_cooking.ui.recipe

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.smart_cooking.R
import com.example.smart_cooking.data.local.entity.RecipeEntity
import com.example.smart_cooking.data.local.session.SessionManager
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class AddEditRecipeActivity : AppCompatActivity() {

    private val viewModel: RecipeViewModel by viewModels()
    private lateinit var sessionManager: SessionManager
    private var selectedImageUriString = ""
    private var selectedEmoji = "🍳"

    private lateinit var ivAddRecipePhoto: ImageView
    private lateinit var tvSelectedEmojiDisplay: TextView

    // Image Picker Launcher for Recipe Photo
    private val getRecipePhotoLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUriString = uri.toString()
            ivAddRecipePhoto.setImageURI(uri)
            ivAddRecipePhoto.visibility = View.VISIBLE
            tvSelectedEmojiDisplay.visibility = View.GONE
            Toast.makeText(this, "📸 Đã chọn ảnh món ăn từ thư viện!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_recipe)

        sessionManager = SessionManager(applicationContext)

        val toolbarAdd: MaterialToolbar = findViewById(R.id.toolbarAdd)
        val btnSaveRecipe: MaterialButton = findViewById(R.id.btnSaveRecipe)
        val btnPickRecipePhoto: MaterialButton = findViewById(R.id.btnPickRecipePhoto)
        val chipGroupEmojis: ChipGroup = findViewById(R.id.chipGroupEmojis)

        ivAddRecipePhoto = findViewById(R.id.ivAddRecipePhoto)
        tvSelectedEmojiDisplay = findViewById(R.id.tvSelectedEmojiDisplay)

        toolbarAdd.setNavigationOnClickListener {
            finish()
        }

        btnPickRecipePhoto.setOnClickListener {
            getRecipePhotoLauncher.launch("image/*")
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

    private fun saveRecipe() {
        val etAddTitle: EditText = findViewById(R.id.etAddTitle)
        val etAddDescription: EditText = findViewById(R.id.etAddDescription)
        val etAddCategory: EditText = findViewById(R.id.etAddCategory)
        val etAddPrepTime: EditText = findViewById(R.id.etAddPrepTime)
        val etAddIngredients: EditText = findViewById(R.id.etAddIngredients)
        val etAddInstructions: EditText = findViewById(R.id.etAddInstructions)

        val title = etAddTitle.text.toString().trim()
        val description = etAddDescription.text.toString().trim()
        val category = etAddCategory.text.toString().trim().ifBlank { "Món chính" }
        val prepTimeStr = etAddPrepTime.text.toString().trim()
        val ingredients = etAddIngredients.text.toString().trim()
        val instructions = etAddInstructions.text.toString().trim()

        if (title.isBlank()) {
            Toast.makeText(this, "Vui lòng nhập tên món ăn", Toast.LENGTH_SHORT).show()
            return
        }

        if (ingredients.isBlank()) {
            Toast.makeText(this, "Vui lòng nhập nguyên liệu", Toast.LENGTH_SHORT).show()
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
            imageUrl = selectedImageUriString,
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
}
