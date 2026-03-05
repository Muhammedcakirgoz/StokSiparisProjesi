package com.finans.finansstoktakip.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.finans.finansstoktakip.MainActivity
import com.finans.finansstoktakip.R
import com.finans.finansstoktakip.databinding.ActivityRegisterBinding
import com.finans.finansstoktakip.model.RegisterRequest
import com.finans.finansstoktakip.model.AuthResponse
import com.finans.finansstoktakip.network.ApiClient
import com.finans.finansstoktakip.utils.TokenManager
import com.google.android.material.snackbar.Snackbar
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tokenManager = TokenManager(this)
        ApiClient.init(this)

        binding.btnRegister.setOnClickListener { performRegister() }
        binding.btnGoLogin.setOnClickListener { finish() }
    }

    private fun performRegister() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val role = if (binding.rbAdmin.isChecked) "ROLE_ADMIN" else "ROLE_USER"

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

        setLoading(true)

        ApiClient.getService().register(RegisterRequest(username, password, role))
            .enqueue(object : Callback<AuthResponse> {
                override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                    setLoading(false)
                    if (response.isSuccessful && response.body() != null) {
                        val auth = response.body()!!
                        tokenManager.saveAuthData(auth.token, auth.username, auth.role)
                        ApiClient.reset()
                        Snackbar.make(binding.root, getString(R.string.register_success), Snackbar.LENGTH_SHORT).show()
                        val intent = Intent(this@RegisterActivity, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    } else {
                        Snackbar.make(binding.root, getString(R.string.register_error), Snackbar.LENGTH_LONG).show()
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
        binding.btnRegister.isEnabled = !loading
    }
}
