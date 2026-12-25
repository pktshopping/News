package com.example.model

import java.util.UUID

data class Product(
    val id: Long,
    val nameEn: String,
    val nameTa: String,
    val cat: String, // Vegetables, Oils, Masala, Pickles, News
    val base100g: Int,
    val img: String
)

data class CartItem(
    val id: Long,
    val nameEn: String,
    val nameTa: String,
    val wt: String, // 100g, 250g, 500g, 1kg
    val price: Int,
    var qty: Int
)

data class DeliveryAddress(
    val house: String,
    val street: String,
    val pincode: String
)

data class Order(
    val orderId: String = UUID.randomUUID().toString().take(6).uppercase(),
    val customerName: String,
    val customerPhone: String,
    val pincode: String,
    val address: String,
    val payMethod: String,
    val items: List<CartItem>,
    val totalAmount: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Pending"
)

data class NewsItem(
    val id: Long,
    val titleEn: String,
    val titleTa: String,
    val contentEn: String,
    val contentTa: String,
    val dateStr: String,
    val img: String
)
