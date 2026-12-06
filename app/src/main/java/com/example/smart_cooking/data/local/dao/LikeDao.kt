package com.example.smart_cooking.data.local.dao

import androidx.room.*
import com.example.smart_cooking.data.local.entity.LikeEntity

@Dao
interface LikeDao {

    @Query("SELECT EXISTS(SELECT 1 FROM likes WHERE recipeId = :recipeId AND userId = :userId)")
    suspend fun hasUserLiked(recipeId: Int, userId: Int): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLike(like: LikeEntity): Long

    @Query("DELETE FROM likes WHERE recipeId = :recipeId AND userId = :userId")
    suspend fun deleteLike(recipeId: Int, userId: Int)

    @Query("SELECT COUNT(*) FROM likes WHERE recipeId = :recipeId")
    suspend fun getLikeCountForRecipe(recipeId: Int): Int
}
