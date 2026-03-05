package com.finans.finansstoktakip.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.finans.finansstoktakip.R
import com.finans.finansstoktakip.databinding.ItemProductBinding
import com.finans.finansstoktakip.model.Product

class ProductAdapter(
    private var products: List<Product> = emptyList(),
    private val isAdmin: Boolean = false,
    private val onStockUpdate: ((Product) -> Unit)? = null
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    inner class ProductViewHolder(val binding: ItemProductBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        val ctx = holder.binding.root.context

        holder.binding.apply {
            tvProductName.text = product.name
            tvProductPrice.text = ctx.getString(R.string.price_format, product.price)

            if (product.stockQuantity <= 0) {
                tvStockQuantity.text = ctx.getString(R.string.out_of_stock)
                tvStockQuantity.setTextColor(ContextCompat.getColor(ctx, R.color.out_of_stock_text))
                stockBadge.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.out_of_stock_bg))
            } else {
                tvStockQuantity.text = ctx.getString(R.string.in_stock, product.stockQuantity)
                tvStockQuantity.setTextColor(ContextCompat.getColor(ctx, R.color.in_stock_text))
                stockBadge.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.status_shipped_bg))
            }

            if (isAdmin) {
                adminActions.visibility = android.view.View.VISIBLE
                btnUpdateStock.setOnClickListener { onStockUpdate?.invoke(product) }
            } else {
                adminActions.visibility = android.view.View.GONE
            }
        }
    }

    override fun getItemCount() = products.size

    fun updateData(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }
}
