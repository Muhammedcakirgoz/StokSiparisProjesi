package com.finans.finansstoktakip

// Sayfalama objesi
data class OrderPageResponse(
    val content: List<OrderResponse>,   // Spring Boot'un döndüğü asıl liste buradadır
    val totalElements: Int,
    val totalPages: Int,
    val size: Int,
    val number: Int
)

// Listedeki tekil Sipariş objesi
data class OrderResponse(
    val id: Long,
    val username: String,
    val status: String,
    val totalAmount: Double,
    val items: List<OrderItemResponse>
)

data class OrderItemResponse(
    val id: Long,
    val productName: String,
    val quantity: Int,
    val unitPrice: Double
)
