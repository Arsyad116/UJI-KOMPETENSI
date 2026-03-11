package com.example.snoopkick.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.snoopkick.api.response.UserData
import com.google.gson.Gson

class SessionManager(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )
    
    private val gson = Gson()
    
    companion object {
        private const val PREFS_NAME = "snoopkick_prefs"
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_USER = "user_data"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_REMEMBER_ME = "remember_me"
        
        @Volatile
        private var INSTANCE: SessionManager? = null
        
        fun getInstance(context: Context): SessionManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SessionManager(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
    
    // Save auth token
    fun saveAuthToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }
    
    // Get auth token
    fun getAuthToken(): String? {
        return prefs.getString(KEY_TOKEN, null)
    }
    
    // Save user data
    fun saveUser(user: UserData) {
        val userJson = gson.toJson(user)
        prefs.edit().putString(KEY_USER, userJson).apply()
    }
    
    // Get user data
    fun getUser(): UserData? {
        val userJson = prefs.getString(KEY_USER, null)
        return if (userJson != null) {
            gson.fromJson(userJson, UserData::class.java)
        } else {
            null
        }
    }
    
    // Set login status
    fun setLoggedIn(isLoggedIn: Boolean) {
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, isLoggedIn).apply()
    }
    
    // Check if user is logged in
    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false) && getAuthToken() != null
    }
    
    // Set remember me
    fun setRememberMe(remember: Boolean) {
        prefs.edit().putBoolean(KEY_REMEMBER_ME, remember).apply()
    }
    
    // Get remember me status
    fun isRememberMe(): Boolean {
        return prefs.getBoolean(KEY_REMEMBER_ME, false)
    }
    
    // Login - save all user session data
    fun login(token: String, user: UserData, rememberMe: Boolean = false) {
        saveAuthToken(token)
        saveUser(user)
        setLoggedIn(true)
        setRememberMe(rememberMe)
    }
    
    // Logout - clear all user session data
    fun logout() {
        prefs.edit().apply {
            remove(KEY_TOKEN)
            remove(KEY_USER)
            putBoolean(KEY_IS_LOGGED_IN, false)
            // Keep remember me preference
        }.apply()
    }
    
    // Clear all data including remember me
    fun clearAll() {
        prefs.edit().clear().apply()
    }
    
    // Get user name
    fun getUserName(): String {
        return getUser()?.name ?: "Guest"
    }
    
    // Get user email
    fun getUserEmail(): String {
        return getUser()?.email ?: ""
    }
    
    // Get user ID
    fun getUserId(): Int {
        return getUser()?.id ?: -1
    }
}
