package com.finans.finansstoktakip.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.finans.finansstoktakip.R
import com.finans.finansstoktakip.databinding.ItemOrderProductBinding
import com.finans.finansstoktakip.model.Product

class OrderProductAdapter(
    private var products: List<Product> = emptyList(),
    private val onQuantityChanged: (Product, Int) -> Unit
) : RecyclerView.Adapter<OrderProductAdapter.ProductViewHolder>() {

    private val quantities = mutableMapOf<Long, Int>()

    inner class ProductViewHolder(val binding: ItemOrderProductBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemOrderProductBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        val ctx = holder.binding.root.context
        val currentQty = quantities[product.id] ?: 0

        holder.binding.apply {
            tvProductName.text = product.name
            tvProductPrice.text = ctx.getString(R.string.price_format, product.price)
            tvQuantity.text = currentQty.toString()

            if (product.stockQuantity <= 0) {
                tvStock.text = ctx.getString(R.string.out_of_stock)
                tvStock.setTextColor(ContextCompat.getColor(ctx, R.color.out_of_stock_text))
                btnPlus.isEnabled = false
                btnMinus.isEnabled = false
            } else {
                tvStock.text = ctx.getString(R.string.in_stock, product.stockQuantity)
                tvStock.setTextColor(ContextCompat.getColor(ctx, R.color.in_stock_text))
                btnPlus.isEnabled = currentQty < product.stockQuantity
                btnMinus.isEnabled = currentQty > 0
            }

            btnPlus.setOnClickListener {
                if (currentQty < product.stockQuantity) {
                    val newQty = currentQty + 1
                    quantities[product.id] = newQty
                    tvQuantity.text = newQty.toString()
                    btnMinus.isEnabled = true
                    btnPlus.isEnabled = newQty < product.stockQuantity
                    onQuantityChanged(product, newQty)
                }
            }

            btnMinus.setOnClickListener {
                if (currentQty > 0) {
                    val newQty = currentQty - 1
                    quantities[product.id] = newQty
                    tvQuantity.text = newQty.toString()
                    btnPlus.isEnabled = true
                    btnMinus.isEnabled = newQty > 0
                    onQuantityChanged(product, newQty)
                }
            }
        }
    }

    override fun getItemCount() = products.size

    fun updateData(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }

    fun getSelectedItems(): Map<Long, Int> {
        return quantities.filter { it.value > 0 }
    }
}
