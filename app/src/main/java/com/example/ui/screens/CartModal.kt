package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.viewmodel.StoreViewModel

@Composable
fun CartModal(viewModel: StoreViewModel, onOrderPlaced: () -> Unit) {
    val cart by viewModel.cart.collectAsState()
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var payMethod by remember { mutableStateOf("Cash on Delivery (COD)") }

    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val totalAmount = cart.sumOf { it.price * it.qty }
    val validPincodes = listOf("614601", "614602")

    fun copyText(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Copied Text", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Copied: $text", Toast.LENGTH_SHORT).show()
    }

    fun openUpiApp() {
        val upiUrl = "upi://pay?pa=vinoth92.08-2@okaxis&pn=Panithuli%20Vinoth&am=$totalAmount&cu=INR&tn=PKT%20Shopping%20Order"
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse(upiUrl)
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "No UPI app found. Please copy UPI ID & pay manually.", Toast.LENGTH_LONG).show()
        }
    }

    fun validateAndProceed(isWhatsApp: Boolean) {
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

        if (isWhatsApp) {
            val orderText = buildString {
                append("🌿 *New pktshopping Order* 🌿\n\n")
                append("👤 Name: $name\n")
                append("📞 Phone: $phone\n")
                append("📍 Pincode: $pincode\n")
                append("🏠 Address: $address\n")
                append("💳 Payment: $payMethod\n\n")
                append("🛒 *Items:* \n")
                cart.forEach { item ->
                    append("• ${item.nameEn} (${item.wt}) x ${item.qty} = ₹${item.price * item.qty}\n")
                }
                append("\n💰 *Total:* ₹$totalAmount")
            }
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://api.whatsapp.com/send?phone=919123561239&text=${Uri.encode(orderText)}")
            }
            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                // Fallback
            }
            viewModel.placeOrder(name, phone, pincode, address, payMethod)
            viewModel.setCartOpen(false)
            onOrderPlaced()
        } else {
            val order = viewModel.placeOrder(name, phone, pincode, address, payMethod)
            if (order != null) {
                onOrderPlaced()
            }
        }
    }

    Dialog(onDismissRequest = { viewModel.setCartOpen(false) }) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(8.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🛒 Your Cart (பட்டியல்)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF15803D)
                    )
                    IconButton(onClick = { viewModel.setCartOpen(false) }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.Red)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (cart.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Your cart is empty! வெற்றுப் பெட்டி", color = Color.Gray, fontSize = 15.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 160.dp)
                    ) {
                        items(cart) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = item.nameEn, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(text = "${item.nameTa} • ${item.wt}", fontSize = 12.sp, color = Color.Gray)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { viewModel.updateCartQty(item, -1) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Text(text = "-", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }
                                    Text(text = "${item.qty}", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                                    IconButton(
                                        onClick = { viewModel.updateCartQty(item, 1) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Text(text = "+", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = "₹${item.price * item.qty}", fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                                }
                            }
                            Divider(color = Color(0xFFE5E7EB))
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Total:", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text(text = "₹$totalAmount", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF15803D))
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(8.dp))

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
                            fontSize = 12.sp,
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
                    Spacer(modifier = Modifier.height(4.dp))

                    // Payment Method
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF9FAFB), RoundedCornerShape(6.dp))
                            .padding(8.dp)
                    ) {
                        Column {
                            Text(text = "Payment: $payMethod", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TextButton(onClick = { payMethod = "Cash on Delivery (COD)" }) {
                                    Text("💵 COD", color = if (payMethod.contains("COD")) Color(0xFF15803D) else Color.Gray, fontSize = 12.sp)
                                }
                                TextButton(onClick = { payMethod = "UPI (GPay / PhonePe)" }) {
                                    Text("📱 UPI", color = if (payMethod.contains("UPI")) Color(0xFF15803D) else Color.Gray, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // UPI Payment Box (Shown when UPI is selected)
                    if (payMethod.contains("UPI")) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, color = Color(0xFF86EFAC), shape = RoundedCornerShape(8.dp))
                                .background(Color(0xFFF0FDF4), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "📲 GPay / PhonePe / Paytm",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFF14532D)
                                )
                                Spacer(modifier = Modifier.height(4.dp))

                                // QR Code Image
                                AsyncImage(
                                    model = "https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=upi://pay?pa=vinoth92.08-2@okaxis&pn=Panithuli%20Vinoth&am=$totalAmount&cu=INR&tn=PKT%20Shopping%20Order",
                                    contentDescription = "GPay QR Code",
                                    modifier = Modifier
                                        .size(160.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White),
                                    contentScale = ContentScale.Fit
                                )

                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "Name: ", fontSize = 12.sp)
                                    Text(text = "Panithuli Vinoth", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "Number: ", fontSize = 12.sp)
                                    Text(text = "9787373740", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Button(
                                        onClick = { copyText("9787373740") },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.height(24.dp)
                                    ) {
                                        Text(text = "Copy", fontSize = 10.sp, color = Color.White)
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "UPI ID: ", fontSize = 12.sp)
                                    Text(text = "vinoth92.08-2@okaxis", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Button(
                                        onClick = { copyText("vinoth92.08-2@okaxis") },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.height(24.dp)
                                    ) {
                                        Text(text = "Copy", fontSize = 10.sp, color = Color.White)
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Button(
                                    onClick = { openUpiApp() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(text = "💸 Pay Now via UPI App", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { validateAndProceed(false) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = "✅ Confirm Order (In-App)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = { validateAndProceed(true) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = "💬 Order via WhatsApp (+91 91235 61239)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
