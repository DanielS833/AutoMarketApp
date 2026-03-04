package com.example.tiendarecyclerview.data.repository

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_JWT = "jwt"
        private const val KEY_USER_ID = "userId"
        private const val KEY_USERNAME = "username"
        private const val KEY_USER_EMAIL = "userEmail"
        private const val KEY_USER_IMAGE = "userImage"
    }

    fun saveToken(token: String) {
        prefs.edit().putString(KEY_JWT, token).apply()
    }

    fun getToken(): String? = prefs.getString(KEY_JWT, null)

    fun saveUserId(userId: String) {
        prefs.edit().putString(KEY_USER_ID, userId).apply()
    }

    fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)

    fun saveUsername(name: String) {
        prefs.edit().putString(KEY_USERNAME, name).apply()
    }

    fun getUsername(): String? = prefs.getString(KEY_USERNAME, null)

    fun saveUserImage(url: String?) {
        prefs.edit().putString(KEY_USER_IMAGE, url).apply()
    }

    fun getUserImage(): String? = prefs.getString(KEY_USER_IMAGE, null)

    fun saveUserEmail(email: String) {
        prefs.edit().putString(KEY_USER_EMAIL, email).apply()
    }

    fun getUserEmail(): String? = prefs.getString(KEY_USER_EMAIL, null)

    fun saveSession(
        token: String?,
        userId: String?,
        username: String?,
        email: String?,
        userImage: String?
    ) {
        prefs.edit()
            .putString(KEY_JWT, token)
            .putString(KEY_USER_ID, userId)
            .putString(KEY_USERNAME, username)
            .putString(KEY_USER_EMAIL, email)
            .putString(KEY_USER_IMAGE, userImage)
            .commit()
    }

    fun clear() {
        prefs.edit()
            .remove(KEY_JWT)
            .remove(KEY_USER_ID)
            .remove(KEY_USERNAME)
            .remove(KEY_USER_EMAIL)
            .remove(KEY_USER_IMAGE)
            .commit() // sync
    }
}