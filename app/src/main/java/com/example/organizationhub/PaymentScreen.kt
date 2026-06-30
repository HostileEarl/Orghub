package com.example.organizationhub

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.organizationhub.ui.theme.*

@Composable
fun PaymentScreen(
    navController: NavController,
    preselectedId: String? = null,
    viewModel: ReceiptViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val state = viewModel.uiState.value
    val context = LocalContext.current

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var collections by remember { mutableStateOf<List<CollectionItem>>(emptyList()) }
    var selectedCollection by remember { mutableStateOf<CollectionItem?>(null) }
    var showDropdown by remember { mutableStateOf(false) }
    var amountInput by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        try {
            val response = RetrofitClient.apiService.getMemberCollections()
            if (response.isSuccessful) {
                collections = response.body() ?: emptyList()
                if (collections.isNotEmpty()) {
                    // Search for the ID passed from the previous screen. If not found, default to the first one.
                    selectedCollection = collections.find { it.id.toString() == preselectedId } ?: collections[0]
                }
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to load fee drives", Toast.LENGTH_SHORT).show()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> selectedImageUri = uri }

    Column(modifier = Modifier.fillMaxSize().background(OrgBackground).verticalScroll(rememberScrollState())) {

        Column(modifier = Modifier.fillMaxWidth().background(OrgGreenPrimary).padding(horizontal = 24.dp, vertical = 24.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.clickable { navController.popBackStack() })
                Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color.White)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null, tint = Color.White)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Submit Payment", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text("Upload your GCash receipt", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                }
            }
        }

        Column(modifier = Modifier.padding(24.dp)) {

            when (state) {
                is ReceiptUiState.Idle -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, OrgCardOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {

                            Text("Select Fee Drive", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OrgTextGray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { showDropdown = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = OrgTextDark),
                                    border = BorderStroke(1.dp, OrgCardOutline)
                                ) {
                                    Text(text = selectedCollection?.title ?: "No active collections", modifier = Modifier.weight(1f))
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = OrgTextGray)
                                }
                                DropdownMenu(expanded = showDropdown, onDismissRequest = { showDropdown = false }, modifier = Modifier.fillMaxWidth(0.85f).background(Color.White)) {
                                    collections.forEach { collection ->
                                        DropdownMenuItem(
                                            text = { Text("${collection.title} (Target: ₱${collection.target_amount})", color = OrgTextDark) },
                                            onClick = { selectedCollection = collection; showDropdown = false }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Text("Amount Paid", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OrgTextGray)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = amountInput,
                                onValueChange = { amountInput = it },
                                placeholder = { Text("₱ 0.00", color = OrgTextGray) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color(0xFFF9FAFB), focusedContainerColor = Color.White, unfocusedBorderColor = OrgCardOutline)
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            if (selectedImageUri != null) {
                                Box(modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFF9FAFB)).border(1.dp, OrgCardOutline, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                                    AsyncImage(model = selectedImageUri, contentDescription = "Receipt", modifier = Modifier.fillMaxSize())
                                }
                            } else {
                                Box(modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFF9FAFB)).border(1.dp, OrgCardOutline, RoundedCornerShape(12.dp)).clickable { photoPickerLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.Image, contentDescription = null, tint = OrgTextGray, modifier = Modifier.size(32.dp))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Tap to select receipt image", color = OrgTextGray, fontSize = 12.sp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = {
                                    if (selectedCollection == null) { Toast.makeText(context, "Select a fee drive", Toast.LENGTH_SHORT).show(); return@Button }
                                    if (amountInput.isBlank()) { Toast.makeText(context, "Enter amount", Toast.LENGTH_SHORT).show(); return@Button }
                                    if (selectedImageUri == null) { Toast.makeText(context, "Select an image", Toast.LENGTH_SHORT).show(); return@Button }

                                    viewModel.uploadPaymentData(context, selectedImageUri!!, selectedCollection!!.id.toString(), "Earl Dane", amountInput)
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = OrgGreenPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Submit Payment", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }

                            if (selectedImageUri != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                TextButton(onClick = { photoPickerLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Change Image", color = OrgGreenPrimary)
                                }
                            }
                        }
                    }
                }

                is ReceiptUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = OrgGreenPrimary)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Gemini AI is analyzing your receipt...", color = OrgTextDark, fontWeight = FontWeight.Bold)
                            Text("Please don't close the app.", color = OrgTextGray, fontSize = 12.sp)
                        }
                    }
                }

                is ReceiptUiState.Success -> {
                    val status = state.response.payment?.status ?: "Pending"
                    val isFakeOrSuspicious = status == "Rejected" || status == "Suspicious"

                    val cardColor = if (isFakeOrSuspicious) Color(0xFFE53935) else Color(0xFF4CAF50)
                    val icon = if (isFakeOrSuspicious) Icons.Default.Warning else Icons.Default.CheckCircle
                    val title = if (isFakeOrSuspicious) "Upload Rejected" else "Upload Successful!"
                    val subtitle = if (isFakeOrSuspicious) "Our AI detected inconsistencies in this receipt." else "Your payment has been sent to the officer queue."

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, cardColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(icon, contentDescription = null, tint = cardColor, modifier = Modifier.size(64.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = OrgTextDark)
                            Text(subtitle, textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = OrgTextGray, fontSize = 14.sp)

                            Spacer(modifier = Modifier.height(24.dp))
                            Box(modifier = Modifier.fillMaxWidth().background(Color(0xFFF9FAFB), RoundedCornerShape(12.dp)).padding(16.dp)) {
                                Column {
                                    Text("AI VERDICT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = cardColor)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(state.response.aiAnalysis?.notes ?: "No notes provided.", color = OrgTextDark, fontSize = 14.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = { selectedImageUri = null; amountInput = ""; viewModel.resetState() },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = if (isFakeOrSuspicious) Color.DarkGray else OrgGreenPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(if (isFakeOrSuspicious) "Try Different Image" else "Upload Another", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                is ReceiptUiState.Error -> {
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, Color(0xFFE53935)), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFE53935), modifier = Modifier.size(64.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Upload Failed", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = OrgTextDark)
                            Text(state.message, textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = OrgTextGray, fontSize = 14.sp)

                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = { viewModel.resetState() },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = OrgGreenPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Try Again", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}