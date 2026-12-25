package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.StoreViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AccountScreen(
    viewModel: StoreViewModel,
    onFavouriteClick: () -> Unit = { viewModel.setFavouritesOpen(true) }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val selectedTab by viewModel.selectedTab.collectAsState()

    var tapCount by remember { mutableStateOf(0) }
    var resetJob by remember { mutableStateOf<Job?>(null) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    fun handleHeaderTap() {
        tapCount++
        resetJob?.cancel()
        if (tapCount >= 5) {
            tapCount = 0
            showPinDialog = true
        } else {
            resetJob = scope.launch {
                delay(2000)
                tapCount = 0
            }
        }
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = {
                showPinDialog = false
                pinInput = ""
                pinError = false
            },
            title = { Text("Enter Admin PIN") },
            text = {
                Column {
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it },
                        placeholder = { Text("Enter PIN") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    if (pinError) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Incorrect PIN", color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pinInput == "1992") {
                            showPinDialog = false
                            pinInput = ""
                            pinError = false
                            viewModel.setAdminOpen(true)
                        } else {
                            pinError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF008037))
                ) {
                    Text("Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPinDialog = false
                    pinInput = ""
                    pinError = false
                }) {
                    Text("Cancel")
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 70.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Top Curved Green Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF166534), Color(0xFF15803D))
                            ),
                            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    viewModel.setSelectedTab("home")
                                    viewModel.setCategory("All")
                                    viewModel.setAdminOpen(false)
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Text("←", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            // Header Title (.header-title: 18px, 600)
                            Text(
                                text = "You",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { handleHeaderTap() },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .background(Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "S",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF15803D)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "WELCOME",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                                // Welcome Name (.welcome-name: 19px, 700)
                                Text(
                                    text = "Shopping Enthusiast",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // 2. Three White Rounded Square Cards in a row (Favourite, Orders, Alerts)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Favourite
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(85.dp)
                            .clickable {
                                onFavouriteClick()
                            },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "Favourite",
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            // Quick Cards Label (.quick-card-label: 13px, 500)
                            Text(
                                text = "Favourite",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1F2937)
                            )
                        }
                    }

                    // Orders
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(85.dp)
                            .clickable {
                                Toast.makeText(context, "📦 Orders tapped", Toast.LENGTH_SHORT).show()
                            },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingBag,
                                contentDescription = "Orders",
                                tint = Color(0xFF16A34A),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Orders",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1F2937)
                            )
                        }
                    }

                    // Alerts
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(85.dp)
                            .clickable {
                                Toast.makeText(context, "🔔 Alerts tapped", Toast.LENGTH_SHORT).show()
                            },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Alerts",
                                tint = Color(0xFF3B82F6),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Alerts",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1F2937)
                            )
                        }
                    }
                }
            }

            // 3. Clean White Rounded List Card with chevron arrows (>)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        AccountRowItem(title = "Your profile") {
                            Toast.makeText(context, "👤 Your profile tapped", Toast.LENGTH_SHORT).show()
                        }
                        Divider(color = Color(0xFFF3F4F6), thickness = 1.dp)

                        AccountRowItem(title = "Address") {
                            viewModel.setAddressPageOpen(true)
                        }
                        Divider(color = Color(0xFFF3F4F6), thickness = 1.dp)

                        AccountRowItem(title = "Delivery OTP") {
                            Toast.makeText(context, "🔒 Delivery OTP: 4821", Toast.LENGTH_LONG).show()
                        }
                        Divider(color = Color(0xFFF3F4F6), thickness = 1.dp)

                        AccountRowItem(title = "Terms and Conditions") {
                            Toast.makeText(context, "📜 Terms & Conditions: Standard PKT terms apply.", Toast.LENGTH_LONG).show()
                        }
                        Divider(color = Color(0xFFF3F4F6), thickness = 1.dp)

                        AccountRowItem(title = "Return and Replacement Policy") {
                            viewModel.setReturnPolicyOpen(true)
                        }
                        Divider(color = Color(0xFFF3F4F6), thickness = 1.dp)

                        AccountRowItem(title = "Shipping & Delivery Policy") {
                            Toast.makeText(context, "🚚 Free home delivery in Pattukkottai (614601, 614602).", Toast.LENGTH_LONG).show()
                        }
                        Divider(color = Color(0xFFF3F4F6), thickness = 1.dp)

                        AccountRowItem(title = "Contact Us (+91 91235 61239)") {
                            Toast.makeText(context, "📞 Contact: +91 91235 61239", Toast.LENGTH_LONG).show()
                        }
                        Divider(color = Color(0xFFF3F4F6), thickness = 1.dp)

                        AccountRowItem(title = "Privacy Policy") {
                            Toast.makeText(context, "🔒 Your data is private and secure with PKT Shopping.", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }

            // Footer Text with Secret Admin Trigger
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { handleHeaderTap() }
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Pattukkottai Fresh Store • v1.0",
                        fontSize = 12.sp,
                        color = Color(0xFF888888),
                        fontWeight = FontWeight.Normal
                    )
                }
            }
        }

        // Fixed Bottom Navigation Bar (58px height)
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
                        viewModel.setAdminOpen(false)
                    }
                )
            }
        }
    }
}

@Composable
fun AccountRowItem(title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Menu List Items (.menu-item-text: 15px, 500, color #1f2937)
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF1F2937)
        )
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Arrow",
            tint = Color(0xFF9CA3AF),
            modifier = Modifier.size(20.dp)
        )
    }
}
