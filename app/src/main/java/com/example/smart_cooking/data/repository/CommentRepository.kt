package com.example.smart_cooking.data.repository

import com.example.smart_cooking.data.local.dao.CommentDao
import com.example.smart_cooking.data.local.entity.CommentEntity
import kotlinx.coroutines.flow.Flow

class CommentRepository(private val commentDao: CommentDao) {

    fun getCommentsByRecipeId(recipeId: Int): Flow<List<CommentEntity>> {
        return commentDao.getCommentsByRecipeId(recipeId)
    }

    suspend fun addComment(comment: CommentEntity): Long {
        return commentDao.insertComment(comment)
    }

    suspend fun getAverageRating(recipeId: Int): Double {
        return commentDao.getAverageRatingForRecipe(recipeId) ?: 5.0
    }
}
