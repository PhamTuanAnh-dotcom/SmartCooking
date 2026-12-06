package com.example.smart_cooking.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val recipeId: Int,
    val userName: String,
    val commentText: String,
    val ratingScore: Int = 5,
    val createdAt: Long = System.currentTimeMillis()
)
