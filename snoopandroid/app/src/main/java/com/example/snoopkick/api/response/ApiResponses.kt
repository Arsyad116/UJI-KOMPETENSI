package com.example.snoopkick.api.response

import com.google.gson.annotations.SerializedName

// Base response for simple success/error responses
data class BaseResponse(
    @SerializedName("success")
    val success: Boolean,
    
    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: LoginData? = null
)

// Login Response
data class LoginResponse(
    @SerializedName("success")
    val success: Boolean,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("data")
    val data: LoginData?
)

data class LoginData(
    @SerializedName("token")
    val token: String,
    
    @SerializedName("user")
    val user: UserData
)

// Register Response
data class RegisterResponse(
    @SerializedName("success")
    val success: Boolean,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("data")
    val data: LoginData?
)

// Profile Response
data class ProfileResponse(
    @SerializedName("success")
    val success: Boolean,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("data")
    val data: UserData?
)

data class UserData(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("email")
    val email: String,
    
    @SerializedName("phone")
    val phone: String?,
    
    @SerializedName("address")
    val address: String?,
    
    @SerializedName("avatar_url")
    val avatarUrl: String?,
    
    @SerializedName("created_at")
    val createdAt: String?
)

// Product Responses
data class ProductListResponse(
    @SerializedName("success")
    val success: Boolean,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("data")
    val data: List<ProductData>?,
    
    @SerializedName("pagination")
    val pagination: PaginationData?
)

data class ProductDetailResponse(
    @SerializedName("success")
    val success: Boolean,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("data")
    val data: ProductData?
)

data class ProductData(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("brand")
    val brand: String,
    
    @SerializedName("price")
    val price: Double,
    
    @SerializedName("image_url")
    val imageUrl: String,
    
    @SerializedName("size")
    val size: String,
    
    @SerializedName("condition")
    val condition: String,
    
    @SerializedName("description")
    val description: String,
    
    @SerializedName("is_verified")
    val isVerified: Boolean,
    
    @SerializedName("year")
    val year: String?,
    
    @SerializedName("has_original_box")
    val hasOriginalBox: Boolean,
    
    @SerializedName("category_id")
    val categoryId: Int?,
    
    @SerializedName("stock")
    val stock: Int?,
    
    @SerializedName("created_at")
    val createdAt: String?,

    @SerializedName("category_name")
    val categoryName: String? = null,

    @SerializedName("supports_wholesale")
    val supportsWholesale: Boolean = true,

    @SerializedName("bulk_discount_percent")
    val bulkDiscountPercent: Int = 10
)

data class PaginationData(
    @SerializedName("current_page")
    val currentPage: Int,
    
    @SerializedName("total_pages")
    val totalPages: Int,
    
    @SerializedName("total_items")
    val totalItems: Int,
    
    @SerializedName("per_page")
    val perPage: Int
)

// Category Response
data class CategoryListResponse(
    @SerializedName("success")
    val success: Boolean,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("data")
    val data: List<CategoryData>?
)

data class CategoryData(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("icon_url")
    val iconUrl: String?
)

// Cart Response
data class CartResponse(
    @SerializedName("success")
    val success: Boolean,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("data")
    val data: CartData?
)

data class CartData(
    @SerializedName("items")
    val items: List<CartItemData>,
    
    @SerializedName("subtotal")
    val subtotal: Double,
    
    @SerializedName("shipping")
    val shipping: Double,
    
    @SerializedName("tax")
    val tax: Double,
    
    @SerializedName("total")
    val total: Double
)

data class CartItemData(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("product_id")
    val productId: Int,
    
    @SerializedName("product_name")
    val productName: String,
    
    @SerializedName("product_image")
    val productImage: String,
    
    @SerializedName("product_price")
    val productPrice: Double,
    
    @SerializedName("size")
    val size: String,
    
    @SerializedName("condition")
    val condition: String,
    
    @SerializedName("quantity")
    val quantity: Int
    ,
    @SerializedName("unit")
    val unit: String = "pcs",

    @SerializedName("total_pieces")
    val totalPieces: Int = 0,

    @SerializedName("discount_percent")
    val discountPercent: Int = 0,

    @SerializedName("subtotal")
    val subtotal: Double = 0.0
)

// Order Responses
data class OrderListResponse(
    @SerializedName("success")
    val success: Boolean,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("data")
    val data: List<OrderData>?
)

data class OrderDetailResponse(
    @SerializedName("success")
    val success: Boolean,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("data")
    val data: OrderData?
)

data class OrderData(
    @SerializedName("id")
    val id: String,
    
    @SerializedName("order_number")
    val orderNumber: String,
    
    @SerializedName("status")
    val status: String,
    
    @SerializedName("total")
    val total: Double,
    
    @SerializedName("items")
    val items: List<OrderItemData>?,
    
    @SerializedName("shipping_name")
    val shippingName: String?,
    
    @SerializedName("shipping_address")
    val shippingAddress: String?,
    
    @SerializedName("created_at")
    val createdAt: String
)

data class OrderItemData(
    @SerializedName("product_id")
    val productId: Int,
    
    @SerializedName("product_name")
    val productName: String,
    
    @SerializedName("product_image")
    val productImage: String,
    
    @SerializedName("price")
    val price: Double,
    
    @SerializedName("quantity")
    val quantity: Int
)

data class CreateOrderResponse(
    @SerializedName("success")
    val success: Boolean,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("data")
    val data: CreateOrderData?
)

data class CreateOrderData(
    @SerializedName("order_id")
    val orderId: String,
    
    @SerializedName("order_number")
    val orderNumber: String
)

// OTP response. The code is never returned by the API.
data class OtpResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("message")
    val message: String
)
