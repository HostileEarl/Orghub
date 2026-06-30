package com.example.organizationhub

import android.widget.Toast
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.organizationhub.ui.theme.*
import kotlinx.coroutines.launch
import androidx.compose.foundation.BorderStroke

@Composable
fun SignUpScreen(navController: NavController) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("member") }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    Scaffold(
        bottomBar = {
            Surface(color = Color.White, shadowElevation = 8.dp) {
                Button(
                    onClick = {
                        if (name.isBlank() || email.isBlank() || password.isBlank()) {
                            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (password != confirmPassword) {
                            Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        isLoading = true
                        coroutineScope.launch {
                            try {
                                val response = RetrofitClient.apiService.signUp(SignUpRequest(name, email, password, selectedRole))
                                if (response.isSuccessful) {
                                    Toast.makeText(context, "Account created! Please log in.", Toast.LENGTH_SHORT).show()
                                    navController.navigate("signin") { popUpTo("signup") { inclusive = true } }
                                } else {
                                    Toast.makeText(context, "Registration Failed", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Network Error", Toast.LENGTH_SHORT).show()
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(16.dp).height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrgGreenPrimary),
                    shape = RoundedCornerShape(8.dp),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Create Account", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(OrgBackground)
                .verticalScroll(rememberScrollState())
                .padding(paddingValues)
        ) {
            // Header Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OrgGreenPrimary)
                    .padding(horizontal = 24.dp, vertical = 24.dp)
            ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.clickable { navController.popBackStack() }.padding(bottom = 16.dp)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Organisation Hub", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Finance Management System", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text("Create account", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                Text("Join Organisation Hub Finance", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
            }

            // Forms Section
            Column(modifier = Modifier.padding(24.dp)) {

                // --- PERSONAL INFO CARD ---
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, OrgCardOutline), modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("PERSONAL INFORMATION", fontSize = 10.sp, color = OrgTextGray, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Full Name", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OrgTextDark)
                        OutlinedTextField(value = name, onValueChange = { name = it }, placeholder = { Text("Juan dela Cruz", color = OrgTextGray, fontSize = 14.sp) }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(8.dp))

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Email address", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OrgTextDark)
                        OutlinedTextField(value = email, onValueChange = { email = it }, placeholder = { Text("you@example.com", color = OrgTextGray, fontSize = 14.sp) }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(8.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- SECURITY CARD ---
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, OrgCardOutline), modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("SECURITY", fontSize = 10.sp, color = OrgTextGray, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Password", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OrgTextDark)
                        OutlinedTextField(
                            value = password, onValueChange = { password = it }, placeholder = { Text("Minimum 8 characters", color = OrgTextGray, fontSize = 14.sp) },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = { IconButton(onClick = { passwordVisible = !passwordVisible }) { Icon(if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, null) } },
                            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Confirm Password", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OrgTextDark)
                        OutlinedTextField(
                            value = confirmPassword, onValueChange = { confirmPassword = it }, placeholder = { Text("Re-enter your password", color = OrgTextGray, fontSize = 14.sp) },
                            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = { IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) { Icon(if (confirmPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, null) } },
                            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- ROLE SELECTION CARD ---
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, OrgCardOutline), modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("I AM A", fontSize = 10.sp, color = OrgTextGray, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            RoleCard(
                                title = "Member", desc = "Pay dues & submit receipts", icon = Icons.Default.CreditCard,
                                isSelected = selectedRole == "member", modifier = Modifier.weight(1f)
                            ) { selectedRole = "member" }

                            RoleCard(
                                title = "Officer", desc = "Manage & verify payments", icon = Icons.Default.Assignment,
                                isSelected = selectedRole == "officer", modifier = Modifier.weight(1f)
                            ) { selectedRole = "officer" }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Text("Already have an account? ", color = OrgTextGray, fontSize = 14.sp)
                    Text("Log In", color = OrgGreenPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.clickable { navController.navigate("signin") })
                }
                Spacer(modifier = Modifier.height(24.dp)) // Extra bottom padding for the floating button
            }
        }
    }
}

@Composable
fun RoleCard(title: String, desc: String, icon: androidx.compose.ui.graphics.vector.ImageVector, isSelected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val borderColor = if (isSelected) OrgGreenPrimary else OrgCardOutline
    val bgColor = if (isSelected) OrgGreenLight else Color.Transparent

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(2.dp, borderColor, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = isSelected, onClick = null, modifier = Modifier.size(20.dp), colors = RadioButtonDefaults.colors(selectedColor = OrgGreenPrimary))
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = OrgTextDark)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Icon(icon, contentDescription = null, tint = OrgTextGray, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(desc, fontSize = 10.sp, color = OrgTextGray, lineHeight = 14.sp)
        }
    }
}