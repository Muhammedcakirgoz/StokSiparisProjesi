package com.finans.finansstoktakip

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private lateinit var tokenManager: TokenManager
    private lateinit var apiService: ApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // 1. SharedPreferences (TokenManager) ve API Servisini başlatalım
        tokenManager = TokenManager(this)
        apiService = ApiClient.getClient(tokenManager).create(ApiService::class.java)

        // UI Elemanlarını bulalım
        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        // 2. Butona tıklandığında ne olacak?
        btnLogin.setOnClickListener {
            val username = etUsername.text.toString()
            val password = etPassword.text.toString()

            if (username.isNotEmpty() && password.isNotEmpty()) {
                performLogin(username, password)
            } else {
                Toast.makeText(this, "Alanlar boş olamaz!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // 3. Asıl API Çağrısı Yapan Metot
    private fun performLogin(user: String, pass: String) {

        // Göndereceğimiz objeyi hazırlıyoruz (JSON'a dönüşecek)
        val request = AuthRequest(username = user, password = pass)

        // Retrofit isteğini arka planda başlatıyoruz (.enqueue)
        apiService.login(request).enqueue(object : Callback<AuthResponse> {

            // Sunucudan CEVAP GELDİĞİNDE burası çalışır (Başarılı veya Hata kodu 401/404 vs)
            override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {

                if (response.isSuccessful && response.body() != null) {
                    // HTTP 200 OK döndü
                    val authResponse = response.body()!!

                    // KRİTİK NOKTA: Gelen Token'ı telefona (TokenManager'a) kaydediyoruz!
                    // Artık sonraki tüm Api çağrılarında (örneğin ürün çekme) otomatik eklenecek.
                    tokenManager.saveToken(authResponse.token)

                    Toast.makeText(this@LoginActivity, "Giriş Başarılı!", Toast.LENGTH_SHORT).show()

                    // TODO: Buradan MainActivity'ye (Ürünler sayfasına) yönlendirebilirsiniz
                    // startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    // finish()

                } else {
                    // HTTP 401 (Şifre yanlış) vb...
                    Toast.makeText(this@LoginActivity, "Hatalı Giriş!", Toast.LENGTH_SHORT).show()
                }
            }

            // Sunucuya HİÇ BAĞLANILAMADIGINDA burası çalışır (İnternet yok, localhost kapalı vs)
            override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                Toast.makeText(this@LoginActivity, "Sunucuya bağlanılamadı: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}
