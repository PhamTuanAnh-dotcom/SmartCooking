package com.example.smart_cooking.data.local.dao

import androidx.room.*
import com.example.smart_cooking.data.local.entity.CommentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CommentDao {

    @Query("SELECT * FROM comments WHERE recipeId = :recipeId ORDER BY createdAt DESC")
    fun getCommentsByRecipeId(recipeId: Int): Flow<List<CommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity): Long

    @Query("SELECT AVG(ratingScore) FROM comments WHERE recipeId = :recipeId")
    suspend fun getAverageRatingForRecipe(recipeId: Int): Double?
}
