package com.example.smart_cooking.data.repository

import com.example.smart_cooking.data.local.dao.UserDao
import com.example.smart_cooking.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {

    val allUsers: Flow<List<UserEntity>> = userDao.getAllUsers()

    suspend fun login(username: String, passwordHash: String): UserEntity? {
        val user = userDao.getUserByUsername(username)
        if (user != null && user.passwordHash == passwordHash) {
            return user
        }
        return null
    }

    suspend fun register(user: UserEntity): Boolean {
        val existing = userDao.getUserByUsername(user.username)
        if (existing != null) return false
        userDao.insertUser(user)
        return true
    }

    suspend fun getUserById(id: Int): UserEntity? {
        return userDao.getUserById(id)
    }

    suspend fun updateUser(user: UserEntity) {
        userDao.updateUser(user)
    }

    suspend fun toggleUserLock(userId: Int, currentLocked: Boolean) {
        userDao.updateUserLockState(userId, !currentLocked)
    }
}
