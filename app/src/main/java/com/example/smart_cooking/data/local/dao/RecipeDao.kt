package com.example.smart_cooking.data.local.dao

import androidx.room.*
import com.example.smart_cooking.data.local.entity.RecipeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {

    // Lấy tất cả công thức, nhiều lượt thích và yêu thích lên trước
    @Query("SELECT * FROM recipes ORDER BY likeCount DESC, isFavorite DESC, createdAt DESC")
    fun getAllRecipes(): Flow<List<RecipeEntity>>

    // Lấy các công thức công khai để hiện ở tab Cộng đồng
    @Query("SELECT * FROM recipes WHERE isPublic = 1 ORDER BY likeCount DESC, createdAt DESC")
    fun getPublicCommunityRecipes(): Flow<List<RecipeEntity>>

    // Lấy các công thức đã đánh dấu yêu thích
    @Query("SELECT * FROM recipes WHERE isFavorite = 1 ORDER BY likeCount DESC, createdAt DESC")
    fun getFavoriteRecipes(): Flow<List<RecipeEntity>>

    // Lấy công thức theo danh mục (Món chính, Món canh…)
    @Query("SELECT * FROM recipes WHERE category = :category ORDER BY likeCount DESC, createdAt DESC")
    fun getRecipesByCategory(category: String): Flow<List<RecipeEntity>>

    // Lấy công thức do một người dùng đăng, mới nhất trước
    @Query("SELECT * FROM recipes WHERE authorId = :userId ORDER BY createdAt DESC")
    fun getRecipesByAuthor(userId: Int): Flow<List<RecipeEntity>>

    // Tìm công thức có tên hoặc nguyên liệu chứa từ khóa
    @Query("SELECT * FROM recipes WHERE title LIKE '%' || :query || '%' OR ingredients LIKE '%' || :query || '%' ORDER BY likeCount DESC, isFavorite DESC, createdAt DESC")
    fun searchRecipes(query: String): Flow<List<RecipeEntity>>

    // Lấy một công thức theo id
    @Query("SELECT * FROM recipes WHERE id = :id")
    suspend fun getRecipeById(id: Int): RecipeEntity?

    // Lấy các công thức do AI tạo
    @Query("SELECT * FROM recipes WHERE isAiGenerated = 1 ORDER BY createdAt DESC")
    fun getAiGeneratedRecipes(): Flow<List<RecipeEntity>>

    // Thêm (hoặc ghi đè nếu trùng id) một công thức
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: RecipeEntity): Long

    // Thêm nhiều công thức một lúc
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(recipes: List<RecipeEntity>)

    // Cập nhật nội dung một công thức đã có
    @Update
    suspend fun updateRecipe(recipe: RecipeEntity)

    // Xóa một công thức
    @Delete
    suspend fun deleteRecipe(recipe: RecipeEntity)

    // Đặt hoặc bỏ trạng thái yêu thích của công thức
    @Query("UPDATE recipes SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Int, isFavorite: Boolean)

    // Tăng hoặc giảm số lượt thích của công thức
    @Query("UPDATE recipes SET likeCount = likeCount + :delta WHERE id = :id")
    suspend fun updateLikeCount(id: Int, delta: Int)

    // Đếm tổng số công thức
    @Query("SELECT COUNT(*) FROM recipes")
    suspend fun getRecipeCount(): Int
}
