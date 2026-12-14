package com.example.snoopkick.api

import com.example.snoopkick.api.response.*
import com.example.snoopkick.models.SnapTokenRequest
import com.example.snoopkick.models.SnapTokenResponse
import com.example.snoopkick.models.PaymentStatusResponse
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    
    // ==================== AUTH ====================
    
    @FormUrlEncoded
    @POST("auth/login.php")
    suspend fun login(
        @Field("email") email: String,
        @Field("password") password: String,
        @Field("captcha_token") captchaToken: String
    ): Response<LoginResponse>
    
    @FormUrlEncoded
    @POST("auth/google_login.php")
    suspend fun googleLogin(
        @Field("id_token") idToken: String,
        @Field("email") email: String,
        @Field("name") name: String?,
        @Field("photo_url") photoUrl: String?
    ): Response<LoginResponse>
    
    @FormUrlEncoded
    @POST("auth/register.php")
    suspend fun register(
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("password") password: String,
        @Field("captcha_token") captchaToken: String
    ): Response<RegisterResponse>

    @POST("auth/send_otp.php")
    suspend fun sendOtp(
        @Body body: Map<String, String>
    ): Response<com.example.snoopkick.api.response.OtpResponse>

    @POST("auth/verify_otp.php")
    suspend fun verifyOtp(
        @Body body: Map<String, String>
    ): Response<com.example.snoopkick.api.response.BaseResponse>

    @FormUrlEncoded
    @POST("auth/reset_password.php")
    suspend fun resetPassword(
        @Field("email") email: String,
        @Field("new_password") newPassword: String
    ): Response<com.example.snoopkick.api.response.BaseResponse>
    
    @GET("auth/profile.php")
    suspend fun getProfile(
        @Header("Authorization") token: String
    ): Response<ProfileResponse>
    
    @FormUrlEncoded
    @POST("auth/update_profile.php")
    suspend fun updateProfile(
        @Header("Authorization") token: String,
        @Field("name") name: String,
        @Field("phone") phone: String,
        @Field("address") address: String
    ): Response<BaseResponse>
    
    // ==================== PRODUCTS ====================
    
    @GET("products/list.php")
    suspend fun getProducts(
        @Query("category") category: String? = null,
        @Query("search") search: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<ProductListResponse>
    
    @GET("products/detail.php")
    suspend fun getProductDetail(
        @Query("id") productId: Int
    ): Response<ProductDetailResponse>
    
    @GET("products/featured.php")
    suspend fun getFeaturedProducts(): Response<ProductListResponse>
    
    @GET("products/trending.php")
    suspend fun getTrendingProducts(): Response<ProductListResponse>
    
    @GET("products/categories.php")
    suspend fun getCategories(): Response<CategoryListResponse>
    
    // ==================== CART ====================
    
    @GET("cart/list.php")
    suspend fun getCart(
        @Header("Authorization") token: String
    ): Response<CartResponse>
    
    @FormUrlEncoded
    @POST("cart/add.php")
    suspend fun addToCart(
        @Header("Authorization") token: String,
        @Field("product_id") productId: Int,
        @Field("quantity") quantity: Int = 1,
        @Field("unit") unit: String = "pcs"
    ): Response<BaseResponse>
    
    @FormUrlEncoded
    @POST("cart/update.php")
    suspend fun updateCartQuantity(
        @Header("Authorization") token: String,
        @Field("product_id") productId: Int,
        @Field("quantity") quantity: Int,
        @Field("unit") unit: String = "pcs"
    ): Response<BaseResponse>
    
    @FormUrlEncoded
    @POST("cart/remove.php")
    suspend fun removeFromCart(
        @Header("Authorization") token: String,
        @Field("product_id") productId: Int
    ): Response<BaseResponse>
    
    @POST("cart/clear.php")
    suspend fun clearCart(
        @Header("Authorization") token: String
    ): Response<BaseResponse>
    
    // ==================== ORDERS ====================
    
    @GET("orders/list.php")
    suspend fun getOrders(
        @Header("Authorization") token: String
    ): Response<OrderListResponse>
    
    @GET("orders/detail.php")
    suspend fun getOrderDetail(
        @Header("Authorization") token: String,
        @Query("id") orderId: String
    ): Response<OrderDetailResponse>
    
    @FormUrlEncoded
    @POST("orders/create.php")
    suspend fun createOrder(
        @Header("Authorization") token: String,
        @Field("shipping_name") shippingName: String,
        @Field("shipping_address") shippingAddress: String,
        @Field("shipping_city") shippingCity: String,
        @Field("shipping_zip") shippingZip: String,
        @Field("payment_method") paymentMethod: String
    ): Response<CreateOrderResponse>
    
    // ==================== FAVORITES ====================
    
    @GET("favorites/list.php")
    suspend fun getFavorites(
        @Header("Authorization") token: String
    ): Response<ProductListResponse>
    
    @FormUrlEncoded
    @POST("favorites/add.php")
    suspend fun addToFavorites(
        @Header("Authorization") token: String,
        @Field("product_id") productId: Int
    ): Response<BaseResponse>
    
    @FormUrlEncoded
    @POST("favorites/remove.php")
    suspend fun removeFromFavorites(
        @Header("Authorization") token: String,
        @Field("product_id") productId: Int
    ): Response<BaseResponse>
    
    // ==================== MIDTRANS PAYMENT ====================
    
    @POST("midtrans/snap_token.php")
    suspend fun getSnapToken(
        @Header("Authorization") token: String,
        @Body request: SnapTokenRequest
    ): Response<SnapTokenResponse>
    
    @GET("midtrans/status.php")
    suspend fun checkPaymentStatus(
        @Header("Authorization") token: String,
        @Query("order_number") orderNumber: String
    ): Response<PaymentStatusResponse>
}
