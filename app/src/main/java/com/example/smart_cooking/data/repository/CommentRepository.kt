package com.example.smart_cooking.data.repository

import com.example.smart_cooking.data.local.dao.CommentDao
import com.example.smart_cooking.data.local.entity.CommentEntity
import kotlinx.coroutines.flow.Flow

class CommentRepository(private val commentDao: CommentDao) {

    // Lấy bình luận của một món
    fun getCommentsByRecipeId(recipeId: Int): Flow<List<CommentEntity>> {
        return commentDao.getCommentsByRecipeId(recipeId)
    }

    // Thêm bình luận mới
    suspend fun addComment(comment: CommentEntity): Long {
        return commentDao.insertComment(comment)
    }

    // Lấy điểm đánh giá trung bình, trả 0 nếu chưa có bình luận
    suspend fun getAverageRating(recipeId: Int): Double {
        return commentDao.getAverageRatingForRecipe(recipeId) ?: 5.0
    }
}
