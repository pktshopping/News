package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.NewsItem
import com.example.model.Product
import com.example.viewmodel.StoreViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(viewModel: StoreViewModel) {
    val products by viewModel.products.collectAsState()
    val newsList by viewModel.news.collectAsState()
    val cart by viewModel.cart.collectAsState()
    val currentCategory by viewModel.currentCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val homeBanner by viewModel.homeBanner.collectAsState()

    val cartItemCount = cart.sumOf { it.qty }
    val cartSubtotal = cart.sumOf { it.price * it.qty }
    val lastItem = cart.lastOrNull()
    val lastProduct = lastItem?.let { item -> products.find { it.id == item.id } }

    val filteredProducts = products.filter { prod ->
        val matchesCat = currentCategory == "All" || prod.cat == currentCategory
        val matchesSearch = searchQuery.isBlank() ||
                prod.nameEn.contains(searchQuery, ignoreCase = true) ||
                prod.nameTa.contains(searchQuery, ignoreCase = true)
        matchesCat && matchesSearch
    }

    val scope = rememberCoroutineScope()
    var logoTapCount by remember { mutableStateOf(0) }
    var logoResetJob by remember { mutableStateOf<Job?>(null) }
    var showLogoPinDialog by remember { mutableStateOf(false) }
    var logoPinInput by remember { mutableStateOf("") }
    var logoPinError by remember { mutableStateOf(false) }

    fun handleLogoTap() {
        logoTapCount++
        logoResetJob?.cancel()
        if (logoTapCount >= 5) {
            logoTapCount = 0
            showLogoPinDialog = true
        } else {
            logoResetJob = scope.launch {
                delay(2000)
                logoTapCount = 0
            }
        }
    }

    if (showLogoPinDialog) {
        AlertDialog(
            onDismissRequest = {
                showLogoPinDialog = false
                logoPinInput = ""
                logoPinError = false
            },
            title = { Text("Admin Login") },
            text = {
                Column {
                    OutlinedTextField(
                        value = logoPinInput,
                        onValueChange = { logoPinInput = it },
                        placeholder = { Text("Enter PIN") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    if (logoPinError) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Incorrect PIN", color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (logoPinInput == "1992") {
                            showLogoPinDialog = false
                            logoPinInput = ""
                            logoPinError = false
                            viewModel.setAdminOpen(true)
                        } else {
                            logoPinError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF008037))
                ) {
                    Text("Open Admin")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showLogoPinDialog = false
                    logoPinInput = ""
                    logoPinError = false
                }) {
                    Text("Close")
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF9FAFB))) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 100.dp)
        ) {
            // 1. Top Ticker Bar (Light Mint)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFDCFCE7))
                    .padding(vertical = 5.dp, horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Delivery Timing 6 AM - 10 PM • Free Delivery in Pattukkottai (614601, 614602)",
                    color = Color(0xFF14532D),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 1
                )
            }

            // 2. Home Header (Light Mint Gradient)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFDCFCE7), Color(0xFFF0FDF4))
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(id = com.example.R.drawable.pkt_logo),
                                contentDescription = "PKT Shopping Logo",
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { handleLogoTap() },
                                contentScale = ContentScale.Crop
                            )
                            Column {
                                Text(
                                    text = "PKT Shopping",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp,
                                    color = Color(0xFF14532D),
                                    lineHeight = 18.sp
                                )
                                Text(
                                    text = "📍 PATTUKKOTTAI ⌄",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF166534)
                                )
                            }
                        }

                        // Cart Button Badge
                        IconButton(
                            onClick = { viewModel.setCartOpen(true) },
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFFBBF7D0), CircleShape)
                        ) {
                            Box {
                                Text(text = "🛒", fontSize = 18.sp)
                                if (cartItemCount > 0) {
                                    Badge(
                                        containerColor = Color(0xFF15803D),
                                        modifier = Modifier.align(Alignment.TopEnd)
                                    ) {
                                        Text("$cartItemCount", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3. Rounded Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = { Text("🔍 Search for Pickles, Masala, Oils, Vegetables...", fontSize = 13.sp, color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color(0xFFD1D5DB),
                            focusedBorderColor = Color(0xFF15803D),
                            unfocusedContainerColor = Color.White,
                            focusedContainerColor = Color.White
                        )
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                // 4. Horizontal Category Icons Row
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val categories = listOf(
                            Triple("All", "All Items", "https://images.unsplash.com/photo-1540420773420-3366772f4999?w=200"),
                            Triple("Pickles", "Pickles", "https://images.unsplash.com/photo-1589135233689-d538047cee85?w=200"),
                            Triple("Masala", "Masala Powders", "https://images.unsplash.com/photo-1596040033229-a9821ebd058d?w=200"),
                            Triple("Oils", "Cold-Pressed", "https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?w=200"),
                            Triple("Vegetables", "Vegetables", "https://images.unsplash.com/photo-1592924357228-91a4daadcfea?w=200"),
                            Triple("News", "Announcements", "https://images.unsplash.com/photo-1585829365295-ab7cd400c167?w=200")
                        )

                        categories.forEach { (catKey, catLabel, catImg) ->
                            val isSelected = currentCategory == catKey
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { viewModel.setCategory(catKey) }
                                    .width(68.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) Color(0xFF15803D) else Color(0xFFF3F4F6))
                                        .border(1.5.dp, if (isSelected) Color(0xFF15803D) else Color.Transparent, RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = catImg,
                                        contentDescription = catLabel,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(12.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = catLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) Color(0xFF15803D) else Color(0xFF1F2937),
                                    maxLines = 1,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // 5. Promotional Offer Banner Card (Dynamic Home Banner)
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .height(155.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFF0FDF4))
                    ) {
                        AsyncImage(
                            model = homeBanner ?: "https://images.unsplash.com/photo-1540420773420-3366772f4999?w=1080&auto=format&fit=crop",
                            contentDescription = "Offer Banner",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                // 6. Top Selling Products Section Header
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (currentCategory == "News") "Store News & Announcements" else "Top Selling Products",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = Color(0xFF111827)
                        )
                        TextButton(onClick = { viewModel.setCategory("All") }) {
                            Text(
                                text = "See All >",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = Color(0xFF15803D)
                            )
                        }
                    }
                }

                // Products / News Grid
                item {
                    if (currentCategory == "News") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            newsList.forEach { news ->
                                NewsCard(news = news)
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 1200.dp)
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            userScrollEnabled = false
                        ) {
                            items(filteredProducts) { product ->
                                ModernProductCard(product = product, viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }

        // Floating View Cart Bar (Positioned above bottom nav at bottom: 66px)
        if (cartItemCount > 0) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 66.dp)
                    .clickable { viewModel.setCartOpen(true) },
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF15803D),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "▲",
                            color = Color(0xFFFDE047),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        if (lastProduct != null) {
                            AsyncImage(
                                model = lastProduct.img,
                                contentDescription = lastProduct.nameEn,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.White),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Column {
                            Text(
                                text = "$cartItemCount Item${if (cartItemCount > 1) "s" else ""}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "₹$cartSubtotal Subtotal",
                                color = Color(0xFFDCFCE7),
                                fontSize = 12.sp
                            )
                        }
                    }

                    Text(
                        text = "View Cart →",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // 7. Fixed Bottom Navigation Bar (58px height)
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(58.dp),
            color = Color.White,
            shadowElevation = 12.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    icon = Icons.Default.Home,
                    label = "Home",
                    isSelected = selectedTab == "home",
                    onClick = {
                        viewModel.setSelectedTab("home")
                        viewModel.setCategory("All")
                        viewModel.setAdminOpen(false)
                    }
                )
                BottomNavItem(
                    icon = Icons.Default.Store,
                    label = "Categories",
                    isSelected = selectedTab == "categories",
                    onClick = {
                        viewModel.setSelectedTab("categories")
                        viewModel.setCategory("Vegetables")
                        viewModel.setAdminOpen(false)
                    }
                )
                BottomNavItem(
                    icon = Icons.Default.ShoppingCart,
                    label = "Cart",
                    isSelected = selectedTab == "cart",
                    onClick = {
                        viewModel.setSelectedTab("cart")
                        viewModel.setCartOpen(true)
                    }
                )
                BottomNavItem(
                    icon = Icons.Default.Person,
                    label = "You",
                    isSelected = selectedTab == "you",
                    onClick = {
                        viewModel.setSelectedTab("you")
                        viewModel.setAdminOpen(true)
                    }
                )
            }
        }
    }
}

@Composable
fun NewsCard(news: NewsItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            AsyncImage(
                model = news.img,
                contentDescription = news.titleEn,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFE5E7EB)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = Color(0xFFDCFCE7),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "📢 Announcement",
                        color = Color(0xFF166534),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(text = news.dateStr, fontSize = 12.sp, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = news.titleEn, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1F2937))
            Text(text = news.titleTa, fontSize = 14.sp, color = Color(0xFF15803D), fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = news.contentEn, fontSize = 14.sp, color = Color(0xFF4B5563))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = news.contentTa, fontSize = 13.sp, color = Color(0xFF6B7280))
        }
    }
}

@Composable
fun BottomNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) Color(0xFF15803D) else Color(0xFF6B7280),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = if (isSelected) Color(0xFF15803D) else Color(0xFF6B7280)
        )
    }
}

@Composable
fun ModernProductCard(product: Product, viewModel: StoreViewModel) {
    var selectedWeight by remember { mutableStateOf("100g") }
    val multiplier = viewModel.weightMultipliers[selectedWeight] ?: 1.0
    val offerPrice = Math.round(product.base100g * multiplier).toInt()
    val mrpPrice = Math.round(offerPrice * 1.15).toInt()

    val favourites by viewModel.favourites.collectAsState()
    val isFavorite = favourites.any { it.id == product.id }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF3F4F6))
            ) {
                AsyncImage(
                    model = product.img,
                    contentDescription = product.nameEn,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                Surface(
                    color = Color(0xFFEF4444),
                    shape = RoundedCornerShape(bottomEnd = 6.dp)
                ) {
                    Text(
                        text = "10% OFF",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }

                IconButton(
                    onClick = { viewModel.toggleFavourite(product) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(28.dp)
                        .background(Color.White.copy(alpha = 0.8f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) Color(0xFFEF4444) else Color(0xFF6B7280),
                        modifier = Modifier.size(16.dp)
                    )
                }

                Button(
                    onClick = { viewModel.addToCart(product, selectedWeight) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(30.dp)
                ) {
                    Text(text = "+", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            var expanded by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFF3F4F6))
                    .clickable { expanded = true }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = selectedWeight, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF374151))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "▼", fontSize = 9.sp, color = Color.Gray)
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    viewModel.weightMultipliers.keys.forEach { wt ->
                        DropdownMenuItem(
                            text = { Text(wt) },
                            onClick = {
                                selectedWeight = wt
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = product.nameEn,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color(0xFF1F2937),
                maxLines = 1
            )
            Text(
                text = product.nameTa,
                fontSize = 11.sp,
                color = Color(0xFF6B7280),
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "₹$mrpPrice",
                        fontSize = 10.sp,
                        color = Color.Gray,
                        textDecoration = TextDecoration.LineThrough
                    )
                    Text(
                        text = "₹$offerPrice",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF15803D)
                    )
                }
            }
        }
    }
}
