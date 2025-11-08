package com.example.productmanager.model

data class Product(
    var id: String = "",
    val title: String = "",           // Tên sản phẩm
    val description: String = "",     // Loại sản phẩm
    val price: Double = 0.0,         // Giá sản phẩm
    val fileUrl: String = ""         // URL file/hình ảnh
)