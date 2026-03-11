package com.example.snoopkick.data

import com.example.snoopkick.R
import com.example.snoopkick.models.*

object SampleDataExtended {
    
    val reviews = listOf(
        Review(
            id = 1,
            userId = 1,
            userName = "Alex Thompson",
            productId = 1,
            rating = 5.0f,
            comment = "Amazing quality! These Jordans are exactly as described. The condition is perfect and I couldn't be happier with my purchase. Highly recommended seller!",
            date = "Jan 15, 2024",
            isVerifiedPurchase = true,
            helpfulCount = 24
        ),
        Review(
            id = 2,
            userId = 2,
            userName = "Sarah Chen",
            productId = 1,
            rating = 4.5f,
            comment = "Great shoes, fast shipping. Minor scuff that wasn't in the photos but overall satisfied with the purchase.",
            date = "Jan 10, 2024",
            isVerifiedPurchase = true,
            helpfulCount = 12
        ),
        Review(
            id = 3,
            userId = 3,
            userName = "Mike Johnson",
            productId = 1,
            rating = 5.0f,
            comment = "Legit check passed! Authentic pair with original box. Will definitely buy again from SnoopKick.",
            date = "Dec 28, 2023",
            isVerifiedPurchase = true,
            helpfulCount = 18
        ),
        Review(
            id = 4,
            userId = 4,
            userName = "Emily Davis",
            productId = 2,
            rating = 4.0f,
            comment = "Love these Triple S! Comfortable and stylish. Shipping took a bit longer than expected but worth the wait.",
            date = "Jan 20, 2024",
            isVerifiedPurchase = true,
            helpfulCount = 8
        ),
        Review(
            id = 5,
            userId = 5,
            userName = "David Kim",
            productId = 3,
            rating = 5.0f,
            comment = "Classic AF1s never disappoint. Great price for the condition. Fast shipping too!",
            date = "Jan 18, 2024",
            isVerifiedPurchase = true,
            helpfulCount = 15
        )
    )
    
    val notifications = listOf(
        Notification(
            id = 1,
            title = "Order Shipped! 🚚",
            message = "Your order #SK-8291 has been shipped and is on its way to you.",
            type = NotificationType.ORDER_UPDATE,
            timestamp = "2 hours ago",
            isRead = false
        ),
        Notification(
            id = 2,
            title = "Price Drop Alert! 💰",
            message = "Jordan 1 Retro High OG 'Chicago' price dropped by 15%! Don't miss out.",
            type = NotificationType.PRICE_DROP,
            timestamp = "5 hours ago",
            isRead = false
        ),
        Notification(
            id = 3,
            title = "Flash Sale! ⚡",
            message = "Get up to 30% off on selected sneakers. Limited time only!",
            type = NotificationType.PROMOTION,
            timestamp = "1 day ago",
            isRead = true
        ),
        Notification(
            id = 4,
            title = "New Arrival 🔥",
            message = "Check out the new Yeezy Boost 350 V2 'Onyx' just added to our collection.",
            type = NotificationType.NEW_ARRIVAL,
            timestamp = "2 days ago",
            isRead = true
        ),
        Notification(
            id = 5,
            title = "Order Delivered ✅",
            message = "Your order #SK-7542 has been delivered successfully.",
            type = NotificationType.ORDER_UPDATE,
            timestamp = "3 days ago",
            isRead = true
        ),
        Notification(
            id = 6,
            title = "Welcome to SnoopKick! 👋",
            message = "Thanks for joining us. Enjoy exclusive deals and authentic sneakers.",
            type = NotificationType.SYSTEM,
            timestamp = "1 week ago",
            isRead = true
        )
    )
    
    val paymentMethods = listOf(
        PaymentMethod(
            id = 1,
            type = PaymentType.CREDIT_CARD,
            name = "Visa •••• 4242",
            icon = R.drawable.ic_visa,
            accountNumber = "•••• •••• •••• 4242",
            isDefault = true
        ),
        PaymentMethod(
            id = 2,
            type = PaymentType.CREDIT_CARD,
            name = "Mastercard •••• 8888",
            icon = R.drawable.ic_mastercard,
            accountNumber = "•••• •••• •••• 8888",
            isDefault = false
        ),
        PaymentMethod(
            id = 3,
            type = PaymentType.E_WALLET,
            name = "GoPay",
            icon = R.drawable.ic_wallet,
            isDefault = false
        ),
        PaymentMethod(
            id = 4,
            type = PaymentType.E_WALLET,
            name = "OVO",
            icon = R.drawable.ic_wallet,
            isDefault = false
        ),
        PaymentMethod(
            id = 5,
            type = PaymentType.BANK_TRANSFER,
            name = "Bank Transfer (BCA)",
            icon = R.drawable.ic_bank,
            isDefault = false
        ),
        PaymentMethod(
            id = 6,
            type = PaymentType.COD,
            name = "Cash on Delivery",
            icon = R.drawable.ic_cash,
            isDefault = false
        )
    )
    
    fun getTrackingForOrder(orderId: String): OrderTracking {
        return OrderTracking(
            orderId = orderId,
            orderNumber = "#SK-8291",
            courierName = "JNE Express",
            trackingNumber = "JNE123456789ID",
            estimatedDelivery = "Feb 25, 2026",
            steps = listOf(
                TrackingStep(
                    id = 1,
                    status = TrackingStatus.PENDING,
                    title = "Order Placed",
                    description = "Your order has been placed successfully",
                    timestamp = "Feb 20, 2026 - 10:30 AM",
                    isCompleted = true
                ),
                TrackingStep(
                    id = 2,
                    status = TrackingStatus.CONFIRMED,
                    title = "Order Confirmed",
                    description = "Seller has confirmed your order",
                    timestamp = "Feb 20, 2026 - 11:45 AM",
                    isCompleted = true
                ),
                TrackingStep(
                    id = 3,
                    status = TrackingStatus.PROCESSING,
                    title = "Processing",
                    description = "Your order is being prepared for shipping",
                    timestamp = "Feb 21, 2026 - 09:00 AM",
                    isCompleted = true
                ),
                TrackingStep(
                    id = 4,
                    status = TrackingStatus.SHIPPED,
                    title = "Shipped",
                    description = "Package picked up by courier",
                    timestamp = "Feb 21, 2026 - 02:30 PM",
                    isCompleted = true,
                    isCurrent = true
                ),
                TrackingStep(
                    id = 5,
                    status = TrackingStatus.OUT_FOR_DELIVERY,
                    title = "Out for Delivery",
                    description = "Package is out for delivery",
                    timestamp = null,
                    isCompleted = false
                ),
                TrackingStep(
                    id = 6,
                    status = TrackingStatus.DELIVERED,
                    title = "Delivered",
                    description = "Package delivered successfully",
                    timestamp = null,
                    isCompleted = false
                )
            )
        )
    }
    
    fun getReviewsForProduct(productId: Int): List<Review> {
        return reviews.filter { it.productId == productId }
    }
    
    fun getAverageRating(productId: Int): Float {
        val productReviews = getReviewsForProduct(productId)
        return if (productReviews.isNotEmpty()) {
            productReviews.map { it.rating }.average().toFloat()
        } else {
            0f
        }
    }
    
    fun getReviewCount(productId: Int): Int {
        return reviews.count { it.productId == productId }
    }
}
