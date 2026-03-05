package com.finans.finansstoktakip

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.finans.finansstoktakip.activity.*
import com.finans.finansstoktakip.databinding.ActivityMainBinding
import com.finans.finansstoktakip.network.ApiClient
import com.finans.finansstoktakip.utils.TokenManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tokenManager = TokenManager(this)
        ApiClient.init(this)

        // Check login
        if (!tokenManager.isLoggedIn()) {
            performLogout()
            return
        }

        setupUI()
    }

    private fun setupUI() {
        // Welcome
        val username = tokenManager.getUsername() ?: ""
        binding.tvWelcome.text = getString(R.string.welcome_message, username)
        binding.tvRole.text = if (tokenManager.isAdmin()) "Yönetici (Admin)" else "Kullanıcı (User)"
        binding.toolbar.subtitle = username

        // Show admin-only card
        if (tokenManager.isAdmin()) {
            binding.cardAddProduct.visibility = View.VISIBLE
        }

        // Navigation
        binding.cardProducts.setOnClickListener {
            startActivity(Intent(this, ProductListActivity::class.java))
        }

        binding.cardOrders.setOnClickListener {
            startActivity(Intent(this, OrderListActivity::class.java))
        }

        binding.cardCreateOrder.setOnClickListener {
            startActivity(Intent(this, CreateOrderActivity::class.java))
        }

        binding.cardAddProduct.setOnClickListener {
            startActivity(Intent(this, AddProductActivity::class.java))
        }

        // Logout
        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(getString(R.string.logout))
                .setMessage(getString(R.string.logout_confirm))
                .setPositiveButton(getString(R.string.yes)) { dialog, _ ->
                    dialog.dismiss()
                    performLogout()
                }
                .setNegativeButton(getString(R.string.no)) { dialog, _ ->
                    dialog.dismiss()
                }
                .setCancelable(true)
                .show()
        }
    }

    private fun performLogout() {
        tokenManager.clearSession()
        ApiClient.reset()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}