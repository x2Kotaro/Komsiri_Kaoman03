package com.komsiri.productmanagment

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.komsiri.productmanagment.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var dbHelper: ProductDbHelper
    private lateinit var productAdapter: ProductAdapter

    private val addProductLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            loadProducts() // โหลดข้อมูลใหม่หลังจากเพิ่มหรือแก้ไข
        }
    }

    private val editProductLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            loadProducts() // โหลดข้อมูลใหม่หลังจากเพิ่มหรือแก้ไข
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ตั้งค่า Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "จัดการสินค้า"

        // เริ่มต้นคลาสตัวช่วยฐานข้อมูล
        dbHelper = ProductDbHelper(this)

        // ตั้งค่า RecyclerView
        binding.recyclerViewProducts.layoutManager = LinearLayoutManager(this)

        // เพิ่ม spacing ระหว่าง items
        val itemDecoration = androidx.recyclerview.widget.DividerItemDecoration(this, LinearLayoutManager.VERTICAL)
        binding.recyclerViewProducts.addItemDecoration(itemDecoration)

        productAdapter = ProductAdapter(
            emptyList(),
            onItemClick = { product -> showProductDetail(product) },
            onEditClick = { product -> editProduct(product) },
            onDeleteClick = { product -> deleteProduct(product) }
        )
        binding.recyclerViewProducts.adapter = productAdapter

        // ปุ่มเพิ่มสินค้า (FAB)
        binding.fabAddProduct.setOnClickListener {
            openAddProductActivity()
        }

        // โหลดข้อมูลสินค้า
        loadProducts()
    }

    private fun openAddProductActivity() {
        val intent = Intent(this, AddEditProductActivity::class.java)
        addProductLauncher.launch(intent)
    }

    private fun loadProducts() {
        val products = dbHelper.getAllProducts()
        productAdapter.updateProducts(products)
        // แสดงข้อความเมื่อไม่มีสินค้า
        if (products.isEmpty()) {
            // TODO: แสดงข้อความว่าไม่มีสินค้า
        }
    }

    private fun showProductDetail(product: Product) {
        val intent = Intent(this, ProductDetailActivity::class.java)
        intent.putExtra("product_id", product.id)
        startActivity(intent)
    }

    private fun editProduct(product: Product) {
        val intent = Intent(this, AddEditProductActivity::class.java)
        intent.putExtra("product_id", product.id)
        editProductLauncher.launch(intent)
    }

    private fun deleteProduct(product: Product) {
        // แสดง dialog ยืนยันการลบ
        android.app.AlertDialog.Builder(this)
            .setTitle("ลบสินค้า")
            .setMessage("คุณแน่ใจว่าต้องการลบ ${product.name}?")
            .setPositiveButton("ใช่") { _, _ ->
                dbHelper.deleteProduct(product.id)
                loadProducts() // โหลดข้อมูลใหม่
            }
            .setNegativeButton("ไม่", null)
            .show()
    }
}