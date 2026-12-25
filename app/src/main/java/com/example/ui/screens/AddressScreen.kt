package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.StoreViewModel

@Composable
fun AddressScreen(viewModel: StoreViewModel) {
    val savedAddr by viewModel.savedDeliveryAddress.collectAsState()
    val context = LocalContext.current

    var house by remember { mutableStateOf(savedAddr?.house ?: "") }
    var street by remember { mutableStateOf(savedAddr?.street ?: "") }
    var pincode by remember { mutableStateOf(savedAddr?.pincode ?: "") }
    var showError by remember { mutableStateOf(false) }

    val validPincodes = listOf("614601", "614602")

    fun handleSave() {
        if (house.isBlank() || street.isBlank() || pincode.isBlank()) {
            Toast.makeText(context, "Please fill in all address fields!", Toast.LENGTH_SHORT).show()
            return
        }
        if (pincode !in validPincodes) {
            showError = true
            return
        }
        showError = false
        viewModel.saveDeliveryAddress(house.trim(), street.trim(), pincode.trim())
        Toast.makeText(context, "✅ Delivery Address saved!", Toast.LENGTH_SHORT).show()
        viewModel.setAddressPageOpen(false)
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
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF3F4F6))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                IconButton(
                    onClick = { viewModel.setAddressPageOpen(false) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Text(text = "←", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                }
                Text(
                    text = "Delivery Address",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )
            }

            // Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Add delivery address",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF111827)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "We deliver to selected areas. Enter your pincode to check.",
                    fontSize = 13.5.sp,
                    color = Color(0xFF4B5563)
                )
                Spacer(modifier = Modifier.height(18.dp))

                OutlinedTextField(
                    value = house,
                    onValueChange = { house = it },
                    placeholder = { Text("House / Flat / Building") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = street,
                    onValueChange = { street = it },
                    placeholder = { Text("Area / Street") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = pincode,
                    onValueChange = {
                        pincode = it
                        if (it in validPincodes) showError = false
                    },
                    placeholder = { Text("Pincode") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                if (showError) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "❌ Sorry, delivery only in Pattukkottai (614601, 614602).",
                        color = Color(0xFFDC2626),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Fixed Bottom Save Button
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0xFFF8FAFC))
                .padding(16.dp)
        ) {
            Button(
                onClick = { handleSave() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF86EFAC)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Save Address",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF064E3B)
                )
            }
        }
    }
}
