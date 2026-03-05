package com.finans.finansstoktakip.activity

import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.finans.finansstoktakip.R
import com.finans.finansstoktakip.adapter.ProductAdapter
import com.finans.finansstoktakip.databinding.ActivityProductListBinding
import com.finans.finansstoktakip.model.Product
import com.finans.finansstoktakip.model.StockUpdateRequest
import com.finans.finansstoktakip.network.ApiClient
import com.finans.finansstoktakip.utils.TokenManager
import com.google.android.material.snackbar.Snackbar
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProductListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductListBinding
    private lateinit var adapter: ProductAdapter
    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tokenManager = TokenManager(this)
        ApiClient.init(this)

        binding.toolbar.setNavigationOnClickListener { finish() }

        adapter = ProductAdapter(
            isAdmin = tokenManager.isAdmin(),
            onStockUpdate = { product -> showStockUpdateDialog(product) }
        )

        binding.rvProducts.layoutManager = LinearLayoutManager(this)
        binding.rvProducts.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener { loadProducts() }

        loadProducts()
    }

    private fun loadProducts() {
        binding.progressBar.visibility = View.VISIBLE
        binding.emptyState.visibility = View.GONE

        ApiClient.getService().getProducts().enqueue(object : Callback<List<Product>> {
            override fun onResponse(call: Call<List<Product>>, response: Response<List<Product>>) {
                binding.progressBar.visibility = View.GONE
                binding.swipeRefresh.isRefreshing = false

                if (response.isSuccessful && response.body() != null) {
                    val products = response.body()!!
                    adapter.updateData(products)
                    binding.emptyState.visibility = if (products.isEmpty()) View.VISIBLE else View.GONE
                } else {
                    Snackbar.make(binding.root, getString(R.string.error_occurred), Snackbar.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<List<Product>>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                binding.swipeRefresh.isRefreshing = false
                Snackbar.make(binding.root, getString(R.string.network_error), Snackbar.LENGTH_LONG).show()
            }
        })
    }

    private fun showStockUpdateDialog(product: Product) {
        val editText = EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            hint = getString(R.string.new_stock_quantity)
            setText(product.stockQuantity.toString())
            setPadding(60, 40, 60, 40)
        }

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.update_stock))
            .setMessage("${product.name}")
            .setView(editText)
            .setPositiveButton(getString(R.string.update)) { _, _ ->
                val newQty = editText.text.toString().toIntOrNull()
                if (newQty != null) {
                    updateStock(product.id, newQty)
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun updateStock(productId: Long, quantity: Int) {
        ApiClient.getService().updateStock(productId, StockUpdateRequest(quantity))
            .enqueue(object : Callback<Product> {
                override fun onResponse(call: Call<Product>, response: Response<Product>) {
                    if (response.isSuccessful) {
                        Snackbar.make(binding.root, getString(R.string.update_stock_success), Snackbar.LENGTH_SHORT).show()
                        loadProducts()
                    } else {
                        Snackbar.make(binding.root, getString(R.string.update_stock_error), Snackbar.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<Product>, t: Throwable) {
                    Snackbar.make(binding.root, getString(R.string.network_error), Snackbar.LENGTH_LONG).show()
                }
            })
    }
}
