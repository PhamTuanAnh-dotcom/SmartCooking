package com.example.smart_cooking.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shopping_items")
data class ShoppingItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val quantity: String = "1",
    val category: String = "Nguyên liệu",
    val isChecked: Boolean = false,
    val recipeId: Int? = null,
    val createdAt: Long = System.currentTimeMillis()
)
