package com.komsiri.productmanagment

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.komsiri.productmanagment.databinding.ActivityProductDetailBinding

class ProductDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProductDetailBinding
    private lateinit var dbHelper: ProductDbHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = ProductDbHelper(this)

        val productId = intent.getIntExtra("product_id", -1)
        if (productId != -1) {
            val product = dbHelper.getProductById(productId)
            product?.let {
                displayProduct(it)
            }
        }
    }

    private fun displayProduct(product: Product) {
        try {
            // แสดงรูปภาพ
            if (!product.imagePath.isNullOrEmpty()) {
                Glide.with(this)
                    .load(product.imagePath)
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_placeholder)
                    .into(binding.imageViewProduct)
            } else {
                binding.imageViewProduct.setImageResource(R.drawable.ic_image_placeholder)
            }

            binding.textViewName.text = product.name
            binding.textViewDescription.text = product.description
            binding.textViewPrice.text = "ราคา: ${product.price} บาท"
            binding.textViewQuantity.text = "จำนวน: ${product.quantity} ชิ้น"
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}