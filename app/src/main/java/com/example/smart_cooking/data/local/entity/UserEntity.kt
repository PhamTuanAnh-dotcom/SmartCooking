package com.example.smart_cooking.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val email: String,
    val passwordHash: String,
    val fullName: String,
    val avatarUri: String = "",
    val role: String = "USER", // "USER" hoặc "ADMIN"
    val isLocked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
