package com.example.snoopkick.models

import com.google.gson.annotations.SerializedName

/**
 * Request model for creating Snap Token
 */
data class SnapTokenRequest(
    @SerializedName("shipping_name") val shippingName: String,
    @SerializedName("shipping_address") val shippingAddress: String,
    @SerializedName("shipping_phone") val shippingPhone: String,
    @SerializedName("shipping_city") val shippingCity: String = "",
    @SerializedName("shipping_postal_code") val shippingPostalCode: String = "",
    @SerializedName("shipping_cost") val shippingCost: Int = 15000
)

/**
 * Response model for Snap Token
 */
data class SnapTokenResponse(
    val success: Boolean,
    val data: SnapTokenData?,
    val message: String?
)

data class SnapTokenData(
    @SerializedName("order_id") val orderId: Int,
    @SerializedName("order_number") val orderNumber: String,
    @SerializedName("snap_token") val snapToken: String,
    @SerializedName("redirect_url") val redirectUrl: String,
    val total: Double,
    @SerializedName("client_key") val clientKey: String
)

/**
 * Response model for Payment Status check
 */
data class PaymentStatusResponse(
    val success: Boolean,
    val data: PaymentStatusData?,
    val message: String?
)

data class PaymentStatusData(
    @SerializedName("order_id") val orderId: Int,
    @SerializedName("order_number") val orderNumber: String,
    val status: String,
    @SerializedName("payment_status") val paymentStatus: String,
    @SerializedName("payment_method") val paymentMethod: String?,
    val total: Double
)
