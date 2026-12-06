package com.example.smart_cooking.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val category: String, // "Món chính", "Món xào", "Món canh", "Món chay", "Tráng miệng", "Ăn kiêng"
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val servings: Int = 2,
    val calories: Int = 250,
    val difficulty: String = "Dễ", // "Dễ", "Trung bình", "Khó"
    val ingredients: String,
    val instructions: String,
    val iconEmoji: String = "🍲",
    val imageUrl: String = "",
    val authorId: Int = 1,
    val authorName: String = "Đầu bếp Smart Cooking",
    val authorAvatar: String = "👨‍🍳",
    val isPublic: Boolean = true,
    val likeCount: Int = 0,
    val isFavorite: Boolean = false,
    val isAiGenerated: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
