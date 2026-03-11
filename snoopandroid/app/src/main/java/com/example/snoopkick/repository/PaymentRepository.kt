package com.example.snoopkick.repository

import com.example.snoopkick.api.ApiConfig
import com.example.snoopkick.models.PaymentStatusData
import com.example.snoopkick.models.SnapTokenData
import com.example.snoopkick.models.SnapTokenRequest

class PaymentRepository {
    
    private val apiService = ApiConfig.apiService
    
    /**
     * Get Snap Token from server for Midtrans payment
     */
    suspend fun getSnapToken(
        token: String,
        shippingName: String,
        shippingAddress: String,
        shippingPhone: String,
        shippingCity: String = "",
        shippingPostalCode: String = "",
        shippingCost: Int = 15000
    ): Result<SnapTokenData> {
        return try {
            val request = SnapTokenRequest(
                shippingName = shippingName,
                shippingAddress = shippingAddress,
                shippingPhone = shippingPhone,
                shippingCity = shippingCity,
                shippingPostalCode = shippingPostalCode,
                shippingCost = shippingCost
            )
            
            val response = apiService.getSnapToken("Bearer $token", request)
            
            if (response.isSuccessful && response.body()?.success == true) {
                response.body()?.data?.let {
                    Result.Success(it)
                } ?: Result.Error("Empty response data")
            } else {
                val errorMessage = response.body()?.message ?: "Failed to get snap token"
                Result.Error(errorMessage)
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Unknown error")
        }
    }
    
    /**
     * Check payment status from server
     */
    suspend fun checkPaymentStatus(token: String, orderNumber: String): Result<PaymentStatusData> {
        return try {
            val response = apiService.checkPaymentStatus("Bearer $token", orderNumber)
            
            if (response.isSuccessful && response.body()?.success == true) {
                response.body()?.data?.let {
                    Result.Success(it)
                } ?: Result.Error("Empty response data")
            } else {
                val errorMessage = response.body()?.message ?: "Failed to check payment status"
                Result.Error(errorMessage)
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Unknown error")
        }
    }
}
