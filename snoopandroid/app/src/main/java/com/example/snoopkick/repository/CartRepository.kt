package com.example.snoopkick.repository

import com.example.snoopkick.api.ApiConfig
import com.example.snoopkick.api.response.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CartRepository {
    
    private val apiService = ApiConfig.apiService
    
    suspend fun getCart(token: String): Result<CartResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getCart("Bearer $token")
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    Result.Error("Failed to get cart: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error occurred")
            }
        }
    }
    
    suspend fun addToCart(token: String, productId: Int, quantity: Int = 1): Result<BaseResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.addToCart("Bearer $token", productId, quantity)
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    Result.Error("Failed to add to cart: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error occurred")
            }
        }
    }
    
    suspend fun updateQuantity(token: String, productId: Int, quantity: Int): Result<BaseResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.updateCartQuantity("Bearer $token", productId, quantity)
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    Result.Error("Failed to update quantity: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error occurred")
            }
        }
    }
    
    suspend fun removeFromCart(token: String, productId: Int): Result<BaseResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.removeFromCart("Bearer $token", productId)
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    Result.Error("Failed to remove from cart: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error occurred")
            }
        }
    }
    
    suspend fun clearCart(token: String): Result<BaseResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.clearCart("Bearer $token")
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    Result.Error("Failed to clear cart: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error occurred")
            }
        }
    }
}
