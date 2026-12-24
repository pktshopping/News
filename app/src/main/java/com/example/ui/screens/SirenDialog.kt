package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.Order
import com.example.util.OrderAlarmManager
import com.example.viewmodel.StoreViewModel

@Composable
fun SirenDialog(order: Order, viewModel: StoreViewModel) {
    val context = LocalContext.current
    val alarmManager = remember { OrderAlarmManager(context) }

    LaunchedEffect(order) {
        alarmManager.startAlarm()
        viewModel.setAlarmActive(true)
    }

    Dialog(onDismissRequest = {
        alarmManager.stopAlarm()
        viewModel.setAlarmActive(false)
        viewModel.dismissSiren()
    }) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .border(5.dp, Color(0xFFEA580C), RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "🚨", fontSize = 48.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "NEW ORDER!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFEA580C)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Order #${order.orderId}\nCustomer: ${order.customerName} (${order.customerPhone})\nPincode: ${order.pincode}\nTotal: ₹${order.totalAmount}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = {
                        alarmManager.stopAlarm()
                        viewModel.setAlarmActive(false)
                        viewModel.dismissSiren()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = "✅ ACCEPT & STOP ALARM",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
