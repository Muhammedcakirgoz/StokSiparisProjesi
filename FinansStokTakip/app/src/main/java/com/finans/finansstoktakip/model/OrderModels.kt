package com.finans.finansstoktakip.model

import com.google.gson.annotations.SerializedName

data class OrderItemRequest(
    @SerializedName("productId") val productId: Long,
    @SerializedName("quantity") val quantity: Int
)

data class OrderRequest(
    @SerializedName("items") val items: List<OrderItemRequest>
)

data class OrderStatusRequest(
    @SerializedName("status") val status: String
)

data class OrderItem(
    @SerializedName("id") val id: Long?,
    @SerializedName("productId") val productId: Long?,
    @SerializedName("productName") val productName: String?,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("unitPrice") val unitPrice: Double?,
    @SerializedName("totalPrice") val totalPrice: Double?
)

data class Order(
    @SerializedName("id") val id: Long,
    @SerializedName("username") val username: String?,
    @SerializedName("status") val status: String,
    @SerializedName("items") val items: List<OrderItem>?,
    @SerializedName("totalAmount") val totalAmount: Double?,
    @SerializedName("createdAt") val createdAt: String?,
    @SerializedName("updatedAt") val updatedAt: String?
)

data class OrderPageResponse(
    @SerializedName("content") val content: List<Order>,
    @SerializedName("totalPages") val totalPages: Int,
    @SerializedName("totalElements") val totalElements: Long,
    @SerializedName("number") val number: Int,
    @SerializedName("size") val size: Int
)
