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

    fun updateAvatar(avatarUri: String) {
        prefs.edit().putString(KEY_AVATAR, avatarUri).apply()
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)

    fun getUsername(): String = prefs.getString(KEY_USERNAME, "User") ?: "User"

    fun getFullName(): String = prefs.getString(KEY_FULL_NAME, "Người dùng") ?: "Người dùng"

    fun getEmail(): String = prefs.getString(KEY_EMAIL, "") ?: ""

    fun getRole(): String = prefs.getString(KEY_ROLE, "USER") ?: "USER"

    fun getAvatar(): String = prefs.getString(KEY_AVATAR, "👨‍🍳") ?: "👨‍🍳"

    fun logout() {
        prefs.edit().clear().apply()
    }
}
