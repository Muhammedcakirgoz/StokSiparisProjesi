package com.finans.finansstoktakip.activity

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.finans.finansstoktakip.R
import com.finans.finansstoktakip.adapter.OrderProductAdapter
import com.finans.finansstoktakip.databinding.ActivityCreateOrderBinding
import com.finans.finansstoktakip.model.*
import com.finans.finansstoktakip.network.ApiClient
import com.google.android.material.snackbar.Snackbar
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CreateOrderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateOrderBinding
    private lateinit var adapter: OrderProductAdapter
    private var cartItemCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateOrderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ApiClient.init(this)
        binding.toolbar.setNavigationOnClickListener { finish() }

        adapter = OrderProductAdapter { _, _ ->
            updateCartInfo()
        }

        binding.rvProducts.layoutManager = LinearLayoutManager(this)
        binding.rvProducts.adapter = adapter

        binding.btnPlaceOrder.setOnClickListener { placeOrder() }

        loadProducts()
    }

    private fun loadProducts() {
        binding.progressBar.visibility = View.VISIBLE

        ApiClient.getService().getProducts().enqueue(object : Callback<List<Product>> {
            override fun onResponse(call: Call<List<Product>>, response: Response<List<Product>>) {
                binding.progressBar.visibility = View.GONE
                if (response.isSuccessful && response.body() != null) {
                    adapter.updateData(response.body()!!)
                } else {
                    Snackbar.make(binding.root, getString(R.string.error_occurred), Snackbar.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<List<Product>>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                Snackbar.make(binding.root, getString(R.string.network_error), Snackbar.LENGTH_LONG).show()
            }
        })
    }

    private fun updateCartInfo() {
        val selectedItems = adapter.getSelectedItems()
        cartItemCount = selectedItems.values.sum()

        if (cartItemCount > 0) {
            binding.tvCartInfo.text = getString(R.string.cart_items, cartItemCount)
        } else {
            binding.tvCartInfo.text = getString(R.string.empty_cart)
        }
    }

    private fun placeOrder() {
        val selectedItems = adapter.getSelectedItems()

        if (selectedItems.isEmpty()) {
            Snackbar.make(binding.root, getString(R.string.empty_cart), Snackbar.LENGTH_LONG).show()
            return
        }

        val orderItems = selectedItems.map { (productId, quantity) ->
            OrderItemRequest(productId, quantity)
        }

        binding.btnPlaceOrder.isEnabled = false

        ApiClient.getService().createOrder(OrderRequest(orderItems))
            .enqueue(object : Callback<Order> {
                override fun onResponse(call: Call<Order>, response: Response<Order>) {
                    binding.btnPlaceOrder.isEnabled = true
                    if (response.isSuccessful) {
                        Snackbar.make(binding.root, getString(R.string.create_order_success), Snackbar.LENGTH_SHORT).show()
                        setResult(RESULT_OK)
                        finish()
                    } else {
                        Snackbar.make(binding.root, getString(R.string.create_order_error), Snackbar.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<Order>, t: Throwable) {
                    binding.btnPlaceOrder.isEnabled = true
                    Snackbar.make(binding.root, getString(R.string.network_error), Snackbar.LENGTH_LONG).show()
                }
            })
    }
}
