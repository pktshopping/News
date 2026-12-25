package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.DeliveryAddress
import com.example.model.NewsItem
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
    private val newsListType = Types.newParameterizedType(List::class.java, NewsItem::class.java)

    private val productAdapter = moshi.adapter<List<Product>>(productListType)
    private val orderAdapter = moshi.adapter<List<Order>>(orderListType)
    private val newsAdapter = moshi.adapter<List<NewsItem>>(newsListType)
    private val addressAdapter = moshi.adapter(DeliveryAddress::class.java)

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

    val defaultNews = listOf(
        NewsItem(
            id = 1L,
            titleEn = "Direct from Pattukkottai Farms: Fresh Harvest Daily at 5 AM",
            titleTa = "பட்டுக்கோட்டை பண்ணைகளில் இருந்து நேடியாக: தினமும் காலை 5 மணிக்கு புதிய காய்கறிகள்",
            contentEn = "All our vegetables are sourced directly from local farmers in Pattukkottai and surrounding villages (614601, 614602), ensuring 100% freshness without chemical ripening.",
            contentTa = "எங்கள் காய்கறிகள் அனைத்தும் பட்டுக்கோட்டை மற்றும் சுற்றியுள்ள கிராமங்களில் உள்ள விவசாயிகளிடமிருந்து நேரடியாகப் பெறப்படுகின்றன.",
            dateStr = "24 Dec 2026",
            img = "https://images.unsplash.com/photo-1540420773420-3366772f4999?w=400"
        ),
        NewsItem(
            id = 2L,
            titleEn = "Pongal Special Cold-Pressed Oils & Spices Pre-booking Open",
            titleTa = "பொங்கல் சிறப்பு மரசெக்கு எண்ணெய் மற்றும் மசாலாப் பொருட்கள் முன்பதிவு தொடக்கம்",
            contentEn = "Pre-book your pure wood-pressed sesame, groundnut, and coconut oils along with traditional Uzhavan masalas for Pongal festival with free home delivery.",
            contentTa = "பொங்கல் திருநாளை முன்னிட்டு தூய்மையான மரசெக்கு நல்லெண்ணெய், கடலை எண்ணெய் மற்றும் உழவன் மசாலாக்களை முன்பதிவு செய்யுங்கள்.",
            dateStr = "23 Dec 2026",
            img = "https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?w=400"
        )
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

    fun getNews(): List<NewsItem> {
        val json = prefs.getString("news_json", null)
        if (json.isNullOrEmpty()) {
            saveNews(defaultNews)
            return defaultNews
        }
        return try {
            newsAdapter.fromJson(json) ?: defaultNews
        } catch (e: Exception) {
            defaultNews
        }
    }

    fun saveNews(news: List<NewsItem>) {
        val json = newsAdapter.toJson(news)
        prefs.edit().putString("news_json", json).apply()
    }

    fun getHomeBanner(): String? {
        return prefs.getString("pkt_home_banner", null)
    }

    fun saveHomeBanner(uri: String?) {
        if (uri == null) {
            prefs.edit().remove("pkt_home_banner").apply()
        } else {
            prefs.edit().putString("pkt_home_banner", uri).apply()
        }
    }

    fun getDeliveryAddress(): DeliveryAddress? {
        val json = prefs.getString("pkt_delivery_address", null)
        if (json.isNullOrEmpty()) return null
        return try {
            addressAdapter.fromJson(json)
        } catch (e: Exception) {
            null
        }
    }

    fun saveDeliveryAddress(address: DeliveryAddress?) {
        if (address == null) {
            prefs.edit().remove("pkt_delivery_address").apply()
        } else {
            val json = addressAdapter.toJson(address)
            prefs.edit().putString("pkt_delivery_address", json).apply()
        }
    }

    fun getFavourites(): List<Product> {
        val json = prefs.getString("favourites_json", null)
        if (json.isNullOrEmpty()) return emptyList()
        return try {
            productAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveFavourites(favourites: List<Product>) {
        val json = productAdapter.toJson(favourites)
        prefs.edit().putString("favourites_json", json).apply()
    }
}
