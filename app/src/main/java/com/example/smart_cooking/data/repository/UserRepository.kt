package com.example.smart_cooking.data.repository

import com.example.smart_cooking.data.local.dao.UserDao
import com.example.smart_cooking.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {

    val allUsers: Flow<List<UserEntity>> = userDao.getAllUsers()

    // Đăng nhập: trả người dùng nếu đúng tên và mật khẩu, ngược lại null
    suspend fun login(username: String, passwordHash: String): UserEntity? {
        val user = userDao.getUserByUsername(username)
        if (user != null && user.passwordHash == passwordHash) {
            return user
        }
        return null
    }

    // Đăng ký: trả false nếu tên đăng nhập đã tồn tại
    suspend fun register(user: UserEntity): Boolean {
        val existing = userDao.getUserByUsername(user.username)
        if (existing != null) return false
        userDao.insertUser(user)
        return true
    }

    // Lấy người dùng theo id
    suspend fun getUserById(id: Int): UserEntity? {
        return userDao.getUserById(id)
    }

    // Cập nhật thông tin người dùng
    suspend fun updateUser(user: UserEntity) {
        userDao.updateUser(user)
    }

    // Khóa hoặc mở khóa tài khoản
    suspend fun toggleUserLock(userId: Int, currentLocked: Boolean) {
        userDao.updateUserLockState(userId, !currentLocked)
    }
}
