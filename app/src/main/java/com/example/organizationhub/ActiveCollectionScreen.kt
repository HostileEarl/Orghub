package com.example.organizationhub

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.organizationhub.ui.theme.*

@Composable
fun ActiveCollectionScreen(
    onUploadClick: (String) -> Unit,
    onLogoutClick: () -> Unit
) {
    val context = LocalContext.current
    var recentPayments by remember { mutableStateOf<List<MemberHistoryItem>>(emptyList()) }
    var activeCollection by remember { mutableStateOf<CollectionItem?>(null) }

    LaunchedEffect(Unit) {
        try {
            val historyResponse = RetrofitClient.apiService.getMemberHistory("Earl Dane")
            if (historyResponse.isSuccessful) recentPayments = historyResponse.body() ?: emptyList()

            val collectionsResponse = RetrofitClient.apiService.getMemberCollections()
            if (collectionsResponse.isSuccessful) {
                val collections = collectionsResponse.body() ?: emptyList()
                if (collections.isNotEmpty()) {
                    activeCollection = collections[0]
                }
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Network Error", Toast.LENGTH_SHORT).show()
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF9FAFB))) {
        Column(modifier = Modifier.fillMaxWidth().background(OrgGreenPrimary).padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color.White, modifier = Modifier.size(28.dp).clickable { onLogoutClick() })
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Organisation Hub", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    Text("Finance Portal", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                }
            }
        }

        Column(modifier = Modifier.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState())) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, OrgCardOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("ACTIVE COLLECTION", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OrgTextGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(activeCollection?.title ?: "No Active Drives", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = OrgTextDark)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Please complete your payment before the deadline below to ensure your account remains in good standing.", fontSize = 14.sp, color = OrgTextGray, lineHeight = 20.sp)
                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider(color = OrgCardOutline)
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("TARGET AMOUNT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OrgTextGray)
                            Text("₱${activeCollection?.target_amount ?: "0.00"}", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = OrgGreenPrimary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("DUE BY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OrgTextGray)
                            // FIXED: Corrected the property name and applied the helper
                            Text(formatDate(activeCollection?.due_date), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, OrgCardOutline), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("PAY VIA GCASH", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OrgTextGray, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(20.dp))
                    Box(modifier = Modifier.size(180.dp).clip(RoundedCornerShape(16.dp)).background(OrgGreenLight), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = OrgGreenPrimary, modifier = Modifier.size(64.dp))
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Payment Alias", fontSize = 12.sp, color = OrgTextGray)
                    Text("OrgHub-Treasury", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = OrgTextDark)
                    Text("09XX-XXX-XXXX", fontSize = 14.sp, color = OrgTextGray)
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = { onUploadClick(activeCollection?.id?.toString() ?: "1") }, modifier = Modifier.fillMaxWidth().height(54.dp), colors = ButtonDefaults.buttonColors(containerColor = OrgGreenPrimary), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Default.Upload, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Upload Proof of Payment", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("MY RECENT PAYMENTS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OrgTextGray)
            Spacer(modifier = Modifier.height(12.dp))
            if (recentPayments.isEmpty()) {
                Text("No recent payments found.", color = OrgTextGray, fontSize = 14.sp)
            } else {
                recentPayments.forEach { payment ->
                    val isApproved = payment.status == "Confirmed" || payment.status == "Verified"
                    val isRejected = payment.status == "Rejected"
                    val statusColor = if (isApproved) Color(0xFF4CAF50) else if (isRejected) Color(0xFFE53935) else Color(0xFFFF9800)
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, OrgCardOutline), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(payment.fee_title ?: "General Fund", fontWeight = FontWeight.Bold, color = OrgTextDark, fontSize = 14.sp)
                                Text("₱${payment.amount_paid}", color = OrgTextGray, fontSize = 14.sp)
                            }
                            Box(modifier = Modifier.background(statusColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                                Text(payment.status?.uppercase() ?: "PENDING", color = statusColor, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

fun formatDate(rawDate: String?): String {
    if (rawDate.isNullOrBlank()) return "TBD"
    return try {
        rawDate.split("T")[0]
    } catch (e: Exception) {
        rawDate
    }
}