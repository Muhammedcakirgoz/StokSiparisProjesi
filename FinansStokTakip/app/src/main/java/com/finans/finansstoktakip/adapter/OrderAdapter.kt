package com.finans.finansstoktakip.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.finans.finansstoktakip.R
import com.finans.finansstoktakip.databinding.ItemOrderBinding
import com.finans.finansstoktakip.model.Order

class OrderAdapter(
    private var orders: List<Order> = emptyList(),
    private val onClick: (Order) -> Unit
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    inner class OrderViewHolder(val binding: ItemOrderBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        val ctx = holder.binding.root.context

        holder.binding.apply {
            tvOrderId.text = ctx.getString(R.string.order_id, order.id)
            tvTotal.text = ctx.getString(R.string.price_format, order.totalAmount ?: 0.0)

            val dateStr = order.createdAt?.take(10) ?: "-"
            tvDate.text = ctx.getString(R.string.order_date, dateStr)

            // Status styling
            val (statusText, textColor, bgColor) = getStatusStyle(ctx, order.status)
            tvStatus.text = statusText
            tvStatus.setTextColor(textColor)
            statusBadge.setCardBackgroundColor(bgColor)

            root.setOnClickListener { onClick(order) }
        }
    }

    override fun getItemCount() = orders.size

    fun updateData(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }

    companion object {
        fun getStatusStyle(ctx: android.content.Context, status: String): Triple<String, Int, Int> {
            return when (status.uppercase()) {
                "CREATED" -> Triple(
                    ctx.getString(R.string.status_created),
                    ContextCompat.getColor(ctx, R.color.status_created),
                    ContextCompat.getColor(ctx, R.color.status_created_bg)
                )
                "PAID" -> Triple(
                    ctx.getString(R.string.status_paid),
                    ContextCompat.getColor(ctx, R.color.status_paid),
                    ContextCompat.getColor(ctx, R.color.status_paid_bg)
                )
                "SHIPPED" -> Triple(
                    ctx.getString(R.string.status_shipped),
                    ContextCompat.getColor(ctx, R.color.status_shipped),
                    ContextCompat.getColor(ctx, R.color.status_shipped_bg)
                )
                "CANCELLED" -> Triple(
                    ctx.getString(R.string.status_cancelled),
                    ContextCompat.getColor(ctx, R.color.status_cancelled),
                    ContextCompat.getColor(ctx, R.color.status_cancelled_bg)
                )
                else -> Triple(
                    status,
                    ContextCompat.getColor(ctx, R.color.on_surface),
                    ContextCompat.getColor(ctx, R.color.surface_variant)
                )
            }
        }
    }
}
