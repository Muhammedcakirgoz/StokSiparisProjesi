package com.finans.finansstoktakip.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.finans.finansstoktakip.R
import com.finans.finansstoktakip.adapter.OrderAdapter
import com.finans.finansstoktakip.databinding.ActivityOrderListBinding
import com.finans.finansstoktakip.model.OrderPageResponse
import com.finans.finansstoktakip.network.ApiClient
import com.google.android.material.snackbar.Snackbar
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OrderListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderListBinding
    private lateinit var adapter: OrderAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ApiClient.init(this)
        binding.toolbar.setNavigationOnClickListener { finish() }

        adapter = OrderAdapter { order ->
            val intent = Intent(this, OrderDetailActivity::class.java)
            intent.putExtra("order_id", order.id)
            startActivity(intent)
        }

        binding.rvOrders.layoutManager = LinearLayoutManager(this)
        binding.rvOrders.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener { loadOrders() }

        loadOrders()
    }

    override fun onResume() {
        super.onResume()
        loadOrders()
    }

    private fun loadOrders() {
        binding.progressBar.visibility = View.VISIBLE
        binding.emptyState.visibility = View.GONE

        ApiClient.getService().getOrders(page = 0, size = 50)
            .enqueue(object : Callback<OrderPageResponse> {
                override fun onResponse(call: Call<OrderPageResponse>, response: Response<OrderPageResponse>) {
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false

                    if (response.isSuccessful && response.body() != null) {
                        val orders = response.body()!!.content
                        adapter.updateData(orders)
                        binding.emptyState.visibility = if (orders.isEmpty()) View.VISIBLE else View.GONE
                    } else {
                        Snackbar.make(binding.root, getString(R.string.error_occurred), Snackbar.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<OrderPageResponse>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false
                    Snackbar.make(binding.root, getString(R.string.network_error), Snackbar.LENGTH_LONG).show()
                }
            })
    }
}
