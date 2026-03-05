package com.finans.finansstoktakip.model

import com.google.gson.annotations.SerializedName

data class Product(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("price") val price: Double,
    @SerializedName("stockQuantity") val stockQuantity: Int
)

data class ProductRequest(
    @SerializedName("name") val name: String,
    @SerializedName("price") val price: Double,
    @SerializedName("stockQuantity") val stockQuantity: Int
)

data class StockUpdateRequest(
    @SerializedName("stockQuantity") val stockQuantity: Int
)
