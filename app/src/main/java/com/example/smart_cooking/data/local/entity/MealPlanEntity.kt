package com.example.smart_cooking.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meal_plans")
data class MealPlanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val dayOfWeek: String, // "Thứ 2", "Thứ 3", ... "Chủ Nhật"
    val mealType: String, // "Bữa Sáng", "Bữa Trưa", "Bữa Tối"
    val recipeId: Int,
    val recipeTitle: String,
    val iconEmoji: String = "🍲"
)
