package com.finans.finansstoktakip.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.finans.finansstoktakip.R
import com.finans.finansstoktakip.databinding.ItemOrderDetailBinding
import com.finans.finansstoktakip.model.OrderItem

class OrderDetailAdapter(
    private var items: List<OrderItem> = emptyList()
) : RecyclerView.Adapter<OrderDetailAdapter.ItemViewHolder>() {

    inner class ItemViewHolder(val binding: ItemOrderDetailBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val binding = ItemOrderDetailBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = items[position]
        val ctx = holder.binding.root.context

        holder.binding.apply {
            tvItemName.text = item.productName ?: "Ürün #${item.productId}"
            tvQuantity.text = ctx.getString(R.string.quantity_label, item.quantity)
            tvUnitPrice.text = ctx.getString(R.string.unit_price_label, item.unitPrice ?: 0.0)
            tvItemTotal.text = ctx.getString(R.string.price_format, item.totalPrice ?: 0.0)
        }
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<OrderItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
