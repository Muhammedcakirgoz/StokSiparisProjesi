package com.finans.finansstoktakip.activity

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.finans.finansstoktakip.R
import com.finans.finansstoktakip.databinding.ActivityAddProductBinding
import com.finans.finansstoktakip.model.Product
import com.finans.finansstoktakip.model.ProductRequest
import com.finans.finansstoktakip.network.ApiClient
import com.google.android.material.snackbar.Snackbar
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddProductBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ApiClient.init(this)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnAddProduct.setOnClickListener { addProduct() }
    }

    private fun addProduct() {
        val name = binding.etName.text.toString().trim()
        val priceStr = binding.etPrice.text.toString().trim()
        val stockStr = binding.etStock.text.toString().trim()

        // Validation
        var hasError = false
        if (name.isEmpty()) {
            binding.tilName.error = getString(R.string.field_required)
            hasError = true
        } else binding.tilName.error = null

        if (priceStr.isEmpty()) {
            binding.tilPrice.error = getString(R.string.field_required)
            hasError = true
        } else binding.tilPrice.error = null

        if (stockStr.isEmpty()) {
            binding.tilStock.error = getString(R.string.field_required)
            hasError = true
        } else binding.tilStock.error = null

        if (hasError) return

        val price = priceStr.toDoubleOrNull()
        val stock = stockStr.toIntOrNull()

        if (price == null || price <= 0) {
            binding.tilPrice.error = "Geçerli bir fiyat girin"
            return
        }
        if (stock == null || stock < 0) {
            binding.tilStock.error = "Geçerli bir stok miktarı girin"
            return
        }

        setLoading(true)

        ApiClient.getService().addProduct(ProductRequest(name, price, stock))
            .enqueue(object : Callback<Product> {
                override fun onResponse(call: Call<Product>, response: Response<Product>) {
                    setLoading(false)
                    if (response.isSuccessful) {
                        Snackbar.make(binding.root, getString(R.string.add_product_success), Snackbar.LENGTH_SHORT).show()
                        // Clear form
                        binding.etName.text?.clear()
                        binding.etPrice.text?.clear()
                        binding.etStock.text?.clear()
                        setResult(RESULT_OK)
                        finish()
                    } else {
                        Snackbar.make(binding.root, getString(R.string.add_product_error), Snackbar.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<Product>, t: Throwable) {
                    setLoading(false)
                    Snackbar.make(binding.root, getString(R.string.network_error), Snackbar.LENGTH_LONG).show()
                }
            })
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnAddProduct.isEnabled = !loading
    }
}
