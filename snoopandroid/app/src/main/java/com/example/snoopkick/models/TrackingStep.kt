package com.example.snoopkick.models

enum class TrackingStatus {
    PENDING,
    CONFIRMED,
    PROCESSING,
    SHIPPED,
    OUT_FOR_DELIVERY,
    DELIVERED
}

data class TrackingStep(
    val id: Int = 0,
    val status: TrackingStatus = TrackingStatus.PENDING,
    val title: String,
    val description: String,
    val timestamp: String? = null,
    val isCompleted: Boolean = false,
    val isCurrent: Boolean = false
)

data class OrderTracking(
    val orderId: String,
    val orderNumber: String,
    val courierName: String,
    val trackingNumber: String,
    val estimatedDelivery: String,
    val steps: List<TrackingStep>
)
