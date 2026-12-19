package com.example.smart_cooking.ui.ai

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smart_cooking.ai.AiRecipeSuggestion
import com.example.smart_cooking.ai.SmartAiEngine
import com.example.smart_cooking.data.local.database.SmartCookingDatabase
import com.example.smart_cooking.data.local.entity.AiEvaluationLogEntity
import com.example.smart_cooking.data.local.entity.RecipeEntity
import com.example.smart_cooking.data.repository.AiEvaluationRepository
import com.example.smart_cooking.data.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AiSuggestViewModel(application: Application) : AndroidViewModel(application) {

    private val recipeRepo: RecipeRepository
    private val aiLogRepo: AiEvaluationRepository
    private val aiEngine = SmartAiEngine()

    private val _aiResult = MutableStateFlow<AiRecipeSuggestion?>(null)
    val aiResult: StateFlow<AiRecipeSuggestion?> = _aiResult

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage

    init {
        val db = SmartCookingDatabase.getDatabase(application)
        recipeRepo = RecipeRepository(db.recipeDao())
        aiLogRepo = AiEvaluationRepository(db.aiEvaluationDao())
    }

    // Gọi AI gợi ý công thức từ nguyên liệu và lưu kết quả vào nhật ký đánh giá
    fun generateAiSuggestion(inputIngredients: String, requirement: String) {
        if (inputIngredients.isBlank()) {
            _statusMessage.value = "Vui lòng chọn hoặc nhập nguyên liệu sẵn có!"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _statusMessage.value = null

            val suggestion = aiEngine.generateRecipeSuggestion(inputIngredients, requirement)
            _aiResult.value = suggestion
            _isLoading.value = false

            // Automatically log AI evaluation execution into Room DB
            val evalLog = AiEvaluationLogEntity(
                scenarioName = "Gợi ý người dùng live",
                inputIngredients = inputIngredients,
                userRequirement = requirement.ifBlank { "Mặc định" },
                outputTitle = suggestion.title,
                matchPercentage = suggestion.matchPercentage,
                latencyMs = suggestion.latencyMs,
                isApproved = true,
                evaluationNotes = "Khớp ${suggestion.matchPercentage}%. Độ trễ ${suggestion.latencyMs}ms. ${suggestion.healthTip}"
            )
            aiLogRepo.insertLog(evalLog)
        }
    }

    // Thay kết quả gợi ý hiện tại bằng bản người dùng đã chỉnh sửa
    fun updateCurrentAiResult(updated: AiRecipeSuggestion) {
        _aiResult.value = updated
    }

    // Lưu công thức AI gợi ý vào danh sách công thức
    fun saveAiRecipeToDatabase(suggestion: AiRecipeSuggestion) {
        viewModelScope.launch {
            val recipe = RecipeEntity(
                title = suggestion.title,
                description = suggestion.description,
                category = suggestion.category,
                prepTimeMinutes = suggestion.prepTimeMinutes,
                cookTimeMinutes = suggestion.cookTimeMinutes,
                servings = 2,
                calories = suggestion.calories,
                difficulty = suggestion.difficulty,
                ingredients = suggestion.ingredients,
                instructions = suggestion.instructions,
                iconEmoji = suggestion.iconEmoji,
                isFavorite = false,
                isAiGenerated = true
            )
            recipeRepo.insertRecipe(recipe)
            _statusMessage.value = "✅ Đã lưu công thức '${suggestion.title}' vào Room DB thành công!"
        }
    }

    // Xóa thông báo trạng thái sau khi đã hiển thị
    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
