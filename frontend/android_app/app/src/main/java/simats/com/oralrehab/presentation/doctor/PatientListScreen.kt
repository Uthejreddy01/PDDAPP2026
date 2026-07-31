package simats.com.oralrehab.presentation.doctor

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import simats.com.oralrehab.data.model.User
import simats.com.oralrehab.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientListScreen(
    viewModel: DoctorViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onPatientClick: (String) -> Unit = {},
    onDashboardClick: () -> Unit = {},
    onAlertsClick: () -> Unit = {},
    onInsightsClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    // Avoid delegated properties to allow smart casting
    val patientsResource = viewModel.patientsState.value
    var searchQuery by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Patients", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Surface(
                            modifier = Modifier.size(32.dp).clip(CircleShape),
                            color = Color.LightGray
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onAlertsClick) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(icon = { Icon(Icons.Default.GridView, null) }, label = { Text("Dashboard") }, selected = false, onClick = onDashboardClick)
                NavigationBarItem(icon = { Icon(Icons.Default.People, null) }, label = { Text("Patients") }, selected = true, onClick = {})
                NavigationBarItem(icon = { Icon(Icons.Default.Notifications, null) }, label = { Text("Alerts") }, selected = false, onClick = onAlertsClick)
                NavigationBarItem(icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("Study") }, selected = false, onClick = onInsightsClick)
                NavigationBarItem(icon = { Icon(Icons.Default.Person, null) }, label = { Text("Profile") }, selected = false, onClick = onSettingsClick)
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.generateInviteCode() },
                containerColor = Color(0xFF00695C),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Add Patient")
            }
        }
    ) { padding ->
        val inviteResource = viewModel.inviteCodeState.value

        // Invite Code Dialog
        if (inviteResource != null) {
            AlertDialog(
                onDismissRequest = { viewModel.clearInviteCode() },
                title = { Text("Invite Patient", fontWeight = FontWeight.Bold) },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("Share this 6-digit code with your patient to link them to your account.")
                        Spacer(modifier = Modifier.height(24.dp))
                        when (inviteResource) {
                            is Resource.Loading -> CircularProgressIndicator()
                            is Resource.Error -> Text(inviteResource.message ?: "Failed to generate code", color = Color.Red)
                            is Resource.Success -> {
                                Text(
                                    text = inviteResource.data ?: "",
                                    fontSize = 42.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 8.sp,
                                    color = Color(0xFF00695C)
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { viewModel.clearInviteCode() }) {
                        Text("Close")
                    }
                }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FF))
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text("Search patients...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.LightGray,
                    unfocusedBorderColor = Color.LightGray,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Filters
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = true, onClick = { }, label = { Text("All") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF004D40), selectedLabelColor = Color.White))
                FilterChip(selected = false, onClick = { }, label = { Text("Needs Attention") })
                FilterChip(selected = false, onClick = { }, label = { Text("Static Mode") })
                FilterChip(selected = false, onClick = { }, label = { Text("Dynamic Mode") })
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Patient Cards
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (patientsResource) {
                    is Resource.Loading -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                    }
                    is Resource.Error -> {
                        Text(patientsResource.message ?: "Error loading patients", color = Color.Red, modifier = Modifier.align(Alignment.CenterHorizontally))
                    }
                    is Resource.Success -> {
                        val data = patientsResource.data
                        val filteredPatients = data?.filter { 
                            it.name.contains(searchQuery, ignoreCase = true) 
                        } ?: emptyList()
                        
                        if (filteredPatients.isEmpty()) {
                            Text("No patients found", modifier = Modifier.padding(16.dp).align(Alignment.CenterHorizontally), color = Color.Gray)
                        } else {
                            filteredPatients.forEach { patient ->
                                val initials = patient.name.split(" ").mapNotNull { it.firstOrNull()?.toString() }.joinToString("")
                                val adherenceStr = if (patient.adherenceRate != null) "${patient.adherenceRate.toInt()}%" else "100%"
                                val painStr = if (patient.latestPainLevel != null) "Last pain: ${patient.latestPainLevel}" else "Last pain: 0"
                                
                                val statusColor = when {
                                    patient.latestPainLevel != null && patient.latestPainLevel > 7 -> Color(0xFFC62828)
                                    patient.adherenceRate != null && patient.adherenceRate < 60 -> Color(0xFFFFA000)
                                    else -> Color(0xFF4CAF50)
                                }

                                PatientListItem(
                                    initials = initials,
                                    name = "${patient.name} [${patient.condition ?: "Oral Surgery"}]",
                                    day = "Day ${patient.recoveryDay}",
                                    mode = patient.algorithmMode.uppercase(),
                                    adherence = adherenceStr,
                                    pain = painStr,
                                    indicatorColor = statusColor
                                ) { 
                                    onPatientClick(patient.uid) 
                                }
                            }
                        }
                    }
                    else -> {
                        // Initial null state
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun PatientListItem(initials: String, name: String, day: String, mode: String, adherence: String, pain: String, indicatorColor: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(12.dp),
                color = indicatorColor.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, indicatorColor)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(initials, color = indicatorColor, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(day, fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(color = Color(0xFFE8EAF6), shape = RoundedCornerShape(4.dp)) {
                        Text(mode, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3F51B5))
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(adherence, fontWeight = FontWeight.Bold, color = indicatorColor, fontSize = 16.sp)
                Text(pain, fontSize = 10.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(indicatorColor))
            }
        }
    }
}
