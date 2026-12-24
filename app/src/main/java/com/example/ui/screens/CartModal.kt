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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.viewmodel.StoreViewModel

@Composable
fun CartModal(viewModel: StoreViewModel, onOrderPlaced: () -> Unit) {
    val cart by viewModel.cart.collectAsState()
    val products by viewModel.products.collectAsState()
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var payMethod by remember { mutableStateOf("CASH ON DELIVERY") }
    var utrInput by remember { mutableStateOf("") }

    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val totalQty = cart.sumOf { it.qty }
    val itemsTotalMrp = cart.sumOf { (it.price * 1.15).toInt() * it.qty }
    val itemsTotalOffer = cart.sumOf { it.price * it.qty }
    val discountAmount = itemsTotalMrp - itemsTotalOffer
    val totalPayable = itemsTotalOffer
    val validPincodes = listOf("614601", "614602")

    fun validateAndProceed() {
        if (name.isBlank() || phone.isBlank() || pincode.isBlank() || address.isBlank()) {
            showError = true
            errorMessage = "⚠️ Please fill all required delivery fields."
            return
        }
        if (pincode !in validPincodes) {
            showError = true
            errorMessage = "❌ Sorry, currently we deliver only in Pattukkottai (614601, 614602)."
            return
        }
        showError = false

        val fullPayMethod = if (payMethod == "ONLINE") "ONLINE (UTR: ${if (utrInput.isBlank()) "N/A" else utrInput})" else "CASH ON DELIVERY"
        val order = viewModel.placeOrder(name, phone, pincode, address, fullPayMethod)
        if (order != null) {
            Toast.makeText(context, "🎉 Order Placed Successfully!", Toast.LENGTH_LONG).show()
            onOrderPlaced()
        }
    }

    Dialog(onDismissRequest = { viewModel.setCartOpen(false) }) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(4.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🛒 Your Cart & Checkout",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF15803D)
                    )
                    IconButton(onClick = { viewModel.setCartOpen(false) }, modifier = Modifier.size(32.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.Red)
                    }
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
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Item count summary header
                        item {
                            Text(
                                text = "$totalQty item${if (totalQty > 1) "s" else ""} in cart",
                                fontSize = 13.sp,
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
                                    .background(Color.White, RoundedCornerShape(14.dp))
                                    .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(14.dp))
                                    .padding(12.dp)
                            ) {
                                // Remove button (x) on top right
                                IconButton(
                                    onClick = {
                                        // Remove all of this item or decrement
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

                        // Delivery Details Form
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "📍 Pattukkottai Delivery Details", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1F2937))
                            Spacer(modifier = Modifier.height(4.dp))

                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                placeholder = { Text("Your Name (உங்கள் பெயர்) *") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                placeholder = { Text("Mobile Number (மொபைல் எண்) *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            OutlinedTextField(
                                value = pincode,
                                onValueChange = {
                                    pincode = it
                                    if (it in validPincodes) {
                                        showError = false
                                    }
                                },
                                placeholder = { Text("Pincode: 614601 or 614602 *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            if (showError) {
                                Text(
                                    text = errorMessage,
                                    color = Color(0xFFDC2626),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            OutlinedTextField(
                                value = address,
                                onValueChange = { address = it },
                                placeholder = { Text("Street / Door No / Landmark (முகவரி) *") },
                                modifier = Modifier.fillMaxWidth(),
                                maxLines = 2
                            )
                        }

                        // 1. BILL DETAILS Card
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(text = "📋 BILL DETAILS", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Color(0xFF111827))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Items Total (MRP)", fontSize = 12.sp, color = Color(0xFF4B5563))
                                        Text("₹$itemsTotalMrp", fontSize = 12.sp, color = Color(0xFF4B5563), textDecoration = TextDecoration.LineThrough)
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Product Discount", fontSize = 12.sp, color = Color(0xFF166534), fontWeight = FontWeight.Bold)
                                        Text("-₹$discountAmount", fontSize = 12.sp, color = Color(0xFF166534), fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Delivery Fee", fontSize = 12.sp, color = Color(0xFF4B5563))
                                        Text("FREE", fontSize = 12.sp, color = Color(0xFF166534), fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Divider(color = Color(0xFFD1D5DB), thickness = 1.dp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Total Payable", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF166534))
                                        Text("₹$totalPayable", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF166534))
                                    }
                                }
                            }
                        }

                        // 2. CANCELLATION POLICY Card
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF0FDF4), RoundedCornerShape(14.dp))
                                    .border(1.dp, Color(0xFFBBF7D0), RoundedCornerShape(14.dp))
                                    .padding(14.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "ℹ️ CANCELLATION POLICY",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF15803D)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Once an order is placed, it cannot be cancelled. You can still return items as per our return and refund policy.",
                                        fontSize = 12.5.sp,
                                        color = Color(0xFF374151),
                                        lineHeight = 16.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "View Return Policy",
                                        fontSize = 12.5.sp,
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
                            Spacer(modifier = Modifier.height(4.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(text = "💳 PAYMENT METHOD", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Color(0xFF111827))
                                    Spacer(modifier = Modifier.height(8.dp))

                                    // ONLINE Option
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.5.dp, if (payMethod == "ONLINE") Color(0xFF15803D) else Color(0xFFE5E7EB), RoundedCornerShape(10.dp))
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
                                        Text(text = "ONLINE", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF111827))
                                    }

                                    // ONLINE QR Box (Shown ONLY when ONLINE is selected)
                                    if (payMethod == "ONLINE") {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color(0xFFF0FDF4), RoundedCornerShape(8.dp))
                                                .padding(10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                AsyncImage(
                                                    model = "https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=upi://pay?pa=vinoth92.08-2@okaxis&pn=Panithuli%20Vinoth&am=$totalPayable&cu=INR&tn=PKT%20Shopping%20Order",
                                                    contentDescription = "GPay QR Code",
                                                    modifier = Modifier
                                                        .size(170.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color.White),
                                                    contentScale = ContentScale.Fit
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                OutlinedTextField(
                                                    value = utrInput,
                                                    onValueChange = { utrInput = it },
                                                    placeholder = { Text("UTR / Last 4 digits (Optional)", fontSize = 12.sp) },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    singleLine = true
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // CASH ON DELIVERY Option
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.5.dp, if (payMethod == "CASH ON DELIVERY") Color(0xFF15803D) else Color(0xFFE5E7EB), RoundedCornerShape(10.dp))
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
                                        Text(text = "CASH ON DELIVERY", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF111827))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 4. Fixed Bottom Bar (Total price + View Bill Details link on left, Place Order button on right)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "₹$totalPayable",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = Color(0xFF111827)
                            )
                            Text(
                                text = "View Bill Details",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D)
                            )
                        }

                        Button(
                            onClick = { validateAndProceed() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "Place Order →",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
