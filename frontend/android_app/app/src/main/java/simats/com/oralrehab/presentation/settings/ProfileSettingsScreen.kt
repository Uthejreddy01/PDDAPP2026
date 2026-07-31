package simats.com.oralrehab.presentation.settings

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import simats.com.oralrehab.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSettingsScreen(
    role: String? = "patient",
    onBackClick: () -> Unit,
    onHomeNavClick: () -> Unit = {},
    onExercisesNavClick: () -> Unit = {},
    onMessagesNavClick: () -> Unit = {},
    onHelpAboutClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    // Doctor specific nav
    onDashboardNavClick: () -> Unit = {},
    onAlertsNavClick: () -> Unit = {},
    onStudyNavClick: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val userState by viewModel.userState
    var showAlgorithmDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold, color = Color(0xFF00695C)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF00695C))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                if (role == "doctor") {
                    NavigationBarItem(icon = { Icon(Icons.Default.GridView, null) }, label = { Text("Dashboard") }, selected = false, onClick = onDashboardNavClick)
                    NavigationBarItem(icon = { Icon(Icons.Default.People, null) }, label = { Text("Patients") }, selected = false, onClick = onHomeNavClick)
                    NavigationBarItem(icon = { Icon(Icons.Default.Notifications, null) }, label = { Text("Alerts") }, selected = false, onClick = onAlertsNavClick)
                    NavigationBarItem(icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("Study") }, selected = false, onClick = onStudyNavClick)
                    NavigationBarItem(icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Profile") }, selected = true, onClick = {})
                } else {
                    NavigationBarItem(icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") }, selected = false, onClick = onHomeNavClick)
                    NavigationBarItem(icon = { Icon(Icons.Default.FitnessCenter, null) }, label = { Text("Exercises") }, selected = false, onClick = onExercisesNavClick)
                    NavigationBarItem(icon = { Icon(Icons.Default.ChatBubbleOutline, null) }, label = { Text("Messages") }, selected = false, onClick = onMessagesNavClick)
                    NavigationBarItem(icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Settings") }, selected = true, onClick = {})
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FF))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (userState) {
                is Resource.Loading -> {
                    CircularProgressIndicator(color = Color(0xFF00897B))
                }
                is Resource.Error -> {
                    Text("Error loading profile", color = Color.Red)
                }
                is Resource.Success -> {
                    val user = userState.data!!
                    
                    // Profile Header
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.size(80.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = if (user.role?.lowercase() == "doctor") Color(0xFF673AB7) else Color(0xFF00897B)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            val initials = user.name.split(" ").mapNotNull { it.firstOrNull()?.toString() }.joinToString("").take(2)
                            Text(initials, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(user.name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = if (user.role?.lowercase() == "doctor") Color(0xFFEDE7F6) else Color(0xFFE0F2F1),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                user.role,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (user.role?.lowercase() == "doctor") Color(0xFF673AB7) else Color(0xFF00897B)
                            )
                        }
                    }
                    Text(user.email, color = Color.Gray, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!user.gender.isNullOrEmpty()) {
                            Surface(color = Color.LightGray.copy(alpha = 0.25f), shape = RoundedCornerShape(4.dp)) {
                                Text(
                                    user.gender.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 11.sp,
                                    color = Color.DarkGray,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        if (!user.dob.isNullOrEmpty()) {
                            Surface(color = Color.LightGray.copy(alpha = 0.25f), shape = RoundedCornerShape(4.dp)) {
                                Text(
                                    user.dob,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 11.sp,
                                    color = Color.DarkGray,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                    TextButton(onClick = { showEditProfileDialog = true }) {
                        Text("EDIT PROFILE", color = if (user.role?.lowercase() == "doctor") Color(0xFF673AB7) else Color(0xFF00897B), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    if (showEditProfileDialog) {
                        var editName by remember { mutableStateOf(user.name) }
                        var editGender by remember { mutableStateOf(if (user.gender.isEmpty()) "Male" else user.gender) }
                        var editDob by remember { mutableStateOf(user.dob) }

                        AlertDialog(
                            onDismissRequest = { showEditProfileDialog = false },
                            title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
                            text = {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    OutlinedTextField(
                                        value = user.email,
                                        onValueChange = {},
                                        enabled = false,
                                        label = { Text("Email Address") },
                                        supportingText = { Text("Email address cannot be changed", fontSize = 10.sp, color = Color.Gray) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    OutlinedTextField(
                                        value = editName,
                                        onValueChange = { editName = it },
                                        label = { Text("Full Name") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text("Gender", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        listOf("Male", "Female", "Other").forEach { option ->
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .clickable { editGender = option }
                                                    .padding(vertical = 4.dp)
                                            ) {
                                                RadioButton(
                                                    selected = editGender.equals(option, ignoreCase = true),
                                                    onClick = { editGender = option }
                                                )
                                                Text(option, fontSize = 13.sp)
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    OutlinedTextField(
                                        value = editDob,
                                        onValueChange = { editDob = it },
                                        label = { Text("Date of Birth (YYYY-MM-DD)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true
                                    )
                                }
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        viewModel.updateProfileDetails(editName, editGender, editDob)
                                        showEditProfileDialog = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B))
                                ) {
                                    Text("Save")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showEditProfileDialog = false }) {
                                    Text("Cancel")
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Account Section
                    SettingSectionHeader("ACCOUNT")
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
                    ) {
                        Column {
                            SettingItem(Icons.Default.Lock, "Change Password")
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.LightGray.copy(alpha = 0.2f))
                            SettingItem(Icons.Default.Notifications, "Notification Preferences")
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.LightGray.copy(alpha = 0.2f))
                             if (user.role?.lowercase() == "patient") {
                                SettingItem(Icons.Default.LocalHospital, "Clinic ID", value = user.doctorId ?: "None")
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.LightGray.copy(alpha = 0.2f))
                                SettingItem(
                                    icon = Icons.Default.Psychology,
                                    label = "Algorithm Mode",
                                    value = if (user.algorithmMode?.lowercase() == "dynamic") "Dynamic" else "Static",
                                    valueBadge = true,
                                    onClick = { showAlgorithmDialog = true }
                                )
                            } else if (user.role?.lowercase() == "doctor") {
                                SettingItem(Icons.Default.Work, "Medical ID", value = user.uid.take(8))
                            }
                        }
                    }

                    if (showAlgorithmDialog) {
                        AlertDialog(
                            onDismissRequest = { showAlgorithmDialog = false },
                            title = { Text("Select Algorithm Mode") },
                            text = {
                                Column {
                                    Text("Select the exercise intensity progression algorithm mode:")
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                viewModel.updateAlgorithmMode("static")
                                                showAlgorithmDialog = false
                                            }
                                            .padding(vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                         RadioButton(
                                            selected = user.algorithmMode?.lowercase() == "static",
                                            onClick = {
                                                viewModel.updateAlgorithmMode("static")
                                                showAlgorithmDialog = false
                                            }
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Static (Day-based)")
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                viewModel.updateAlgorithmMode("dynamic")
                                                showAlgorithmDialog = false
                                            }
                                            .padding(vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = user.algorithmMode?.lowercase() == "dynamic",
                                            onClick = {
                                                viewModel.updateAlgorithmMode("dynamic")
                                                showAlgorithmDialog = false
                                            }
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Dynamic (Pain & Adherence-based)")
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = { showAlgorithmDialog = false }) {
                                    Text("Cancel")
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // App Section
            SettingSectionHeader("APP")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
            ) {
                Column {
                    SettingItem(Icons.Default.Language, "Language", value = "English")
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.LightGray.copy(alpha = 0.2f))
                    SettingItem(Icons.AutoMirrored.Filled.HelpOutline, "Help & About", onClick = onHelpAboutClick)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Actions Section
            SettingSectionHeader("ACTIONS")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
            ) {
                Column {
                    SettingItem(Icons.AutoMirrored.Filled.Logout, "Log Out", iconColor = Color(0xFFD32F2F), textColor = Color(0xFFD32F2F), onClick = {
                        viewModel.logout()
                        onLogoutClick()
                    })
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.LightGray.copy(alpha = 0.2f))
                    SettingItem(Icons.Default.Delete, "Delete Account", iconColor = Color(0xFFD32F2F), textColor = Color(0xFFD32F2F))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            Text("OralRehab Clinical v3.0.0", color = Color.LightGray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SettingSectionHeader(title: String) {
    Text(
        title,
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = Color.Gray
    )
}

@Composable
fun SettingItem(
    icon: ImageVector,
    label: String,
    value: String? = null,
    valueAction: String? = null,
    valueBadge: Boolean = false,
    iconColor: Color = Color.Gray,
    textColor: Color = Color.Black,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = iconColor, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(label, modifier = Modifier.weight(1f), color = textColor, fontSize = 15.sp)
        
        if (value != null) {
            if (valueBadge) {
                Surface(color = Color(0xFFE8EAF6), shape = RoundedCornerShape(4.dp)) {
                    Text(value, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 10.sp, color = Color(0xFF3F51B5), fontWeight = FontWeight.Bold)
                }
            } else {
                Text(value, fontSize = 14.sp, color = Color.Gray)
            }
        }
        
        if (valueAction != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(valueAction, fontSize = 12.sp, color = Color(0xFF00897B), fontWeight = FontWeight.Bold)
        } else if (value == null || valueBadge) {
            Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray, modifier = Modifier.size(16.dp))
        }
    }
}
