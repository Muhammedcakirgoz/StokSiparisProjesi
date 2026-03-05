package com.finans.finansstoktakip

import com.finans.finansstoktakip.model.OrderRequest
import com.finans.finansstoktakip.model.RegisterRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    // Auth Endpoint'leri
    @POST("api/auth/login")
    fun login(@Body request: AuthRequest): Call<AuthResponse>

    @POST("api/auth/register")
    fun register(@Body request: RegisterRequest): Call<AuthResponse>

    // Product Endpoint'leri
    @GET("api/products")
    fun getProducts(): Call<List<ProductResponse>>

    // Order Endpoint'leri
    @POST("api/orders")
    fun createOrder(@Body request: OrderRequest): Call<OrderResponse>

    @GET("api/orders")
    fun getOrders(): Call<List<OrderResponse>>
}
