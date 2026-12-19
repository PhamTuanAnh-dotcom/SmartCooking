package com.example.smart_cooking.data.repository

import com.example.smart_cooking.data.local.dao.CommentDao
import com.example.smart_cooking.data.local.dao.LikeDao
import com.example.smart_cooking.data.local.dao.RecipeDao
import com.example.smart_cooking.data.local.entity.CommentEntity
import com.example.smart_cooking.data.local.entity.LikeEntity
import com.example.smart_cooking.data.local.entity.RecipeEntity
import kotlinx.coroutines.flow.Flow

class CommunityRepository(
    private val recipeDao: RecipeDao,
    private val commentDao: CommentDao,
    private val likeDao: LikeDao
) {

    val publicFeed: Flow<List<RecipeEntity>> = recipeDao.getPublicCommunityRecipes()

    // Lấy bình luận của một bài đăng
    fun getComments(recipeId: Int): Flow<List<CommentEntity>> = commentDao.getCommentsByRecipeId(recipeId)

    // Thêm bình luận vào bài đăng
    suspend fun addComment(comment: CommentEntity) {
        commentDao.insertComment(comment)
    }

    // Thích hoặc bỏ thích bài đăng; trả true nếu sau đó là đang thích
    suspend fun toggleLike(recipeId: Int, userId: Int): Boolean {
        val alreadyLiked = likeDao.hasUserLiked(recipeId, userId)
        if (alreadyLiked) {
            likeDao.deleteLike(recipeId, userId)
            recipeDao.updateLikeCount(recipeId, -1)
            return false
        } else {
            likeDao.insertLike(LikeEntity(recipeId = recipeId, userId = userId))
            recipeDao.updateLikeCount(recipeId, 1)
            return true
        }
    }

    // Kiểm tra người dùng đã thích bài đăng chưa
    suspend fun isLikedByUser(recipeId: Int, userId: Int): Boolean {
        return likeDao.hasUserLiked(recipeId, userId)
    }

    // Xóa bài đăng nếu là tác giả hoặc admin; trả true nếu đã xóa
    suspend fun deleteRecipeIfAuthor(recipe: RecipeEntity, currentUserId: Int, isUserAdmin: Boolean): Boolean {
        if (recipe.authorId == currentUserId || isUserAdmin) {
            recipeDao.deleteRecipe(recipe)
            return true
        }
        return false
    }
}
