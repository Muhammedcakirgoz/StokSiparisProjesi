package com.finans.finansstoktakip.network

import com.finans.finansstoktakip.model.*
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    // ── Auth ──────────────────────────────────────────
    @POST("api/auth/login")
    fun login(@Body request: LoginRequest): Call<AuthResponse>

    @POST("api/auth/register")
    fun register(@Body request: RegisterRequest): Call<AuthResponse>

    // ── Products ─────────────────────────────────────
    @GET("api/products")
    fun getProducts(): Call<List<Product>>

    @POST("api/products")
    fun addProduct(@Body request: ProductRequest): Call<Product>

    @PUT("api/products/{id}/stock")
    fun updateStock(
        @Path("id") productId: Long,
        @Body request: StockUpdateRequest
    ): Call<Product>

    // ── Orders ───────────────────────────────────────
    @POST("api/orders")
    fun createOrder(@Body request: OrderRequest): Call<Order>

    @GET("api/orders")
    fun getOrders(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 10
    ): Call<OrderPageResponse>

    @GET("api/orders/{id}")
    fun getOrderDetail(@Path("id") orderId: Long): Call<Order>

    @PUT("api/orders/{id}/status")
    fun updateOrderStatus(
        @Path("id") orderId: Long,
        @Body request: OrderStatusRequest
    ): Call<Order>
}
