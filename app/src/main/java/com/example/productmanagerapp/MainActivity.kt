package com.example.productmanager

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.productmanager.adapter.ProductAdapter
import com.example.productmanager.databinding.ActivityMainBinding
import com.example.productmanager.model.Product
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.ktx.storage
import java.util.UUID

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var storage: FirebaseStorage
    private lateinit var productAdapter: ProductAdapter
    private val productsList = mutableListOf<Product>()

    private var selectedFileUri: Uri? = null
    private var currentEditingProduct: Product? = null
    private var isEditMode = false

    // File picker launcher
    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedFileUri = it
            binding.ivPreview.visibility = android.view.View.VISIBLE
            binding.tvFileName.visibility = android.view.View.VISIBLE

            // Load preview
            try {
                Glide.with(this)
                    .load(uri)
                    .into(binding.ivPreview)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // Show file name
            val fileName = getFileName(uri)
            binding.tvFileName.text = "Đã chọn: $fileName"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)

            // Initialize Firebase
            db = Firebase.firestore
            auth = Firebase.auth
            storage = Firebase.storage

            // Check if user is logged in
            if (auth.currentUser == null) {
                navigateToLogin()
                return
            }

            // Setup toolbar
            setSupportActionBar(binding.toolbar)

            // Setup RecyclerView
            setupRecyclerView()

            // Load products from Firestore
            loadProducts()

            // File select button
            binding.btnSelectFile.setOnClickListener {
                filePickerLauncher.launch("*/*")
            }

            // Add/Update product button
            binding.btnAddProduct.setOnClickListener {
                if (isEditMode) {
                    updateProduct()
                } else {
                    addProduct()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Lỗi khởi tạo: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                logout()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(
            productsList,
            onEditClick = { product -> enterEditMode(product) },
            onDeleteClick = { product -> deleteProduct(product) }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = productAdapter
        }
    }

    private fun loadProducts() {
        db.collection("products")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Toast.makeText(this, "Lỗi: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val products = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Product::class.java)?.apply {
                            id = doc.id
                        }
                    }
                    productsList.clear()
                    productsList.addAll(products)
                    productAdapter.notifyDataSetChanged()
                }
            }
    }

    private fun enterEditMode(product: Product) {
        isEditMode = true
        currentEditingProduct = product

        // Fill form with product data
        binding.etProductName.setText(product.title)
        binding.etProductCategory.setText(product.description)
        binding.etProductPrice.setText(product.price.toInt().toString())

        // Show existing file
        if (product.fileUrl.isNotEmpty()) {
            binding.ivPreview.visibility = android.view.View.VISIBLE
            binding.tvFileName.visibility = android.view.View.VISIBLE
            binding.tvFileName.text = "File hiện tại"

            try {
                Glide.with(this)
                    .load(product.fileUrl)
                    .into(binding.ivPreview)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Change button text
        binding.btnAddProduct.text = "CẬP NHẬT SẢN PHẨM"

        // Scroll to top
        binding.scrollView.smoothScrollTo(0, 0)
    }

    private fun exitEditMode() {
        isEditMode = false
        currentEditingProduct = null
        selectedFileUri = null

        // Clear form
        binding.etProductName.text?.clear()
        binding.etProductCategory.text?.clear()
        binding.etProductPrice.text?.clear()
        binding.ivPreview.visibility = android.view.View.GONE
        binding.tvFileName.visibility = android.view.View.GONE

        // Change button text back
        binding.btnAddProduct.text = "THÊM SẢN PHẨM"
    }

    private fun addProduct() {
        val name = binding.etProductName.text.toString().trim()
        val category = binding.etProductCategory.text.toString().trim()
        val priceText = binding.etProductPrice.text.toString().trim()

        if (name.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên sản phẩm", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceText.toDoubleOrNull() ?: 0.0

        if (selectedFileUri != null) {
            uploadFileAndAddProduct(name, category, price)
        } else {
            // Add product without file
            val product = Product(
                title = name,
                description = category,
                price = price,
                fileUrl = ""
            )
            saveProduct(product)
        }
    }

    private fun updateProduct() {
        val product = currentEditingProduct ?: return

        val name = binding.etProductName.text.toString().trim()
        val category = binding.etProductCategory.text.toString().trim()
        val priceText = binding.etProductPrice.text.toString().trim()

        if (name.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên sản phẩm", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceText.toDoubleOrNull() ?: 0.0

        if (selectedFileUri != null) {
            // Upload new file
            uploadFileAndUpdateProduct(product.id, name, category, price)
        } else {
            // Keep existing file
            val updatedProduct = Product(
                id = product.id,
                title = name,
                description = category,
                price = price,
                fileUrl = product.fileUrl
            )
            saveUpdateProduct(updatedProduct)
        }
    }

    private fun uploadFileAndAddProduct(name: String, category: String, price: Double) {
        val fileUri = selectedFileUri ?: return

        Toast.makeText(this, "Đang tải file lên...", Toast.LENGTH_SHORT).show()

        val fileName = "${UUID.randomUUID()}_${getFileName(fileUri)}"
        val storageRef = storage.reference.child("products/$fileName")

        storageRef.putFile(fileUri)
            .addOnSuccessListener {
                storageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                    val product = Product(
                        title = name,
                        description = category,
                        price = price,
                        fileUrl = downloadUri.toString()
                    )
                    saveProduct(product)
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi tải file: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun uploadFileAndUpdateProduct(productId: String, name: String, category: String, price: Double) {
        val fileUri = selectedFileUri ?: return

        Toast.makeText(this, "Đang tải file lên...", Toast.LENGTH_SHORT).show()

        val fileName = "${UUID.randomUUID()}_${getFileName(fileUri)}"
        val storageRef = storage.reference.child("products/$fileName")

        storageRef.putFile(fileUri)
            .addOnSuccessListener {
                storageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                    val updatedProduct = Product(
                        id = productId,
                        title = name,
                        description = category,
                        price = price,
                        fileUrl = downloadUri.toString()
                    )
                    saveUpdateProduct(updatedProduct)
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi tải file: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun saveProduct(product: Product) {
        db.collection("products")
            .add(product)
            .addOnSuccessListener {
                Toast.makeText(this, "Thêm sản phẩm thành công!", Toast.LENGTH_SHORT).show()
                exitEditMode()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveUpdateProduct(product: Product) {
        val productMap = hashMapOf(
            "title" to product.title,
            "description" to product.description,
            "price" to product.price,
            "fileUrl" to product.fileUrl
        )

        db.collection("products")
            .document(product.id)
            .update(productMap as Map<String, Any>)
            .addOnSuccessListener {
                Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show()
                exitEditMode()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun deleteProduct(product: Product) {
        AlertDialog.Builder(this)
            .setTitle("Xác Nhận Xóa")
            .setMessage("Bạn có chắc muốn xóa sản phẩm '${product.title}'?")
            .setPositiveButton("Xóa") { _, _ ->
                db.collection("products")
                    .document(product.id)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Xóa thành công!", Toast.LENGTH_SHORT).show()

                        // Delete file from storage if exists
                        if (product.fileUrl.isNotEmpty()) {
                            try {
                                storage.getReferenceFromUrl(product.fileUrl).delete()
                            } catch (e: Exception) {
                                // Ignore if file doesn't exist
                            }
                        }

                        // Exit edit mode if deleting current editing product
                        if (isEditMode && currentEditingProduct?.id == product.id) {
                            exitEditMode()
                        }
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun getFileName(uri: Uri): String {
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor = contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val index = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) {
                        result = it.getString(index)
                    }
                }
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/')
            if (cut != -1 && cut != null) {
                result = result?.substring(cut + 1)
            }
        }
        return result ?: "unknown"
    }

    private fun logout() {
        AlertDialog.Builder(this)
            .setTitle("Đăng Xuất")
            .setMessage("Bạn có chắc muốn đăng xuất?")
            .setPositiveButton("Đăng Xuất") { _, _ ->
                auth.signOut()
                navigateToLogin()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}
