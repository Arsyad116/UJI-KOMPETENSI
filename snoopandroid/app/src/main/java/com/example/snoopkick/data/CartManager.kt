package com.example.snoopkick.data

import com.example.snoopkick.models.CartItem
import com.example.snoopkick.models.Product

object CartManager {
    private val cartItems = mutableListOf<CartItem>()
    
    fun getCartItems(): List<CartItem> = cartItems.toList()
    
    fun addToCart(product: Product) {
        val existingItem = cartItems.find { it.product.id == product.id }
        if (existingItem != null) {
            existingItem.quantity++
        } else {
            cartItems.add(CartItem(product))
        }
    }
    
    fun removeFromCart(productId: Int) {
        cartItems.removeAll { it.product.id == productId }
    }
    
    fun updateQuantity(productId: Int, quantity: Int) {
        val item = cartItems.find { it.product.id == productId }
        if (item != null) {
            if (quantity <= 0) {
                removeFromCart(productId)
            } else {
                item.quantity = quantity
            }
        }
    }
    
    fun getSubtotal(): Double = cartItems.sumOf { it.totalPrice }
    
    fun getTotal(): Double = getSubtotal() // Free shipping
    
    fun getItemCount(): Int = cartItems.sumOf { it.quantity }
    
    fun clearCart() {
        cartItems.clear()
    }
}
