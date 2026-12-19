package com.example.smart_cooking.data.local.dao

import androidx.room.*
import com.example.smart_cooking.data.local.entity.LikeEntity

@Dao
interface LikeDao {

    // Kiểm tra người dùng đã thích món này chưa
    @Query("SELECT EXISTS(SELECT 1 FROM likes WHERE recipeId = :recipeId AND userId = :userId)")
    suspend fun hasUserLiked(recipeId: Int, userId: Int): Boolean

    // Ghi nhận một lượt thích
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLike(like: LikeEntity): Long

    // Bỏ lượt thích của người dùng với món
    @Query("DELETE FROM likes WHERE recipeId = :recipeId AND userId = :userId")
    suspend fun deleteLike(recipeId: Int, userId: Int)

    // Đếm số lượt thích của một món
    @Query("SELECT COUNT(*) FROM likes WHERE recipeId = :recipeId")
    suspend fun getLikeCountForRecipe(recipeId: Int): Int
}
