package com.example.snoopkick.repository

import com.example.snoopkick.api.ApiConfig
import com.example.snoopkick.api.response.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class OrderRepository {
    
    private val apiService = ApiConfig.apiService
    
    suspend fun getOrders(token: String): Result<OrderListResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getOrders("Bearer $token")
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    Result.Error("Failed to get orders: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error occurred")
            }
        }
    }
    
    suspend fun getOrderDetail(token: String, orderId: String): Result<OrderDetailResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getOrderDetail("Bearer $token", orderId)
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    Result.Error("Failed to get order detail: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error occurred")
            }
        }
    }
    
    suspend fun createOrder(
        token: String,
        shippingName: String,
        shippingAddress: String,
        shippingCity: String,
        shippingZip: String,
        paymentMethod: String
    ): Result<CreateOrderResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.createOrder(
                    "Bearer $token",
                    shippingName,
                    shippingAddress,
                    shippingCity,
                    shippingZip,
                    paymentMethod
                )
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    Result.Error("Failed to create order: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error occurred")
            }
        }
    }
}
