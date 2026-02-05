package com.komsiri.productmanagment

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.komsiri.productmanagment.databinding.ActivityAddEditProductBinding
import java.io.File
import java.io.FileOutputStream

class AddEditProductActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddEditProductBinding
    private lateinit var dbHelper: ProductDbHelper
    private var productId: Int = -1
    private var imagePath: String? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val selectedImageUri: Uri? = result.data?.data
            selectedImageUri?.let { uri ->
                try {
                    // บันทึกรูปภาพไปยัง internal storage
                    imagePath = saveImageToInternalStorage(uri)
                    // แสดงรูปภาพที่เลือก
                    Glide.with(this)
                        .load(uri)
                        .placeholder(R.drawable.ic_image_placeholder)
                        .error(R.drawable.ic_image_placeholder)
                        .into(binding.imageViewProduct)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // ใช้ ViewBinding แทน
        binding = ActivityAddEditProductBinding.inflate(layoutInflater)
        setContentView(binding.root)
        dbHelper = ProductDbHelper(this)

        // ตรวจสอบว่าเป็นการแก้ไขหรือเพิ่มใหม่
        productId = intent.getIntExtra("product_id", -1)
        if (productId != -1) {
            // โหมดแก้ไข - โหลดข้อมูลสินค้า
            val product = dbHelper.getProductById(productId)
            product?.let {
                binding.editTextName.setText(it.name)
                binding.editTextDescription.setText(it.description)
                binding.editTextPrice.setText(it.price.toString())
                binding.editTextQuantity.setText(it.quantity.toString())
                imagePath = it.imagePath
                // แสดงรูปภาพถ้ามี
                if (!imagePath.isNullOrEmpty()) {
                    Glide.with(this)
                        .load(imagePath)
                        .placeholder(R.drawable.ic_image_placeholder)
                        .into(binding.imageViewProduct)
                }
            }
        }

        // ปุ่มเลือกรูปภาพ
        binding.buttonSelectImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            pickImageLauncher.launch(intent)
        }

        // ปุ่มบันทึก
        binding.buttonSave.setOnClickListener {
            saveProduct()
        }
    }


    private fun saveImageToInternalStorage(uri: Uri): String? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val file = File(filesDir, "product_${System.currentTimeMillis()}.jpg")
            inputStream?.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun saveProduct() {
        val name = binding.editTextName.text?.toString()?.trim() ?: ""
        val description = binding.editTextDescription.text?.toString()?.trim() ?: ""
        val priceText = binding.editTextPrice.text?.toString()?.trim() ?: ""
        val quantityText = binding.editTextQuantity.text?.toString()?.trim() ?: ""

        if (name.isEmpty()) {
            binding.editTextName.error = "กรุณากรอกชื่อสินค้า"
            return
        }
        if (priceText.isEmpty()) {
            binding.editTextPrice.error = "กรุณากรอกราคา"
            return
        }
        if (quantityText.isEmpty()) {
            binding.editTextQuantity.error = "กรุณากรอกจำนวน"
            return
        }

        val price = priceText.toDoubleOrNull() ?: 0.0
        val quantity = quantityText.toIntOrNull() ?: 0

        try {
            val product = Product(productId, name, description, price, quantity, imagePath)
            if (productId == -1) {
                // เพิ่มสินค้าใหม่
                dbHelper.addProduct(product)
            } else {
                // แก้ไขสินค้า
                dbHelper.updateProduct(product)
            }
            setResult(RESULT_OK)
            finish()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}