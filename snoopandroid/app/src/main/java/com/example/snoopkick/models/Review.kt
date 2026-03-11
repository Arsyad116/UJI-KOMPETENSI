package com.example.snoopkick.models

data class Review(
    val id: Int,
    val userId: Int,
    val userName: String,
    val userAvatar: String? = null,
    val productId: Int,
    val rating: Float,
    val comment: String,
    val date: String,
    val isVerifiedPurchase: Boolean = false,
    val helpfulCount: Int = 0,
    val images: List<String> = emptyList()
)
