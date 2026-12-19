package com.example.smart_cooking.data.local.session

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("smart_cooking_session", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_FULL_NAME = "full_name"
        private const val KEY_EMAIL = "email"
        private const val KEY_ROLE = "role"
        private const val KEY_AVATAR = "avatar_uri"
    }

    // Lưu phiên đăng nhập của người dùng
    fun saveUserSession(userId: Int, username: String, fullName: String, email: String, role: String, avatarUri: String) {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putInt(KEY_USER_ID, userId)
            .putString(KEY_USERNAME, username)
            .putString(KEY_FULL_NAME, fullName)
            .putString(KEY_EMAIL, email)
            .putString(KEY_ROLE, role)
            .putString(KEY_AVATAR, avatarUri)
            .apply()
    }

    // Cập nhật ảnh đại diện trong phiên
    fun updateAvatar(avatarUri: String) {
        prefs.edit().putString(KEY_AVATAR, avatarUri).apply()
    }

    // Kiểm tra đã đăng nhập chưa
    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    // Lấy id người dùng đang đăng nhập (-1 nếu chưa đăng nhập)
    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)

    // Lấy tên đăng nhập
    fun getUsername(): String = prefs.getString(KEY_USERNAME, "User") ?: "User"

    // Lấy họ tên hiển thị
    fun getFullName(): String = prefs.getString(KEY_FULL_NAME, "Người dùng") ?: "Người dùng"

    // Lấy email
    fun getEmail(): String = prefs.getString(KEY_EMAIL, "") ?: ""

    // Lấy vai trò (ADMIN hoặc USER)
    fun getRole(): String = prefs.getString(KEY_ROLE, "USER") ?: "USER"

    // Lấy ảnh đại diện (emoji hoặc đường dẫn ảnh)
    fun getAvatar(): String = prefs.getString(KEY_AVATAR, "👨‍🍳") ?: "👨‍🍳"

    // Đăng xuất: xóa toàn bộ phiên
    fun logout() {
        prefs.edit().clear().apply()
    }
}
