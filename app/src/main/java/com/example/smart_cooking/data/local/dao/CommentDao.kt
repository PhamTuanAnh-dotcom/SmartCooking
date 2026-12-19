package com.example.smart_cooking.data.local.dao

import androidx.room.*
import com.example.smart_cooking.data.local.entity.CommentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CommentDao {

    // Lấy bình luận của một món, mới nhất trước, tự cập nhật khi có bình luận mới
    @Query("SELECT * FROM comments WHERE recipeId = :recipeId ORDER BY createdAt DESC")
    fun getCommentsByRecipeId(recipeId: Int): Flow<List<CommentEntity>>

    // Lưu một bình luận mới
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity): Long

    // Tính điểm đánh giá sao trung bình của một món
    @Query("SELECT AVG(ratingScore) FROM comments WHERE recipeId = :recipeId")
    suspend fun getAverageRatingForRecipe(recipeId: Int): Double?
}
