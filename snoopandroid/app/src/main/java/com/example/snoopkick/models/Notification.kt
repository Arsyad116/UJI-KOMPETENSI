package com.example.snoopkick.models

enum class NotificationType {
    ORDER_UPDATE,
    PROMOTION,
    PRICE_DROP,
    NEW_ARRIVAL,
    SYSTEM
}

data class Notification(
    val id: Int,
    val title: String,
    val message: String,
    val type: NotificationType,
    val timestamp: String,
    val isRead: Boolean = false,
    val imageUrl: String? = null,
    val actionUrl: String? = null
)
