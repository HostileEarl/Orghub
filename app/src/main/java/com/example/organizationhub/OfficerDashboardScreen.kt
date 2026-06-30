package com.example.organizationhub

import android.widget.Toast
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
import com.example.organizationhub.ui.theme.*
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
fun OfficerDashboardScreen(navController: NavController) {
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = OrgGreenPrimary, selectedTextColor = OrgGreenPrimary, indicatorColor = OrgGreenLight, unselectedIconColor = Color.Gray, unselectedTextColor = Color.Gray)
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Folder, contentDescription = "Collections") },
                    label = { Text("Collections", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = OrgGreenPrimary, selectedTextColor = OrgGreenPrimary, indicatorColor = OrgGreenLight, unselectedIconColor = Color.Gray, unselectedTextColor = Color.Gray)
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.FactCheck, contentDescription = "Review") },
                    label = { Text("Review", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = OrgGreenPrimary, selectedTextColor = OrgGreenPrimary, indicatorColor = OrgGreenLight, unselectedIconColor = Color.Gray, unselectedTextColor = Color.Gray)
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.People, contentDescription = "Members") },
                    label = { Text("Members", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = OrgGreenPrimary, selectedTextColor = OrgGreenPrimary, indicatorColor = OrgGreenLight, unselectedIconColor = Color.Gray, unselectedTextColor = Color.Gray)
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when (selectedTab) {
                0 -> DashboardHomeTab(navController)
                1 -> CollectionsTab(navController)
                2 -> ReviewQueueTab(navController)
                3 -> MembersTab(navController)
            }
        }
    }
}


@Composable
fun DashboardHeader(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, navController: NavController, filterContent: @Composable () -> Unit) {
    var showNotifMenu by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth().background(OrgGreenPrimary).padding(horizontal = 24.dp, vertical = 24.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            // SECURE LOGOUT BUTTON
            Icon(
                Icons.Default.ExitToApp,
                contentDescription = "Logout",
                tint = Color.White,
                modifier = Modifier.clickable {

                    navController.navigate("signin") { popUpTo(0) }
                }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // INJECT CUSTOM FILTER MENU
                filterContent()

                // NOTIFICATION MENU
                Box {
                    Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color.White, modifier = Modifier.clickable { showNotifMenu = true })
                    DropdownMenu(expanded = showNotifMenu, onDismissRequest = { showNotifMenu = false }) {
                        DropdownMenuItem(text = { Text("No new notifications") }, onClick = { showNotifMenu = false })
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = Color.White)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(subtitle, color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun DashboardHomeTab(navController: NavController) {
    val context = LocalContext.current
    var stats by remember { mutableStateOf<OfficerStatsResponse?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            val response = RetrofitClient.apiService.getOfficerStats()
            if (response.isSuccessful) stats = response.body()
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to load live data", Toast.LENGTH_SHORT).show()
        } finally { isLoading = false }
    }

    val numberFormat = NumberFormat.getNumberInstance(Locale.US)
    val safeTotal = stats?.total_collected ?: 0.0
    val formattedTotal = numberFormat.format(safeTotal)

    Column(modifier = Modifier.fillMaxSize().background(OrgBackground).verticalScroll(rememberScrollState())) {

        DashboardHeader("Officer Dashboard", "Organisation Hub Finance", Icons.Default.Assignment, navController) {
            // Empty filter for home tab
            Icon(Icons.Default.FilterAlt, contentDescription = "Filter", tint = Color.White.copy(alpha = 0.5f))
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF165C39)), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Good morning, Officer 👋", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(32.dp))
                    } else {
                        Text("₱$formattedTotal", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("Total collected this quarter", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MiniStatCard("Pending Review", stats?.pending_count?.toString() ?: "0", Modifier.weight(1f))
                        MiniStatCard("Active Collections", stats?.active_collections?.toString() ?: "0", Modifier.weight(1f))
                        MiniStatCard("Total Members", stats?.total_members?.toString() ?: "0", Modifier.weight(1f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BarChart, contentDescription = null, tint = OrgTextGray, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("WEEKLY COLLECTIONS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OrgTextGray)
                    }
                    Spacer(modifier = Modifier.height(24.dp))

                    // --- LIVE GRAPH LOGIC ---
                    val weeklyData = stats?.weekly_data ?: emptyList()
                    val maxAmount = weeklyData.maxOfOrNull { it.daily_total ?: 0.0 } ?: 1.0 // Prevent division by zero

                    if (weeklyData.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                            Text("No collections this week yet.", color = OrgTextGray)
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxWidth().height(150.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
                            weeklyData.forEach { dataPoint ->
                                val amount = dataPoint.daily_total ?: 0.0
                                // Calculate bar height as a percentage of the highest day (max 100dp)
                                val heightPct = if (maxAmount > 0) ((amount / maxAmount) * 100).toFloat() else 0f

                                BarItem(day = dataPoint.day, heightPercentage = heightPct)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CollectionsTab(navController: NavController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var collections by remember { mutableStateOf<List<CollectionItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Filter State
    var showFilterMenu by remember { mutableStateOf(false) }
    var currentSort by remember { mutableStateOf("Target Amount") }

    // Dialog State for "New" Button
    var showNewDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newTarget by remember { mutableStateOf("") }
    var newDueDate by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    fun fetchCollections() {
        coroutineScope.launch {
            try {
                val response = RetrofitClient.apiService.getCollections()
                if (response.isSuccessful) collections = response.body() ?: emptyList()
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to load collections", Toast.LENGTH_SHORT).show()
            } finally { isLoading = false }
        }
    }

    LaunchedEffect(Unit) { fetchCollections() }

    // Apply Filter Sorting
    val sortedCollections = when (currentSort) {
        "Target Amount" -> collections.sortedByDescending { it.target_amount ?: 0.0 }
        "Highest Progress" -> collections.sortedByDescending { (it.collected_amount ?: 0.0) / (it.target_amount?.takeIf { t -> t > 0 } ?: 1.0) }
        else -> collections
    }

    Column(modifier = Modifier.fillMaxSize().background(OrgBackground)) {

        DashboardHeader("Collections", "Manage fee drives", Icons.Default.Folder, navController) {
            Box {
                Icon(Icons.Default.FilterAlt, contentDescription = "Filter", tint = Color.White, modifier = Modifier.clickable { showFilterMenu = true })
                DropdownMenu(expanded = showFilterMenu, onDismissRequest = { showFilterMenu = false }) {
                    DropdownMenuItem(text = { Text("Sort by Target Amount") }, onClick = { currentSort = "Target Amount"; showFilterMenu = false })
                    DropdownMenuItem(text = { Text("Sort by Highest Progress") }, onClick = { currentSort = "Highest Progress"; showFilterMenu = false })
                }
            }
        }

        Column(modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState())) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("All Collections", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = OrgTextDark)

                // The fully functional NEW button!
                Button(
                    onClick = { showNewDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = OrgGreenPrimary),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("New", fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = OrgGreenPrimary) }
            } else if (sortedCollections.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) { Text("No active collections found.", color = OrgTextGray) }
            } else {
                sortedCollections.forEach { item ->
                    val safeTitle = item.title ?: "Untitled Collection"
                    val safeTarget = item.target_amount ?: 0.0
                    val safeCollected = item.collected_amount ?: 0.0
                    val safeMembers = item.members_paid ?: 0
                    val safeDate = item.due_date?.take(10) ?: "No Date"
                    val progress = if (safeTarget > 0) (safeCollected / safeTarget).toFloat() else 0f

                    CollectionCard(
                        title = safeTitle,
                        dueDate = safeDate,
                        progressText = "$safeMembers members paid",
                        progress = progress,
                        collected = "₱$safeCollected",
                        target = "₱$safeTarget"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    // --- NEW COLLECTION DIALOG ---
    if (showNewDialog) {
        AlertDialog(
            onDismissRequest = { if (!isSubmitting) showNewDialog = false },
            title = { Text("Create New Collection", fontWeight = FontWeight.Bold, color = OrgTextDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Collection Title") },
                        placeholder = { Text("e.g. Summer Outing Fund") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newTarget,
                        onValueChange = { newTarget = it },
                        label = { Text("Target Amount (₱)") },
                        placeholder = { Text("e.g. 15000") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newDueDate,
                        onValueChange = { newDueDate = it },
                        label = { Text("Due Date") },
                        placeholder = { Text("YYYY-MM-DD") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTitle.isBlank() || newTarget.isBlank() || newDueDate.isBlank()) {
                            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        isSubmitting = true
                        coroutineScope.launch {
                            try {
                                val targetAmount = newTarget.toDoubleOrNull() ?: 0.0
                                val request = CreateCollectionRequest(newTitle, targetAmount, newDueDate)
                                val response = RetrofitClient.apiService.createCollection(request)

                                if (response.isSuccessful) {
                                    Toast.makeText(context, "Collection Created!", Toast.LENGTH_SHORT).show()
                                    showNewDialog = false
                                    // Reset fields
                                    newTitle = ""
                                    newTarget = ""
                                    newDueDate = ""
                                    // Refresh the live list!
                                    fetchCollections()
                                } else {
                                    val errorCode = response.code()
                                    Toast.makeText(context, "Failed to create", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Network Error", Toast.LENGTH_SHORT).show()
                            } finally {
                                isSubmitting = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OrgGreenPrimary),
                    enabled = !isSubmitting
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp))
                    } else {
                        Text("Create", color = Color.White)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showNewDialog = false },
                    enabled = !isSubmitting
                ) {
                    Text("Cancel", color = OrgTextGray)
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
fun ReviewQueueTab(navController: NavController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var reviews by remember { mutableStateOf<List<ReviewItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Filter State
    var showFilterMenu by remember { mutableStateOf(false) }
    var currentFilter by remember { mutableStateOf("All Pending") }

    fun fetchQueue() {
        coroutineScope.launch {
            try {
                val response = RetrofitClient.apiService.getReviewQueue()
                if (response.isSuccessful) {
                    reviews = response.body()?.filter { it.status != "Confirmed" && it.status != "Rejected" } ?: emptyList()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to load reviews", Toast.LENGTH_SHORT).show()
            } finally { isLoading = false }
        }
    }

    LaunchedEffect(Unit) { fetchQueue() }

    val onUpdateStatus: (Int, String) -> Unit = { id, newStatus ->
        coroutineScope.launch {
            try {
                val response = RetrofitClient.apiService.updateReviewStatus(id, UpdateStatusRequest(newStatus))
                if (response.isSuccessful) {
                    Toast.makeText(context, "Payment $newStatus", Toast.LENGTH_SHORT).show()
                    fetchQueue()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Network Error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Apply Filter
    val filteredReviews = reviews.filter {
        when (currentFilter) {
            "AI Verified Only" -> it.status == "Verified"
            "Manual Review Only" -> it.status == "Pending" || it.status == "Suspicious"
            else -> true
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(OrgBackground)) {

        DashboardHeader("Review Queue", "Verify payments", Icons.Default.FactCheck, navController) {
            Box {
                Icon(Icons.Default.FilterAlt, contentDescription = "Filter", tint = Color.White, modifier = Modifier.clickable { showFilterMenu = true })
                DropdownMenu(expanded = showFilterMenu, onDismissRequest = { showFilterMenu = false }) {
                    DropdownMenuItem(text = { Text("All Pending") }, onClick = { currentFilter = "All Pending"; showFilterMenu = false })
                    DropdownMenuItem(text = { Text("AI Verified Only") }, onClick = { currentFilter = "AI Verified Only"; showFilterMenu = false })
                    DropdownMenuItem(text = { Text("Manual Review Only") }, onClick = { currentFilter = "Manual Review Only"; showFilterMenu = false })
                }
            }
        }

        Column(modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState())) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text(currentFilter, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = OrgTextDark)
                Text("${filteredReviews.size} items", fontSize = 12.sp, color = OrgTextGray)
            }
            Spacer(modifier = Modifier.height(16.dp))
            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = OrgGreenPrimary) }
            } else if (filteredReviews.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) { Text("🎉 No payments match this filter!", color = OrgTextGray) }
            } else {
                filteredReviews.forEach { review ->
                    ReviewCard(review = review, onUpdateStatus = onUpdateStatus)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun MembersTab(navController: NavController) {
    val context = LocalContext.current
    var members by remember { mutableStateOf<List<MemberItem>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            val response = RetrofitClient.apiService.getMembers()
            if (response.isSuccessful) members = response.body() ?: emptyList()
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to load members", Toast.LENGTH_SHORT).show()
        } finally { isLoading = false }
    }

    val filteredMembers = members.filter {
        (it.name?.contains(searchQuery, ignoreCase = true) == true) ||
                (it.email?.contains(searchQuery, ignoreCase = true) == true)
    }

    Column(modifier = Modifier.fillMaxSize().background(OrgBackground).verticalScroll(rememberScrollState())) {

        DashboardHeader("Members", "Member management", Icons.Default.People, navController) {
            Icon(Icons.Default.FilterAlt, contentDescription = "Filter", tint = Color.White.copy(alpha = 0.5f))
        }

        Column(modifier = Modifier.padding(24.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search members...", color = OrgTextGray, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = OrgTextGray) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color.White, focusedContainerColor = Color.White, unfocusedBorderColor = OrgCardOutline)
            )
            Spacer(modifier = Modifier.height(16.dp))
            if (isLoading) {
                CircularProgressIndicator(color = OrgGreenPrimary, modifier = Modifier.align(Alignment.CenterHorizontally))
            } else if (filteredMembers.isEmpty()) {
                Text("No members found.", color = OrgTextGray, modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                filteredMembers.forEach { member ->
                    val safeName = member.name ?: "Unknown Member"
                    val safeEmail = member.email ?: "No Email"
                    val initials = if (safeName.length >= 2) safeName.take(2).uppercase() else "UN"

                    MemberCard(
                        name = safeName,
                        initials = initials,
                        avatarColor = Color(0xFF1E88E5),
                        feeTitle = safeEmail,
                        amount = "Active",
                        status = "Registered",
                        statusColor = Color(0xFF4CAF50)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

// --- UI COMPONENT FUNCTIONS ---
@Composable
fun MiniStatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.15f)).padding(12.dp)) {
        Column {
            Text(title, color = Color.White.copy(alpha = 0.9f), fontSize = 10.sp, lineHeight = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BarItem(day: String, heightPercentage: Float) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.width(24.dp).height(heightPercentage.dp).clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)).background(OrgGreenPrimary))
        Spacer(modifier = Modifier.height(8.dp))
        Text(day, fontSize = 10.sp, color = OrgTextGray)
    }
}

@Composable
fun CollectionCard(title: String, dueDate: String, progressText: String, progress: Float, collected: String, target: String) {
    var showDetails by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, OrgCardOutline),
        modifier = Modifier.fillMaxWidth().clickable { showDetails = true } // <-- MAKES IT CLICKABLE
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontWeight = FontWeight.Bold, color = OrgTextDark, fontSize = 14.sp)
                Box(modifier = Modifier.background(OrgGreenLight, RoundedCornerShape(16.dp)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                    Text("Active", color = OrgGreenPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(12.dp), tint = OrgTextGray)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Due $dueDate", fontSize = 12.sp, color = OrgTextGray)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(progressText, fontSize = 12.sp, color = OrgTextGray)
                Text("${(progress * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OrgTextDark)
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)), color = OrgGreenPrimary, trackColor = OrgCardOutline)
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Column {
                    Text("Collected", fontSize = 10.sp, color = OrgTextGray)
                    Text(collected, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = OrgTextDark)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Target", fontSize = 10.sp, color = OrgTextGray)
                    Text(target, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = OrgTextGray)
                }
                Text("Tap to view details >", fontSize = 10.sp, color = OrgGreenPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }

    // --- THE POP-UP DETAILS DATA ---
    if (showDetails) {
        AlertDialog(
            onDismissRequest = { showDetails = false },
            title = { Text(title, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Collection Details", fontWeight = FontWeight.Bold, color = OrgTextGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Target Goal: $target")
                    Text("Currently Collected: $collected")
                    Text("Deadline: $dueDate")
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Status: ${(progress * 100).toInt()}% Completed", color = OrgGreenPrimary, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                TextButton(onClick = { showDetails = false }) { Text("Close", color = OrgGreenPrimary) }
            },
            containerColor = Color.White
        )
    }
}

@Composable
fun ReviewCard(review: ReviewItem, onUpdateStatus: (Int, String) -> Unit) {
    val isVerified = review.status == "Verified"
    val statusColor = if (isVerified) Color(0xFF4CAF50) else Color(0xFFFF9800)
    val statusText = if (isVerified) "AI VERIFIED" else "MANUAL REVIEW"
    val safeName = review.member_name ?: "Unknown Member"
    val initials = if (safeName.length >= 2) safeName.take(2).uppercase() else "UN"
    val safeFeeTitle = review.fee_title ?: "General Fund"
    val safeAmount = review.amount_paid ?: 0.0

    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, OrgCardOutline), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            // ... Header section remains the same ...
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row {
                    Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFF1E88E5)), contentAlignment = Alignment.Center) {
                        Text(initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(safeName, fontWeight = FontWeight.Bold, color = OrgTextDark, fontSize = 14.sp)
                        Text(safeFeeTitle, fontSize = 12.sp, color = OrgTextGray)
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(modifier = Modifier.border(1.dp, statusColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp)).background(statusColor.copy(alpha = 0.1f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(if (isVerified) Icons.Default.CheckCircle else Icons.Default.Pending, contentDescription = null, tint = statusColor, modifier = Modifier.size(10.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(statusText, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = statusColor)
                            }
                        }
                    }
                }
                Text("₱$safeAmount", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = OrgTextDark)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- NEW: THE RECEIPT IMAGE PREVIEW ---
            if (!review.receipt_url.isNullOrEmpty()) {
                Text("Attached Receipt:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OrgTextGray)
                Spacer(modifier = Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFF9FAFB)).border(1.dp, OrgCardOutline, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                    // We use Coil to load the image from your Node.js backend
                    coil.compose.AsyncImage(
                        model = review.receipt_url,
                        contentDescription = "Receipt Image",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Buttons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { onUpdateStatus(review.id, "Confirmed") }, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, Color(0xFF4CAF50)), shape = RoundedCornerShape(8.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF4CAF50))) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Confirm")
                }
                OutlinedButton(onClick = { onUpdateStatus(review.id, "Rejected") }, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, Color(0xFFE53935)), shape = RoundedCornerShape(8.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE53935))) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reject")
                }
            }
        }
    }
}

@Composable
fun MemberCard(name: String, initials: String, avatarColor: Color, feeTitle: String, amount: String, status: String, statusColor: Color) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, OrgCardOutline), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(20.dp)).background(avatarColor), contentAlignment = Alignment.Center) {
                        Text(initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(name, fontWeight = FontWeight.Bold, color = OrgTextDark, fontSize = 14.sp)
                        Text(feeTitle, fontSize = 12.sp, color = OrgTextGray)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (status == "Registered") Icons.Default.Check else Icons.Default.Schedule, contentDescription = null, tint = statusColor, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(status, color = statusColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = OrgTextGray), border = BorderStroke(1.dp, OrgCardOutline)) {
                    Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Email", color = OrgTextDark)
                }
            }
        }
    }
}