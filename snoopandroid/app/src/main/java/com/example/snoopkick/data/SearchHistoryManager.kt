package com.example.snoopkick.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object SearchHistoryManager {
    private const val PREF_NAME = "search_history_prefs"
    private const val KEY_HISTORY = "search_history"
    private const val MAX_HISTORY_SIZE = 10
    
    private var sharedPreferences: SharedPreferences? = null
    private val gson = Gson()
    
    fun init(context: Context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }
    
    fun addSearch(query: String) {
        if (query.isBlank()) return
        
        val history = getSearchHistory().toMutableList()
        
        // Remove if already exists (to move to top)
        history.remove(query)
        
        // Add to beginning
        history.add(0, query)
        
        // Keep only max items
        val trimmedHistory = history.take(MAX_HISTORY_SIZE)
        
        saveHistory(trimmedHistory)
    }
    
    fun getSearchHistory(): List<String> {
        val json = sharedPreferences?.getString(KEY_HISTORY, null) ?: return emptyList()
        val type = object : TypeToken<List<String>>() {}.type
        return try {
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    fun removeFromHistory(query: String) {
        val history = getSearchHistory().toMutableList()
        history.remove(query)
        saveHistory(history)
    }
    
    fun clearHistory() {
        sharedPreferences?.edit()?.remove(KEY_HISTORY)?.apply()
    }
    
    private fun saveHistory(history: List<String>) {
        val json = gson.toJson(history)
        sharedPreferences?.edit()?.putString(KEY_HISTORY, json)?.apply()
    }
}
