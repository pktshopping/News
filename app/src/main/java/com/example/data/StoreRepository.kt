package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.Order
import com.example.model.Product
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class StoreRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("pkt_store_prefs", Context.MODE_PRIVATE)
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    private val productListType = Types.newParameterizedType(List::class.java, Product::class.java)
    private val orderListType = Types.newParameterizedType(List::class.java, Order::class.java)

    private val productAdapter = moshi.adapter<List<Product>>(productListType)
    private val orderAdapter = moshi.adapter<List<Order>>(orderListType)

    val defaultProducts = listOf(
        Product(1L, "Prawn Pickle", "இறால் ஊறுகாய்", "Pickles", 139, "https://images.unsplash.com/photo-1589135233689-d538047cee85?w=400"),
        Product(2L, "Pirandai Thokku", "பிரண்டை தொக்கு", "Pickles", 95, "https://images.unsplash.com/photo-1601050690597-df0568f70950?w=400"),
        Product(3L, "Uzhavan Kulambu Masala", "உழவன் குழம்பு மிளகாய் தூள்", "Masala", 65, "https://images.unsplash.com/photo-1596040033229-a9821ebd058d?w=400"),
        Product(4L, "Cold-Pressed Gingelly Oil", "மரசெக்கு நல்லெண்ணெய்", "Oils", 48, "https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?w=400"),
        Product(5L, "Fresh Country Tomatoes", "நாட்டுத் தக்காளி", "Vegetables", 8, "https://images.unsplash.com/photo-1592924357228-91a4daadcfea?w=400"),
        Product(6L, "Country Shallots (Small Onion)", "நாட்டு சின்ன வெங்காயம்", "Vegetables", 14, "https://images.unsplash.com/photo-1618512499448-4f06d4a2d8d8?w=400"),
        Product(7L, "Cold-Pressed Groundnut Oil", "மரசெக்கு கடலை எண்ணெய்", "Oils", 52, "https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?w=400"),
        Product(8L, "Mutton Chukka Masala", "மட்டன் சுக்கா மசாலா", "Masala", 85, "https://images.unsplash.com/photo-1596040033229-a9821ebd058d?w=400")
    )

    fun getProducts(): List<Product> {
        val json = prefs.getString("products_json", null)
        if (json.isNullOrEmpty()) {
            saveProducts(defaultProducts)
            return defaultProducts
        }
        return try {
            productAdapter.fromJson(json) ?: defaultProducts
        } catch (e: Exception) {
            defaultProducts
        }
    }

    fun saveProducts(products: List<Product>) {
        val json = productAdapter.toJson(products)
        prefs.edit().putString("products_json", json).apply()
    }

    fun getOrders(): List<Order> {
        val json = prefs.getString("orders_json", null)
        if (json.isNullOrEmpty()) return emptyList()
        return try {
            orderAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveOrders(orders: List<Order>) {
        val json = orderAdapter.toJson(orders)
        prefs.edit().putString("orders_json", json).apply()
    }
}
