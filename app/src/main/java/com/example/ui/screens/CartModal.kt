package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.viewmodel.StoreViewModel

@Composable
fun CartModal(viewModel: StoreViewModel, onOrderPlaced: () -> Unit) {
    val cart by viewModel.cart.collectAsState()
    val products by viewModel.products.collectAsState()
    val savedAddr by viewModel.savedDeliveryAddress.collectAsState()
    val context = LocalContext.current

    var payMethod by remember { mutableStateOf("CASH ON DELIVERY") }
    var utrInput by remember { mutableStateOf("") }

    val totalQty = cart.sumOf { it.qty }
    val itemsTotalMrp = cart.sumOf { (it.price * 1.15).toInt() * it.qty }
    val itemsTotalOffer = cart.sumOf { it.price * it.qty }
    val discountAmount = itemsTotalMrp - itemsTotalOffer
    val totalPayable = itemsTotalOffer

    fun handlePlaceOrderClick() {
        if (savedAddr == null) {
            viewModel.setAddressPageOpen(true)
        } else {
            val fullPayMethod = if (payMethod == "ONLINE") "ONLINE (UTR: ${if (utrInput.isBlank()) "N/A" else utrInput})" else "CASH ON DELIVERY"
            val order = viewModel.placeOrder(fullPayMethod)
            if (order != null) {
                Toast.makeText(context, "🎉 Order Placed Successfully!", Toast.LENGTH_LONG).show()
                onOrderPlaced()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 90.dp)
        ) {
            // Sticky Top Header with Back Arrow (←) and Title "Your Cart & Checkout"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .border(BorderStroke(0.dp, Color(0xFFE5E7EB))),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                IconButton(
                    onClick = { viewModel.setCartOpen(false) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Text(text = "←", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                }
                Text(
                    text = "Your Cart & Checkout",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (cart.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Your cart is empty! வெற்றுப் பெட்டி", color = Color.Gray, fontSize = 15.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    // Delivery Address Pill (cp-addr-pill)
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (savedAddr != null) Color(0xFFDCFCE7) else Color(0xFFFEF9C3))
                                .clickable { viewModel.setAddressPageOpen(true) }
                                .padding(12.dp)
                        ) {
                            if (savedAddr != null) {
                                Text(
                                    text = "📍 ${savedAddr!!.house}, ${savedAddr!!.street} (${savedAddr!!.pincode})",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF14532D)
                                )
                            } else {
                                Text(
                                    text = "ⓘ Add your delivery address",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF854D0E)
                                )
                            }
                        }
                    }

                    // Item count summary header
                    item {
                        Text(
                            text = "$totalQty item${if (totalQty > 1) "s" else ""} in cart",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4B5563)
                        )
                    }

                    // Cart Items List
                    items(cart) { item ->
                        val prod = products.find { it.id == item.id }
                        val imgUrl = prod?.img ?: "https://images.unsplash.com/photo-1540420773420-3366772f4999?w=400"

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White, RoundedCornerShape(12.dp))
                                .border(1.5.dp, Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            // Remove button (x) on top right
                            IconButton(
                                onClick = {
                                    val currentQty = item.qty
                                    viewModel.updateCartQty(item, -currentQty)
                                },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(24.dp)
                                    .background(Color(0xFFCBD5E1), CircleShape)
                            ) {
                                Text(text = "×", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    model = imgUrl,
                                    contentDescription = item.nameEn,
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF3F4F6)),
                                    contentScale = ContentScale.Crop
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = item.nameEn, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF111827))
                                    Text(text = "${item.nameTa} • ${item.wt}", fontSize = 12.sp, color = Color(0xFF6B7280), modifier = Modifier.padding(vertical = 2.dp))
                                    Text(text = "₹${item.price * item.qty}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Color(0xFF15803D))
                                }

                                // Quantity Selector
                                Row(
                                    modifier = Modifier
                                        .border(1.dp, Color(0xFFD1D5DB), RoundedCornerShape(8.dp))
                                        .background(Color.White, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TextButton(
                                        onClick = { viewModel.updateCartQty(item, -1) },
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Text(text = "−", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF15803D))
                                    }
                                    Text(text = "${item.qty}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    TextButton(
                                        onClick = { viewModel.updateCartQty(item, 1) },
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Text(text = "+", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF15803D))
                                    }
                                }
                            }
                        }
                    }

                    // 1. BILL DETAILS Card
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, Color(0xFFCBD5E1))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(text = "📋 BILL DETAILS", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Color(0xFF111827))
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Items Total (MRP)", fontSize = 13.sp, color = Color(0xFF4B5563))
                                    Text("₹$itemsTotalMrp", fontSize = 13.sp, color = Color(0xFF4B5563), textDecoration = TextDecoration.LineThrough)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Product Discount", fontSize = 13.sp, color = Color(0xFF166534), fontWeight = FontWeight.Bold)
                                    Text("-₹$discountAmount", fontSize = 13.sp, color = Color(0xFF166534), fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Delivery Fee", fontSize = 13.sp, color = Color(0xFF4B5563))
                                    Text("FREE", fontSize = 13.sp, color = Color(0xFF166534), fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Divider(color = Color(0xFFD1D5DB), thickness = 1.dp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Total Payable", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF166534))
                                    Text("₹$totalPayable", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF166534))
                                }
                            }
                        }
                    }

                    // 2. CANCELLATION POLICY Card
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF0FDF4), RoundedCornerShape(12.dp))
                                .border(1.5.dp, Color(0xFF86EFAC), RoundedCornerShape(12.dp))
                                .padding(14.dp)
                        ) {
                            Column {
                                Text(
                                    text = "ℹ️ CANCELLATION POLICY",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF15803D)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Once an order is placed, it cannot be cancelled. You can still return items as per our return and refund policy.",
                                    fontSize = 13.sp,
                                    color = Color(0xFF374151),
                                    lineHeight = 18.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "View Return Policy",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF15803D),
                                    textDecoration = TextDecoration.Underline,
                                    modifier = Modifier.clickable {
                                        viewModel.setReturnPolicyOpen(true)
                                    }
                                )
                            }
                        }
                    }

                    // 3. PAYMENT METHOD Card (ONLINE / CASH ON DELIVERY)
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, Color(0xFFCBD5E1))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(text = "💳 PAYMENT METHOD", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Color(0xFF111827))
                                Spacer(modifier = Modifier.height(10.dp))

                                // ONLINE Option
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.5.dp, if (payMethod == "ONLINE") Color(0xFF15803D) else Color(0xFFCBD5E1), RoundedCornerShape(10.dp))
                                        .clickable { payMethod = "ONLINE" }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = payMethod == "ONLINE",
                                        onClick = { payMethod = "ONLINE" },
                                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF15803D))
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = "ONLINE", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF111827))
                                }

                                // ONLINE QR Box (Shown ONLY when ONLINE is selected)
                                if (payMethod == "ONLINE") {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFFF0FDF4), RoundedCornerShape(10.dp))
                                            .padding(12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            AsyncImage(
                                                model = "https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=upi://pay?pa=vinoth92.08-2@okaxis&pn=Panithuli%20Vinoth&am=$totalPayable&cu=INR&tn=PKT%20Shopping%20Order",
                                                contentDescription = "GPay QR Code",
                                                modifier = Modifier
                                                    .size(180.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(Color.White),
                                                contentScale = ContentScale.Fit
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                            OutlinedTextField(
                                                value = utrInput,
                                                onValueChange = { utrInput = it },
                                                placeholder = { Text("UTR / Last 4 digits (Optional)", fontSize = 14.sp, color = Color(0xFF64748B)) },
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(10.dp),
                                                singleLine = true,
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = Color(0xFF15803D),
                                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                                    focusedContainerColor = Color.White,
                                                    unfocusedContainerColor = Color.White
                                                )
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // CASH ON DELIVERY Option
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.5.dp, if (payMethod == "CASH ON DELIVERY") Color(0xFF15803D) else Color(0xFFCBD5E1), RoundedCornerShape(10.dp))
                                        .clickable { payMethod = "CASH ON DELIVERY" }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = payMethod == "CASH ON DELIVERY",
                                        onClick = { payMethod = "CASH ON DELIVERY" },
                                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF15803D))
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = "CASH ON DELIVERY", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF111827))
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        }

        // Fixed Bottom Bar (Total price + View Bill Details link on left, Place Order button on right)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White)
                .border(BorderStroke(1.dp, Color(0xFFE5E7EB)))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "₹$totalPayable",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 19.sp,
                        color = Color(0xFF111827)
                    )
                    Text(
                        text = "View Bill Details",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF15803D)
                    )
                }

                Button(
                    onClick = { handlePlaceOrderClick() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 28.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Place Order →",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}
