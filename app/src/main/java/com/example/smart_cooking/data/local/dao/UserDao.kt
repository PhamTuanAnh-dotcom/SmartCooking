package com.example.smart_cooking.data.local.dao

import androidx.room.*
import com.example.smart_cooking.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    // Tìm người dùng theo tên đăng nhập
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    // Tìm người dùng theo email
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    // Lấy người dùng theo id
    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: Int): UserEntity?

    // Lấy tất cả người dùng cho trang quản trị, mới nhất trước
    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun getAllUsers(): Flow<List<UserEntity>>

    // Thêm người dùng mới
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    // Cập nhật thông tin người dùng
    @Update
    suspend fun updateUser(user: UserEntity)

    // Khóa hoặc mở khóa tài khoản
    @Query("UPDATE users SET isLocked = :isLocked WHERE id = :id")
    suspend fun updateUserLockState(id: Int, isLocked: Boolean)

    // Đếm tổng số người dùng
    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int
}
