package com.example.snoopkick.models

data class Product(
    val id: Int,
    val name: String,
    val brand: String,
    val price: Double,
    val imageUrl: String,
    val size: String,
    val condition: String,
    val description: String,
    val isVerified: Boolean = true,
    val year: String = "2024",
    val hasOriginalBox: Boolean = true
)
