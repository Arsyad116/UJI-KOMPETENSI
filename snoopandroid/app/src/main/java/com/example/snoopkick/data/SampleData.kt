package com.example.snoopkick.data

import com.example.snoopkick.models.Order
import com.example.snoopkick.models.OrderStatus
import com.example.snoopkick.models.Product
import com.example.snoopkick.models.CartItem

object SampleData {
    
    val products = listOf(
        Product(
            id = 1,
            name = "Jordan 1 Retro High OG 'Chicago'",
            brand = "Jordan Brand",
            price = 420.00,
            imageUrl = "https://images.unsplash.com/photo-1556906781-9a412961c28c?w=400",
            size = "US 10.5",
            condition = "9/10 Excellent",
            description = "Meticulously maintained and professionally stored. This legendary silhouette features the iconic Varsity Red, Black, and White colorway. Minimal creasing on the toe-box, stars still clearly visible on the outsole. A true collector's piece for the sophisticated enthusiast.",
            isVerified = true,
            year = "2015 Release",
            hasOriginalBox = true
        ),
        Product(
            id = 2,
            name = "Balenciaga Triple S 'White'",
            brand = "Balenciaga",
            price = 920.00,
            imageUrl = "https://images.unsplash.com/photo-1549298916-b41d501d3772?w=400",
            size = "US 9",
            condition = "Brand New",
            description = "Brand new Balenciaga Triple S in white colorway. Never worn, comes with original box and all accessories. The iconic chunky silhouette that started the dad shoe trend.",
            isVerified = true,
            year = "2024 Release",
            hasOriginalBox = true
        ),
        Product(
            id = 3,
            name = "Nike Air Force 1 Low 'White'",
            brand = "Nike",
            price = 150.00,
            imageUrl = "https://images.unsplash.com/photo-1600269452121-4f2416e55c28?w=400",
            size = "US 11",
            condition = "8/10 Good",
            description = "Classic Nike Air Force 1 Low in triple white. Light wear, well maintained. A timeless classic for any sneaker collection.",
            isVerified = true,
            year = "2023 Release",
            hasOriginalBox = true
        ),
        Product(
            id = 4,
            name = "Yeezy Boost 350 V2 'Zebra'",
            brand = "Adidas",
            price = 380.00,
            imageUrl = "https://images.unsplash.com/photo-1587563871167-1ee9c731aefb?w=400",
            size = "US 10",
            condition = "9/10 Excellent",
            description = "Adidas Yeezy Boost 350 V2 in the iconic Zebra colorway. Excellent condition with minimal wear. Boost still firm and comfortable.",
            isVerified = true,
            year = "2022 Release",
            hasOriginalBox = true
        ),
        Product(
            id = 5,
            name = "New Balance 550 'White Grey'",
            brand = "New Balance",
            price = 180.00,
            imageUrl = "https://images.unsplash.com/photo-1539185441755-769473a23570?w=400",
            size = "US 9.5",
            condition = "Brand New",
            description = "Brand new New Balance 550 in white and grey colorway. The retro basketball silhouette making a huge comeback.",
            isVerified = true,
            year = "2024 Release",
            hasOriginalBox = true
        ),
        Product(
            id = 6,
            name = "Nike Dunk Low 'Panda'",
            brand = "Nike",
            price = 220.00,
            imageUrl = "https://images.unsplash.com/photo-1597045566677-8cf032ed6634?w=400",
            size = "US 10",
            condition = "9/10 Excellent",
            description = "Nike Dunk Low in the popular Panda colorway. Excellent condition with very light wear. Black and white color blocking.",
            isVerified = true,
            year = "2023 Release",
            hasOriginalBox = true
        )
    )
    
    val featuredProducts = products.take(3)
    
    val trendingProducts = products.drop(2)
    
    val categories = listOf("All", "Jordan", "Nike", "Adidas", "New Balance", "Luxury")
    
    val orders = listOf(
        Order(
            id = "1",
            orderNumber = "#SK-8291",
            date = "Oct 24, 2023",
            status = OrderStatus.COMPLETED,
            items = listOf(CartItem(products[0], 1)),
            totalAmount = 420.00
        ),
        Order(
            id = "2",
            orderNumber = "#SK-7542",
            date = "Sep 12, 2023",
            status = OrderStatus.SHIPPED,
            items = listOf(CartItem(products[1], 1)),
            totalAmount = 920.00
        ),
        Order(
            id = "3",
            orderNumber = "#SK-6102",
            date = "Aug 05, 2023",
            status = OrderStatus.COMPLETED,
            items = listOf(CartItem(products[0], 1), CartItem(products[1], 1)),
            totalAmount = 1540.00
        )
    )
    
    init {
        // Add sample items to cart
        CartManager.addToCart(products[0])
        CartManager.addToCart(products[1])
    }
}
