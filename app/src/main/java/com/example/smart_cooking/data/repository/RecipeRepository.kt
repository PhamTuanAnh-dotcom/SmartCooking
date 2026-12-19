package com.example.smart_cooking.data.repository

import com.example.smart_cooking.data.local.dao.RecipeDao
import com.example.smart_cooking.data.local.entity.RecipeEntity
import kotlinx.coroutines.flow.Flow

class RecipeRepository(private val recipeDao: RecipeDao) {

    val allRecipes: Flow<List<RecipeEntity>> = recipeDao.getAllRecipes()
    val favoriteRecipes: Flow<List<RecipeEntity>> = recipeDao.getFavoriteRecipes()
    val aiGeneratedRecipes: Flow<List<RecipeEntity>> = recipeDao.getAiGeneratedRecipes()

    // Lấy công thức theo bộ lọc: Tất cả, Yêu thích hoặc một danh mục
    fun getRecipesByCategory(category: String): Flow<List<RecipeEntity>> {
        return if (category == "Tất cả") {
            recipeDao.getAllRecipes()
        } else if (category == "Yêu thích") {
            recipeDao.getFavoriteRecipes()
        } else {
            recipeDao.getRecipesByCategory(category)
        }
    }

    // Lấy công thức do một người dùng đăng
    fun getRecipesByAuthor(userId: Int): Flow<List<RecipeEntity>> {
        return recipeDao.getRecipesByAuthor(userId)
    }

    // Tìm công thức theo tên hoặc nguyên liệu
    fun searchRecipes(query: String): Flow<List<RecipeEntity>> {
        return recipeDao.searchRecipes(query)
    }

    // Lấy một công thức theo id
    suspend fun getRecipeById(id: Int): RecipeEntity? {
        return recipeDao.getRecipeById(id)
    }

    // Thêm công thức mới
    suspend fun insertRecipe(recipe: RecipeEntity): Long {
        return recipeDao.insertRecipe(recipe)
    }

    // Lưu thay đổi của công thức
    suspend fun updateRecipe(recipe: RecipeEntity) {
        recipeDao.updateRecipe(recipe)
    }

    // Xóa công thức
    suspend fun deleteRecipe(recipe: RecipeEntity) {
        recipeDao.deleteRecipe(recipe)
    }

    // Đảo trạng thái yêu thích của công thức
    suspend fun toggleFavorite(id: Int, currentFavorite: Boolean) {
        recipeDao.updateFavorite(id, !currentFavorite)
    }
}
