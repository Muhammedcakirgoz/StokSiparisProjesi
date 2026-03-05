package com.finans.finansstoktakip

// 1. Login yaparken API'ye göndereceğimiz veri (Request)
data class AuthRequest(
    val username: String,
    val password: String
)

// 2. Login başarılı olunca API'nin bize döndüğü veri (Response)
data class AuthResponse(
    val token: String,    // Bize lazım olan asıl şey (JWT)
    val username: String,
    val role: String
)
