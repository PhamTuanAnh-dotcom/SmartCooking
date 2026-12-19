package com.example.smart_cooking.ui.recipe

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smart_cooking.data.local.database.SmartCookingDatabase
import com.example.smart_cooking.data.local.entity.RecipeEntity
import com.example.smart_cooking.data.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RecipeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RecipeRepository
    private val selectedCategory = MutableStateFlow("Tất cả")
    private val searchQuery = MutableStateFlow("")

    val recipes: StateFlow<List<RecipeEntity>>
    private val _recipesState = MutableStateFlow<List<RecipeEntity>>(emptyList())

    init {
        val db = SmartCookingDatabase.getDatabase(application)
        repository = RecipeRepository(db.recipeDao())

        recipes = _recipesState

        viewModelScope.launch {
            repository.allRecipes.collect { list ->
                filterAndSearch(list, selectedCategory.value, searchQuery.value)
            }
        }
    }

    // Lọc danh sách công thức theo danh mục và từ khóa tìm kiếm
    private fun filterAndSearch(all: List<RecipeEntity>, category: String, query: String) {
        var filtered = all
        if (category == "Yêu thích") {
            filtered = filtered.filter { it.isFavorite }
        } else if (category != "Tất cả") {
            filtered = filtered.filter { it.category.equals(category, ignoreCase = true) }
        }

        if (query.isNotBlank()) {
            val q = query.lowercase().trim()
            filtered = filtered.filter {
                it.title.lowercase().contains(q) || it.ingredients.lowercase().contains(q)
            }
        }
        _recipesState.value = filtered
    }

    // Đổi danh mục đang lọc và lọc lại danh sách
    fun setCategory(category: String) {
        selectedCategory.value = category
        viewModelScope.launch {
            repository.allRecipes.collect { list ->
                filterAndSearch(list, category, searchQuery.value)
            }
        }
    }

    // Đổi từ khóa tìm kiếm và lọc lại danh sách
    fun setSearchQuery(query: String) {
        searchQuery.value = query
        viewModelScope.launch {
            repository.allRecipes.collect { list ->
                filterAndSearch(list, selectedCategory.value, query)
            }
        }
    }

    // Đảo trạng thái yêu thích của công thức
    fun toggleFavorite(recipe: RecipeEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(recipe.id, recipe.isFavorite)
        }
    }

    // Thêm công thức mới vào database
    fun insertRecipe(recipe: RecipeEntity) {
        viewModelScope.launch {
            repository.insertRecipe(recipe)
        }
    }

    // Lưu thay đổi của công thức đã có
    fun updateRecipe(recipe: RecipeEntity) {
        viewModelScope.launch {
            repository.updateRecipe(recipe)
        }
    }

    // Xóa công thức
    fun deleteRecipe(recipe: RecipeEntity) {
        viewModelScope.launch {
            repository.deleteRecipe(recipe)
        }
    }
}
