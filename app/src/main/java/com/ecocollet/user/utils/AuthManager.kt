package com.ecocollet.user.utils

import android.content.Context
import android.content.SharedPreferences

class AuthManager(private val context: Context) {

    companion object {
        private const val PREFS_NAME = "EcoColletPrefs"
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_USERNAME = "user_username"
        private const val KEY_USER_PHONE = "user_phone"
        private const val KEY_USER_LASTNAME = "user_lastname"
        private const val KEY_USER_ROLE = "user_role"
    }

    private val sharedPreferences: SharedPreferences by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun saveAuthData(
        token: String,
        userId: Long,
        email: String,
        name: String,
        username: String,
        phone: String,
        lastname: String,
        role: String
    ) {
        with(sharedPreferences.edit()) {
            putString(KEY_TOKEN, token)
            putLong(KEY_USER_ID, userId)
            putString(KEY_USER_EMAIL, email)
            putString(KEY_USER_NAME, name)
            putString(KEY_USER_USERNAME, username)
            putString(KEY_USER_PHONE, phone)
            putString(KEY_USER_LASTNAME, lastname)
            putString(KEY_USER_ROLE, role)
            apply()
        }
    }

    fun getToken(): String? {
        return sharedPreferences.getString(KEY_TOKEN, null)
    }

    fun getUserId(): Long {
        return sharedPreferences.getLong(KEY_USER_ID, -1L)
    }

    fun getUserEmail(): String? {
        return sharedPreferences.getString(KEY_USER_EMAIL, null)
    }

    fun getUserName(): String? {
        return sharedPreferences.getString(KEY_USER_NAME, null)
    }

    fun getUsername(): String? {
        return sharedPreferences.getString(KEY_USER_USERNAME, null)
    }

    fun getPhone(): String? {
        return sharedPreferences.getString(KEY_USER_PHONE, null)
    }

    fun getLastname(): String? {
        return sharedPreferences.getString(KEY_USER_LASTNAME, null)
    }

    fun getUserRole(): String? {
        return sharedPreferences.getString(KEY_USER_ROLE, null)
    }

    fun isLoggedIn(): Boolean {
        return getToken() != null
    }

    fun clearAuthData() {
        with(sharedPreferences.edit()) {
            remove(KEY_TOKEN)
            remove(KEY_USER_ID)
            remove(KEY_USER_EMAIL)
            remove(KEY_USER_NAME)
            remove(KEY_USER_USERNAME)
            remove(KEY_USER_PHONE)
            remove(KEY_USER_LASTNAME)
            remove(KEY_USER_ROLE)
            apply()
        }
    }

    fun getUserFullName(): String {
        val name = getUserName() ?: ""
        val lastname = getLastname() ?: ""
        return "$name $lastname".trim()
    }
}