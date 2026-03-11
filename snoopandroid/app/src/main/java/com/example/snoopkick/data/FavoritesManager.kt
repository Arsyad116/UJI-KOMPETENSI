package com.example.snoopkick.data

import com.example.snoopkick.models.Product

object FavoritesManager {
    private val favorites = mutableListOf<Product>()
    private val listeners = mutableListOf<() -> Unit>()
    
    fun addToFavorites(product: Product) {
        if (!isFavorite(product.id)) {
            favorites.add(product)
            notifyListeners()
        }
    }
    
    fun removeFromFavorites(productId: Int) {
        favorites.removeAll { it.id == productId }
        notifyListeners()
    }
    
    fun isFavorite(productId: Int): Boolean {
        return favorites.any { it.id == productId }
    }
    
    fun toggleFavorite(product: Product): Boolean {
        return if (isFavorite(product.id)) {
            removeFromFavorites(product.id)
            false
        } else {
            addToFavorites(product)
            true
        }
    }
    
    fun getFavorites(): List<Product> {
        return favorites.toList()
    }
    
    fun getFavoritesCount(): Int {
        return favorites.size
    }
    
    fun addListener(listener: () -> Unit) {
        listeners.add(listener)
    }
    
    fun removeListener(listener: () -> Unit) {
        listeners.remove(listener)
    }
    
    private fun notifyListeners() {
        listeners.forEach { it() }
    }
    
    fun clearFavorites() {
        favorites.clear()
        notifyListeners()
    }
}
