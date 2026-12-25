package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import coil.compose.AsyncImage
import com.example.util.OrderAlarmManager
import com.example.viewmodel.StoreViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AdminScreen(viewModel: StoreViewModel) {
    val context = LocalContext.current
    val orders by viewModel.orders.collectAsState()
    val newsList by viewModel.news.collectAsState()
    val homeBanner by viewModel.homeBanner.collectAsState()
    val isAlarmActive by viewModel.isAlarmActive.collectAsState()

    val alarmManager = remember { OrderAlarmManager(context) }

    var pNameEn by remember { mutableStateOf("") }
    var pNameTa by remember { mutableStateOf("") }
    var pCat by remember { mutableStateOf("Vegetables") }
    var pBasePrice by remember { mutableStateOf("") }
    var pImg by remember { mutableStateOf("") }

    var nTitleEn by remember { mutableStateOf("") }
    var nTitleTa by remember { mutableStateOf("") }
    var nContentEn by remember { mutableStateOf("") }
    var nContentTa by remember { mutableStateOf("") }
    var nImg by remember { mutableStateOf("") }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            pImg = uri.toString()
        }
    }

    val newsImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            nImg = uri.toString()
        }
    }

    val bannerPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.setHomeBanner(uri.toString())
            Toast.makeText(context, "✅ Home Banner updated!", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🔐 Admin Panel",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF15803D),
                maxLines = 1
            )
            Button(
                onClick = {
                    alarmManager.stopAlarm()
                    viewModel.setAlarmActive(false)
                    viewModel.setAdminOpen(false)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(text = "Exit Admin", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Alarm Control Bar
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                    shape = RoundedCornerShape(10.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    val newState = !isAlarmActive
                                    viewModel.setAlarmActive(newState)
                                    if (newState) {
                                        alarmManager.startAlarm()
                                    } else {
                                        alarmManager.stopAlarm()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isAlarmActive) Color(0xFFDC2626) else Color(0xFF16A34A)
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (isAlarmActive) "Turn OFF Alarm" else "Turn ON Alarm",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Button(
                                onClick = {
                                    alarmManager.startAlarm()
                                    viewModel.setAlarmActive(true)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(text = "Test Alarm", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isAlarmActive) "Alarm Status: ACTIVE (Ringing & Vibe)" else "Alarm Status: OFF (Click green button above to activate sound)",
                            color = if (isAlarmActive) Color(0xFF16A34A) else Color(0xFFDC2626),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Home Banner Upload Section
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = "🖼️ Home Banner Upload (1080 × 450 px)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF14532D))
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                bannerPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "📤 Select Banner Image")
                        }

                        if (homeBanner != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            AsyncImage(
                                model = homeBanner,
                                contentDescription = "Banner Preview",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(2.dp, Color(0xFFD1D5DB), RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    viewModel.setHomeBanner(null)
                                    Toast.makeText(context, "🗑️ Banner removed", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(text = "🗑️ Remove Banner")
                            }
                        }
                    }
                }
            }

            // Add New Product Section
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = "➕ Add New Product (புதிய பொருள் சேர்க்க)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF15803D))
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = pNameEn,
                            onValueChange = { pNameEn = it },
                            placeholder = { Text("Product Name (English)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = pNameTa,
                            onValueChange = { pNameTa = it },
                            placeholder = { Text("பொருள் பெயர் (தமிழ்)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF3F4F6), RoundedCornerShape(6.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(text = "Category: $pCat", fontWeight = FontWeight.SemiBold)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf("Vegetables", "Oils", "Masala", "Pickles").forEach { catOption ->
                                        TextButton(onClick = { pCat = catOption }) {
                                            Text(catOption, color = if (pCat == catOption) Color(0xFF15803D) else Color.Gray, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = pBasePrice,
                            onValueChange = { pBasePrice = it },
                            placeholder = { Text("100g Price in ₹ (உதாரணம்: 50)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        // Product Image Upload Section
                        OutlinedButton(
                            onClick = {
                                imagePickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "📷 Upload Product Image (படத்தைத் தேர்ந்தெடுக்க)")
                        }

                        if (pImg.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "✓ Image selected", fontSize = 12.sp, color = Color(0xFF166534), fontWeight = FontWeight.Bold)
                                TextButton(onClick = { pImg = "" }) {
                                    Text(text = "❌ Remove Image", color = Color.Red, fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = pImg,
                            onValueChange = { pImg = it },
                            placeholder = { Text("Image URL or Gallery URI") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                val priceInt = pBasePrice.toIntOrNull() ?: 50
                                if (pNameEn.isNotBlank()) {
                                    viewModel.addProduct(pNameEn, pNameTa, pCat, priceInt, pImg)
                                    pNameEn = ""
                                    pNameTa = ""
                                    pBasePrice = ""
                                    pImg = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Save Product", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Add News Announcement Section
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = "📢 Publish News / Announcement (செய்தி வெளியிடு)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF15803D))
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = nTitleEn,
                            onValueChange = { nTitleEn = it },
                            placeholder = { Text("News Title (English)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = nTitleTa,
                            onValueChange = { nTitleTa = it },
                            placeholder = { Text("செய்தி தலைப்பு (தமிழ்)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = nContentEn,
                            onValueChange = { nContentEn = it },
                            placeholder = { Text("News Content (English)") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = nContentTa,
                            onValueChange = { nContentTa = it },
                            placeholder = { Text("செய்தி விவரம் (தமிழ்)") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedButton(
                            onClick = {
                                newsImagePickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "📷 Upload News Image (செய்தி படம்)")
                        }

                        if (nImg.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "✓ Image selected", fontSize = 12.sp, color = Color(0xFF166534), fontWeight = FontWeight.Bold)
                                TextButton(onClick = { nImg = "" }) {
                                    Text(text = "❌ Remove Image", color = Color.Red, fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = nImg,
                            onValueChange = { nImg = it },
                            placeholder = { Text("Image URL or Gallery URI") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                if (nTitleEn.isNotBlank() && nContentEn.isNotBlank()) {
                                    viewModel.addNews(nTitleEn, nTitleTa, nContentEn, nContentTa, nImg)
                                    nTitleEn = ""
                                    nTitleTa = ""
                                    nContentEn = ""
                                    nContentTa = ""
                                    nImg = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Publish News Announcement", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Received Orders Header
            item {
                Text(
                    text = "📦 Received Orders (${orders.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF1F2937)
                )
            }

            if (orders.isEmpty()) {
                item {
                    Text(text = "No orders yet.", color = Color.Gray, fontSize = 14.sp)
                }
            } else {
                items(orders) { order ->
                    val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(order.timestamp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Order #${order.orderId}", fontWeight = FontWeight.Bold, color = Color(0xFFEA580C))
                                Text(text = dateStr, fontSize = 12.sp, color = Color.Gray)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "👤 ${order.customerName} • 📞 ${order.customerPhone}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(text = "📍 Pincode: ${order.pincode} | ${order.address}", fontSize = 13.sp, color = Color(0xFF4B5563))
                            Text(text = "💳 Payment: ${order.payMethod}", fontSize = 13.sp, color = Color(0xFF4B5563))
                            Spacer(modifier = Modifier.height(6.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(6.dp))
                            order.items.forEach { item ->
                                Text(text = "• ${item.nameEn} (${item.wt}) x ${item.qty} = ₹${item.price * item.qty}", fontSize = 13.sp)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Total: ₹${order.totalAmount}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Color(0xFF15803D))
                                Surface(
                                    color = Color(0xFFDCFCE7),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = order.status,
                                        color = Color(0xFF166534),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
