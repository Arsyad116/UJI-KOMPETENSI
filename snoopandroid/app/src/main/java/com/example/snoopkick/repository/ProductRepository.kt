package com.example.snoopkick.repository

import com.example.snoopkick.api.ApiConfig
import com.example.snoopkick.api.response.*
import com.example.snoopkick.models.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProductRepository {
    
    private val apiService = ApiConfig.apiService
    
    suspend fun getProducts(
        category: String? = null,
        search: String? = null,
        page: Int = 1
    ): Result<ProductListResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getProducts(category, search, page)
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    Result.Error("Failed to get products: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error occurred")
            }
        }
    }
    
    suspend fun getProductDetail(productId: Int): Result<ProductDetailResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getProductDetail(productId)
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    Result.Error("Failed to get product detail: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error occurred")
            }
        }
    }
    
    suspend fun getFeaturedProducts(): Result<ProductListResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getFeaturedProducts()
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    Result.Error("Failed to get featured products: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error occurred")
            }
        }
    }
    
    suspend fun getTrendingProducts(): Result<ProductListResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getTrendingProducts()
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    Result.Error("Failed to get trending products: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error occurred")
            }
        }
    }
    
    suspend fun getCategories(): Result<CategoryListResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getCategories()
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    Result.Error("Failed to get categories: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error occurred")
            }
        }
    }
    
    // Convert API ProductData to local Product model
    fun ProductData.toProduct(): Product {
        return Product(
            id = this.id,
            name = this.name,
            brand = this.brand,
            price = this.price,
            imageUrl = this.imageUrl,
            size = this.size,
            condition = this.condition,
            description = this.description,
            isVerified = this.isVerified,
            year = this.year ?: "",
            hasOriginalBox = this.hasOriginalBox
        )
    }
}
