package com.example.snoopkick.models

data class TrackingInfo(
    val orderNumber: String,
    val courierName: String,
    val trackingNumber: String,
    val estimatedDelivery: String,
    val steps: List<TrackingStep>
)
