package com.example.snoopkick.models

data class Order(
    val id: String,
    val orderNumber: String,
    val date: String,
    val status: OrderStatus,
    val items: List<CartItem>,
    val totalAmount: Double,
    val shippingName: String = "",
    val shippingAddress: String = "",
    val shippingCityZip: String = ""
)

enum class OrderStatus {
    PENDING,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    COMPLETED,
    CANCELLED
}
