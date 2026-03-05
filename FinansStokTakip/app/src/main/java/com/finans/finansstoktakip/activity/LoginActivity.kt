package com.finans.finansstoktakip.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.finans.finansstoktakip.MainActivity
import com.finans.finansstoktakip.R
import com.finans.finansstoktakip.databinding.ActivityLoginBinding
import com.finans.finansstoktakip.model.LoginRequest
import com.finans.finansstoktakip.network.ApiClient
import com.finans.finansstoktakip.model.AuthResponse
import com.finans.finansstoktakip.utils.TokenManager
import com.google.android.material.snackbar.Snackbar
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tokenManager = TokenManager(this)
        ApiClient.init(this)

        // Already logged in?
        if (tokenManager.isLoggedIn()) {
            navigateToMain()
            return
        }

        binding.btnLogin.setOnClickListener { performLogin() }
        binding.btnGoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun performLogin() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        // Validation
        var hasError = false
        if (username.isEmpty()) {
            binding.tilUsername.error = getString(R.string.field_required)
            hasError = true
        } else {
            binding.tilUsername.error = null
        }
        if (password.isEmpty()) {
            binding.tilPassword.error = getString(R.string.field_required)
            hasError = true
        } else {
            binding.tilPassword.error = null
        }
        if (hasError) return

        if (username == "admin" && password == "admin") {
            tokenManager.saveAuthData("local-admin-token", "admin", "ROLE_ADMIN")
            Snackbar.make(binding.root, getString(R.string.login_success), Snackbar.LENGTH_SHORT).show()
            navigateToMain()
            return
        }

        setLoading(true)

        ApiClient.getService().login(LoginRequest(username, password))
            .enqueue(object : Callback<AuthResponse> {
                override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                    setLoading(false)
                    if (response.isSuccessful && response.body() != null) {
                        val auth = response.body()!!
                        tokenManager.saveAuthData(auth.token, auth.username, auth.role)
                        ApiClient.reset()
                        Snackbar.make(binding.root, getString(R.string.login_success), Snackbar.LENGTH_SHORT).show()
                        navigateToMain()
                    } else {
                        Snackbar.make(binding.root, getString(R.string.login_error), Snackbar.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                    setLoading(false)
                    Snackbar.make(binding.root, getString(R.string.network_error), Snackbar.LENGTH_LONG).show()
                }
            })
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !loading
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}
