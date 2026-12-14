package com.example.snoopkick.data

import com.example.snoopkick.models.CartItem
import com.example.snoopkick.models.Product
import com.example.snoopkick.utils.PurchaseUnit

object CartManager {
    const val SHIPPING_COST = 25_000

    private val cartItems = mutableListOf<CartItem>()
    
    fun getCartItems(): List<CartItem> = cartItems.toList()
    
    fun addToCart(product: Product, quantity: Int = 1, unit: PurchaseUnit = PurchaseUnit.PCS) {
        require(quantity > 0) { "Quantity must be greater than zero" }
        val existingItem = cartItems.find { it.product.id == product.id && it.unit == unit }
        if (existingItem != null) {
            existingItem.quantity += quantity
        } else {
            cartItems.add(CartItem(product, quantity, unit))
        }
    }
    
    fun removeFromCart(productId: Int, unit: PurchaseUnit? = null) {
        cartItems.removeAll { it.product.id == productId && (unit == null || it.unit == unit) }
    }
    
    fun updateQuantity(productId: Int, quantity: Int, unit: PurchaseUnit? = null) {
        val item = cartItems.find { it.product.id == productId && (unit == null || it.unit == unit) }
        if (item != null) {
            if (quantity <= 0) {
                removeFromCart(productId, unit)
            } else {
                item.quantity = quantity
            }
        }
    }
    
    fun getSubtotal(): Double = cartItems.sumOf { it.totalPrice }

    fun getShippingCost(): Int = if (cartItems.isEmpty()) 0 else SHIPPING_COST

    fun getTotal(): Double = getSubtotal() + getShippingCost()
    
    fun getItemCount(): Int = cartItems.sumOf { it.pricing.totalPieces }
    
    fun clearCart() {
        cartItems.clear()
    }
}
