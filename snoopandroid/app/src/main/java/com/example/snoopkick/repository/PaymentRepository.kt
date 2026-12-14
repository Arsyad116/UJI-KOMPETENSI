package com.example.snoopkick.repository

import com.example.snoopkick.api.ApiConfig
import com.example.snoopkick.models.PaymentStatusData
import com.example.snoopkick.models.SnapTokenData
import com.example.snoopkick.models.SnapTokenRequest
import org.json.JSONObject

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
                val errorMessage = extractErrorMessage(response.errorBody()?.string())
                    ?: response.body()?.message
                    ?: "Failed to get snap token (HTTP ${response.code()})"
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
                val errorMessage = extractErrorMessage(response.errorBody()?.string())
                    ?: response.body()?.message
                    ?: "Failed to check payment status (HTTP ${response.code()})"
                Result.Error(errorMessage)
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Unknown error")
        }
    }

    private fun extractErrorMessage(errorBody: String?): String? {
        if (errorBody.isNullOrBlank()) return null

        return try {
            val json = JSONObject(errorBody)
            json.optString("message").takeIf { it.isNotBlank() }
                ?: json.optString("error").takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }
}
