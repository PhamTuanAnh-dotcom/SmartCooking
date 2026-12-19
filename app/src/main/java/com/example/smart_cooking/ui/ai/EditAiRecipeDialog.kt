package com.example.smart_cooking.ui.ai

import android.content.Context
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import com.example.smart_cooking.ai.AiRecipeSuggestion
import com.example.smart_cooking.databinding.DialogEditAiRecipeBinding

class EditAiRecipeDialog(
    private val context: Context,
    private val currentSuggestion: AiRecipeSuggestion,
    private val onConfirmEdit: (AiRecipeSuggestion) -> Unit
) {

    // Mở hộp thoại cho người dùng chỉnh sửa công thức AI gợi ý trước khi lưu
    fun show() {
        val binding = DialogEditAiRecipeBinding.inflate(LayoutInflater.from(context))

        binding.etEditTitle.setText(currentSuggestion.title)
        binding.etEditCategory.setText(currentSuggestion.category)
        binding.etEditPrepTime.setText("${currentSuggestion.prepTimeMinutes + currentSuggestion.cookTimeMinutes}")
        binding.etEditIngredients.setText(currentSuggestion.ingredients)
        binding.etEditInstructions.setText(currentSuggestion.instructions)

        AlertDialog.Builder(context)
            .setView(binding.root)
            .setPositiveButton("Lưu chỉnh sửa") { dialog, _ ->
                val newTitle = binding.etEditTitle.text.toString().trim().ifBlank { currentSuggestion.title }
                val newCategory = binding.etEditCategory.text.toString().trim().ifBlank { currentSuggestion.category }
                val newPrepTime = binding.etEditPrepTime.text.toString().toIntOrNull() ?: 15
                val newIngredients = binding.etEditIngredients.text.toString().trim().ifBlank { currentSuggestion.ingredients }
                val newInstructions = binding.etEditInstructions.text.toString().trim().ifBlank { currentSuggestion.instructions }

                val updatedSuggestion = currentSuggestion.copy(
                    title = newTitle,
                    category = newCategory,
                    prepTimeMinutes = newPrepTime / 2,
                    cookTimeMinutes = newPrepTime / 2,
                    ingredients = newIngredients,
                    instructions = newInstructions
                )

                onConfirmEdit(updatedSuggestion)
                dialog.dismiss()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
