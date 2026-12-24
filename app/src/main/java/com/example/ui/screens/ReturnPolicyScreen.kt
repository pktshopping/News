package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.viewmodel.StoreViewModel

@Composable
fun ReturnPolicyScreen(viewModel: StoreViewModel) {
    val context = LocalContext.current

    Dialog(onDismissRequest = { viewModel.setReturnPolicyOpen(false) }) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(4.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color.White
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Top Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF16A34A))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "FREE DELIVERY & CASH ON DELIVERY IN PATTUKKOTTAI (614601, 614602)",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }

                    // Header with Close button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Return and Replacement Policy",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF111827)
                        )
                        IconButton(onClick = { viewModel.setReturnPolicyOpen(false) }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.Red)
                        }
                    }

                    Divider()

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = "We strive to ensure every customer is satisfied with their purchase. Please read our replacement terms carefully.",
                                fontSize = 14.sp,
                                color = Color(0xFF374151)
                            )
                        }

                        item {
                            Text(text = "1. Eligibility:", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "• Replacement is allowed only for defective, expired, damaged, or wrongly delivered products.",
                                fontSize = 14.sp,
                                color = Color(0xFF374151)
                            )
                        }

                        item {
                            Text(text = "2. Non-Eligible Items:", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "• Products damaged due to misuse, opened seals, or missing packaging are not eligible for replacement.",
                                fontSize = 14.sp,
                                color = Color(0xFF374151)
                            )
                        }

                        item {
                            Text(text = "3. Process:", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "1. You can initiate a return request after delivery by contacting our support team on WhatsApp or phone at +91 91235 61239.\n2. Once approved, the replacement will be sent free of cost.",
                                fontSize = 14.sp,
                                color = Color(0xFF374151),
                                lineHeight = 20.sp
                            )
                        }

                        item {
                            Text(text = "4. No Cancellation:", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Orders cannot be canceled once placed. Refunds are not allowed under any condition.",
                                fontSize = 14.sp,
                                color = Color(0xFF374151)
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(10.dp))
                            // Footer inside scroll
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF16A34A), RoundedCornerShape(12.dp))
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "Need Help?", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Customer Care: +91 91235 61239",
                                        fontSize = 14.sp,
                                        color = Color.White,
                                        modifier = Modifier.clickable {
                                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                                data = Uri.parse("tel:+919123561239")
                                            }
                                            context.startActivity(intent)
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(text = "Service Area: Pattukkottai (614601, 614602)", fontSize = 13.sp, color = Color(0xFFDCFCE7))
                                }
                            }
                        }
                    }
                }

                // Floating WhatsApp Button
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                        .size(48.dp)
                        .clickable {
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse("https://wa.me/919123561239")
                            }
                            try {
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                // Fallback
                            }
                        },
                    shape = CircleShape,
                    color = Color(0xFF22C55E),
                    shadowElevation = 8.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = "💬", fontSize = 24.sp)
                    }
                }
            }
        }
    }
}
