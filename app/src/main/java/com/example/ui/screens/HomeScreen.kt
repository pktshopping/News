package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.NewsItem
import com.example.model.Product
import com.example.viewmodel.StoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: StoreViewModel) {
    val products by viewModel.products.collectAsState()
    val newsList by viewModel.news.collectAsState()
    val cart by viewModel.cart.collectAsState()
    val currentCategory by viewModel.currentCategory.collectAsState()

    var tapCount by remember { mutableStateOf(0) }

    val categories = listOf("All", "Vegetables", "Oils", "Masala", "Pickles", "News")
    val catDisplayNames = mapOf(
        "All" to "All (அனைத்தும்)",
        "Vegetables" to "Vegetables (காய்கறிகள்)",
        "Oils" to "Cold-Pressed Oils (எண்ணெய்)",
        "Masala" to "Masala (மசாலா)",
        "Pickles" to "Pickles (ஊறுகாய்)",
        "News" to "News / அறிவிப்புகள்"
    )

    val filteredProducts = if (currentCategory == "All") products else products.filter { it.cat == currentCategory }
    val cartItemCount = cart.sumOf { it.qty }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF0FDF4))) {
        // Top Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF14532D))
                .padding(vertical = 8.dp, horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "🌿 Fresh & Pure • Free Home Delivery Across Pattukkottai Only (614601, 614602)",
                color = Color(0xFFDCFCE7),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

        // Header
        TopAppBar(
            title = {
                Row(
                    modifier = Modifier.clickable {
                        tapCount++
                        if (tapCount >= 5) {
                            tapCount = 0
                            viewModel.setAdminOpen(true)
                        }
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "pkt",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "shopping",
                        color = Color(0xFFFDE047),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            },
            actions = {
                Button(
                    onClick = { viewModel.setCartOpen(true) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Cart",
                        tint = Color(0xFF15803D),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Cart ($cartItemCount)",
                        color = Color(0xFF15803D),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF15803D))
        )

        // Categories Horizontal Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .horizontalScroll(rememberScrollState())
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = currentCategory == cat
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setCategory(cat) },
                    label = { Text(catDisplayNames[cat] ?: cat, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF15803D),
                        selectedLabelColor = Color.White,
                        containerColor = Color.White,
                        labelColor = Color(0xFF15803D)
                    )
                )
            }
        }

        // Content Area: News Feed or Product Grid
        if (currentCategory == "News") {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(newsList) { news ->
                    NewsCard(news = news)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredProducts) { product ->
                    ProductCard(product = product, viewModel = viewModel)
                }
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
fun ProductCard(product: Product, viewModel: StoreViewModel) {
    var selectedWeight by remember { mutableStateOf("100g") }
    val multiplier = viewModel.weightMultipliers[selectedWeight] ?: 1.0
    val currentPrice = Math.round(product.base100g * multiplier).toInt()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                AsyncImage(
                    model = product.img,
                    contentDescription = product.nameEn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFE5E7EB)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = product.nameEn,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF1F2937),
                    maxLines = 1
                )
                Text(
                    text = product.nameTa,
                    fontSize = 12.sp,
                    color = Color(0xFF4B5563),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(6.dp))

                var expanded by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFF3F4F6))
                        .clickable { expanded = true }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = selectedWeight, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF374151))
                        Text(text = "▼", fontSize = 10.sp, color = Color(0xFF6B7280))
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
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "₹$currentPrice",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF15803D)
                )
                Button(
                    onClick = { viewModel.addToCart(product, selectedWeight) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(text = "+ Add", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
