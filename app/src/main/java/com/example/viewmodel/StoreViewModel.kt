package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.StoreRepository
import com.example.model.CartItem
import com.example.model.DeliveryAddress
import com.example.model.NewsItem
import com.example.model.Order
import com.example.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.*

class StoreViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StoreRepository(application)

    private val _products = MutableStateFlow<List<Product>>(repository.getProducts())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    private val _orders = MutableStateFlow<List<Order>>(repository.getOrders())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _news = MutableStateFlow<List<NewsItem>>(repository.getNews())
    val news: StateFlow<List<NewsItem>> = _news.asStateFlow()

    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart: StateFlow<List<CartItem>> = _cart.asStateFlow()

    private val _favourites = MutableStateFlow<List<Product>>(repository.getFavourites())
    val favourites: StateFlow<List<Product>> = _favourites.asStateFlow()

    private val _currentCategory = MutableStateFlow("All")
    val currentCategory: StateFlow<String> = _currentCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedTab = MutableStateFlow("home")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _isAdminOpen = MutableStateFlow(false)
    val isAdminOpen: StateFlow<Boolean> = _isAdminOpen.asStateFlow()

    private val _isCartOpen = MutableStateFlow(false)
    val isCartOpen: StateFlow<Boolean> = _isCartOpen.asStateFlow()

    private val _isReturnPolicyOpen = MutableStateFlow(false)
    val isReturnPolicyOpen: StateFlow<Boolean> = _isReturnPolicyOpen.asStateFlow()

    private val _isAddressPageOpen = MutableStateFlow(false)
    val isAddressPageOpen: StateFlow<Boolean> = _isAddressPageOpen.asStateFlow()

    private val _isFavouritesOpen = MutableStateFlow(false)
    val isFavouritesOpen: StateFlow<Boolean> = _isFavouritesOpen.asStateFlow()

    private val _isUserOrdersOpen = MutableStateFlow(false)
    val isUserOrdersOpen: StateFlow<Boolean> = _isUserOrdersOpen.asStateFlow()

    private val _savedDeliveryAddress = MutableStateFlow<DeliveryAddress?>(repository.getDeliveryAddress())
    val savedDeliveryAddress: StateFlow<DeliveryAddress?> = _savedDeliveryAddress.asStateFlow()

    private val _homeBanner = MutableStateFlow<String?>(repository.getHomeBanner())
    val homeBanner: StateFlow<String?> = _homeBanner.asStateFlow()

    private val _newOrderSiren = MutableStateFlow<Order?>(null)
    val newOrderSiren: StateFlow<Order?> = _newOrderSiren.asStateFlow()

    private val _isAlarmActive = MutableStateFlow(false)
    val isAlarmActive: StateFlow<Boolean> = _isAlarmActive.asStateFlow()

    val weightMultipliers = mapOf(
        "100g" to 1.0,
        "250g" to 2.4,
        "500g" to 4.7,
        "1kg" to 9.2
    )

    fun setCategory(cat: String) {
        _currentCategory.value = cat
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedTab(tab: String) {
        _selectedTab.value = tab
        if (tab == "cart") {
            setCartOpen(true)
        } else if (tab == "you") {
            setAdminOpen(false)
        }
    }

    fun setAdminOpen(open: Boolean) {
        _isAdminOpen.value = open
    }

    fun setCartOpen(open: Boolean) {
        _isCartOpen.value = open
    }

    fun setReturnPolicyOpen(open: Boolean) {
        _isReturnPolicyOpen.value = open
    }

    fun setAddressPageOpen(open: Boolean) {
        _isAddressPageOpen.value = open
    }

    fun setFavouritesOpen(open: Boolean) {
        _isFavouritesOpen.value = open
    }

    fun setUserOrdersOpen(open: Boolean) {
        _isUserOrdersOpen.value = open
    }

    fun toggleFavourite(product: Product) {
        val current = _favourites.value.toMutableList()
        val index = current.indexOfFirst { it.id == product.id }
        if (index == -1) {
            current.add(product)
        } else {
            current.removeAt(index)
        }
        _favourites.value = current
        repository.saveFavourites(current)
    }

    fun saveDeliveryAddress(house: String, street: String, pincode: String) {
        val addr = DeliveryAddress(house, street, pincode)
        _savedDeliveryAddress.value = addr
        repository.saveDeliveryAddress(addr)
    }

    fun setHomeBanner(uri: String?) {
        _homeBanner.value = uri
        repository.saveHomeBanner(uri)
    }

    fun setAlarmActive(active: Boolean) {
        _isAlarmActive.value = active
    }

    fun dismissSiren() {
        _newOrderSiren.value = null
    }

    fun addToCart(product: Product, weight: String) {
        val multiplier = weightMultipliers[weight] ?: 1.0
        val price = Math.round(product.base100g * multiplier).toInt()
        val currentCart = _cart.value.toMutableList()
        val existing = currentCart.find { it.id == product.id && it.wt == weight }
        if (existing != null) {
            existing.qty += 1
        } else {
            currentCart.add(CartItem(product.id, product.nameEn, product.nameTa, weight, price, 1))
        }
        _cart.value = currentCart
    }

    fun updateCartQty(item: CartItem, delta: Int) {
        val currentCart = _cart.value.toMutableList()
        val found = currentCart.find { it.id == item.id && it.wt == item.wt }
        if (found != null) {
            found.qty += delta
            if (found.qty <= 0) {
                currentCart.remove(found)
            }
        }
        _cart.value = currentCart
    }

    fun clearCart() {
        _cart.value = emptyList()
    }

    fun addProduct(nameEn: String, nameTa: String, cat: String, base100g: Int, img: String) {
        val newProd = Product(
            id = System.currentTimeMillis(),
            nameEn = nameEn,
            nameTa = nameTa,
            cat = cat,
            base100g = base100g,
            img = if (img.isBlank()) "https://images.unsplash.com/photo-1540420773420-3366772f4999?w=400" else img
        )
        val updated = listOf(newProd) + _products.value
        _products.value = updated
        repository.saveProducts(updated)
    }

    fun addNews(titleEn: String, titleTa: String, contentEn: String, contentTa: String, img: String) {
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        val item = NewsItem(
            id = System.currentTimeMillis(),
            titleEn = titleEn,
            titleTa = titleTa,
            contentEn = contentEn,
            contentTa = contentTa,
            dateStr = dateStr,
            img = if (img.isBlank()) "https://images.unsplash.com/photo-1540420773420-3366772f4999?w=400" else img
        )
        val updated = listOf(item) + _news.value
        _news.value = updated
        repository.saveNews(updated)
    }

    fun placeOrder(payMethod: String): Order? {
        val currentCart = _cart.value
        if (currentCart.isEmpty()) return null
        val addr = _savedDeliveryAddress.value ?: return null
        val total = currentCart.sumOf { it.price * it.qty }
        val order = Order(
            customerName = "PKT Customer",
            customerPhone = "9787373740",
            pincode = addr.pincode,
            address = "${addr.house}, ${addr.street}",
            payMethod = payMethod,
            items = currentCart,
            totalAmount = total
        )

        val updatedOrders = listOf(order) + _orders.value
        _orders.value = updatedOrders
        repository.saveOrders(updatedOrders)
        clearCart()
        setCartOpen(false)

        _newOrderSiren.value = order
        return order
    }
}
