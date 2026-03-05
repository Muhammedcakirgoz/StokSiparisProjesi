package com.finans.finansstoktakip

// 3. API'den ürün listesi çekerken her bir ürünün yapısı
data class ProductResponse(
    val id: Long,
    val name: String,
    val price: Double,
    val stockQuantity: Int
)
