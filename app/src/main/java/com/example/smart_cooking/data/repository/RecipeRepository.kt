package com.example.smart_cooking.data.repository

import com.example.smart_cooking.data.local.dao.RecipeDao
import com.example.smart_cooking.data.local.entity.RecipeEntity
import kotlinx.coroutines.flow.Flow

class RecipeRepository(private val recipeDao: RecipeDao) {

    val allRecipes: Flow<List<RecipeEntity>> = recipeDao.getAllRecipes()
    val favoriteRecipes: Flow<List<RecipeEntity>> = recipeDao.getFavoriteRecipes()
    val aiGeneratedRecipes: Flow<List<RecipeEntity>> = recipeDao.getAiGeneratedRecipes()

    fun getRecipesByCategory(category: String): Flow<List<RecipeEntity>> {
        return if (category == "Tất cả") {
            recipeDao.getAllRecipes()
        } else if (category == "Yêu thích") {
            recipeDao.getFavoriteRecipes()
        } else {
            recipeDao.getRecipesByCategory(category)
        }
    }

    fun getRecipesByAuthor(userId: Int): Flow<List<RecipeEntity>> {
        return recipeDao.getRecipesByAuthor(userId)
    }

    fun searchRecipes(query: String): Flow<List<RecipeEntity>> {
        return recipeDao.searchRecipes(query)
    }

    suspend fun getRecipeById(id: Int): RecipeEntity? {
        return recipeDao.getRecipeById(id)
    }

    suspend fun insertRecipe(recipe: RecipeEntity): Long {
        return recipeDao.insertRecipe(recipe)
    }

    suspend fun updateRecipe(recipe: RecipeEntity) {
        recipeDao.updateRecipe(recipe)
    }

    suspend fun deleteRecipe(recipe: RecipeEntity) {
        recipeDao.deleteRecipe(recipe)
    }

    suspend fun toggleFavorite(id: Int, currentFavorite: Boolean) {
        recipeDao.updateFavorite(id, !currentFavorite)
    }
}
