package com.finans.finansstoktakip.activity

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.finans.finansstoktakip.R
import com.finans.finansstoktakip.adapter.OrderAdapter
import com.finans.finansstoktakip.adapter.OrderDetailAdapter
import com.finans.finansstoktakip.databinding.ActivityOrderDetailBinding
import com.finans.finansstoktakip.model.Order
import com.finans.finansstoktakip.model.OrderStatusRequest
import com.finans.finansstoktakip.network.ApiClient
import com.finans.finansstoktakip.utils.TokenManager
import com.google.android.material.snackbar.Snackbar
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OrderDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderDetailBinding
    private lateinit var itemAdapter: OrderDetailAdapter
    private lateinit var tokenManager: TokenManager
    private var orderId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tokenManager = TokenManager(this)
        ApiClient.init(this)

        orderId = intent.getLongExtra("order_id", 0)
        binding.toolbar.setNavigationOnClickListener { finish() }

        itemAdapter = OrderDetailAdapter()
        binding.rvOrderItems.layoutManager = LinearLayoutManager(this)
        binding.rvOrderItems.adapter = itemAdapter

        // Show status update for admin
        if (tokenManager.isAdmin()) {
            binding.btnUpdateStatus.visibility = View.VISIBLE
            binding.btnUpdateStatus.setOnClickListener { showStatusDialog() }
        }

        loadOrderDetail()
    }

    private fun loadOrderDetail() {
        binding.progressBar.visibility = View.VISIBLE

        ApiClient.getService().getOrderDetail(orderId)
            .enqueue(object : Callback<Order> {
                override fun onResponse(call: Call<Order>, response: Response<Order>) {
                    binding.progressBar.visibility = View.GONE
                    if (response.isSuccessful && response.body() != null) {
                        displayOrder(response.body()!!)
                    } else {
                        Snackbar.make(binding.root, getString(R.string.error_occurred), Snackbar.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<Order>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    Snackbar.make(binding.root, getString(R.string.network_error), Snackbar.LENGTH_LONG).show()
                }
            })
    }

    private fun displayOrder(order: Order) {
        binding.tvOrderId.text = getString(R.string.order_id, order.id)
        binding.tvTotalAmount.text = getString(R.string.price_format, order.totalAmount ?: 0.0)

        val dateStr = order.createdAt?.take(10) ?: "-"
        binding.tvDate.text = getString(R.string.order_date, dateStr)
        binding.tvUsername.text = "Kullanıcı: ${order.username ?: "-"}"

        // Status badge
        val (statusText, textColor, bgColor) = OrderAdapter.getStatusStyle(this, order.status)
        binding.tvStatus.text = statusText
        binding.tvStatus.setTextColor(textColor)
        binding.statusBadge.setCardBackgroundColor(bgColor)

        // Items
        order.items?.let { itemAdapter.updateData(it) }
    }

    private fun showStatusDialog() {
        val statuses = arrayOf("CREATED", "PAID", "SHIPPED", "CANCELLED")
        val statusLabels = arrayOf(
            getString(R.string.status_created),
            getString(R.string.status_paid),
            getString(R.string.status_shipped),
            getString(R.string.status_cancelled)
        )

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.select_status))
            .setItems(statusLabels) { _, which ->
                updateStatus(statuses[which])
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun updateStatus(status: String) {
        binding.progressBar.visibility = View.VISIBLE

        ApiClient.getService().updateOrderStatus(orderId, OrderStatusRequest(status))
            .enqueue(object : Callback<Order> {
                override fun onResponse(call: Call<Order>, response: Response<Order>) {
                    binding.progressBar.visibility = View.GONE
                    if (response.isSuccessful && response.body() != null) {
                        Snackbar.make(binding.root, getString(R.string.status_update_success), Snackbar.LENGTH_SHORT).show()
                        displayOrder(response.body()!!)
                    } else {
                        Snackbar.make(binding.root, getString(R.string.status_update_error), Snackbar.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<Order>, t: Throwable) {
                    binding.progressBar.visibility = View.GONE
                    Snackbar.make(binding.root, getString(R.string.network_error), Snackbar.LENGTH_LONG).show()
                }
            })
    }
}
