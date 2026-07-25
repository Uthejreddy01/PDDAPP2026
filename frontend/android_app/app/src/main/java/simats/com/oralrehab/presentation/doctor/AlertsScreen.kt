package simats.com.oralrehab.presentation.doctor

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import simats.com.oralrehab.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(
    onBackClick: () -> Unit = {},
    onViewPatientClick: (String) -> Unit = {},
    onSendMessageClick: (String) -> Unit = {},
    onDashboardClick: () -> Unit = {},
    onPatientsClick: () -> Unit = {},
    onStudyClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    viewModel: DoctorViewModel = hiltViewModel()
) {
    val statsState by viewModel.dashboardStatsState
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Alerts", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(12.dp))
                        if (statsState is Resource.Success) {
                            val alertCount = (statsState as Resource.Success).data?.alerts?.size ?: 0
                            Surface(color = Color(0xFFE1BEE7), shape = RoundedCornerShape(4.dp)) {
                                Text("$alertCount ACTIVE", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = Color(0xFF7B1FA2), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filter")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(icon = { Icon(Icons.Default.GridView, null) }, label = { Text("Dashboard") }, selected = false, onClick = onDashboardClick)
                NavigationBarItem(icon = { Icon(Icons.Default.People, null) }, label = { Text("Patients") }, selected = false, onClick = onPatientsClick)
                NavigationBarItem(icon = { Icon(Icons.Default.Notifications, null) }, label = { Text("Alerts") }, selected = true, onClick = {})
                NavigationBarItem(icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("Study") }, selected = false, onClick = onStudyClick)
                NavigationBarItem(icon = { Icon(Icons.Default.Person, null) }, label = { Text("Profile") }, selected = false, onClick = onSettingsClick)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FF))
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = true, onClick = { }, label = { Text("All") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF673AB7), selectedLabelColor = Color.White))
                FilterChip(selected = false, onClick = { }, label = { Text("High Pain") })
                FilterChip(selected = false, onClick = { }, label = { Text("Low Adherence") })
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Alert List
            when (statsState) {
                is Resource.Loading -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF673AB7))
                    }
                }
                is Resource.Error -> {
                    Text("Error loading alerts", modifier = Modifier.padding(16.dp), color = Color.Red)
                }
                is Resource.Success -> {
                    val alerts = (statsState as Resource.Success).data?.alerts ?: emptyList()
                    if (alerts.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().padding(64.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.CheckCircle, null, tint = Color.LightGray, modifier = Modifier.size(64.dp))
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("All caught up!", color = Color.Gray, fontWeight = FontWeight.Bold)
                                Text("No active alerts at the moment.", color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                    } else {
                        Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            alerts.forEach { alert ->
                                DetailedAlertCard(
                                    name = alert.name, 
                                    tag = if (alert.isHigh) "HIGH PAIN ALERT" else "ADHERENCE ALERT", 
                                    desc = alert.description, 
                                    time = "Recently", 
                                    indicatorColor = if (alert.isHigh) Color.Red else Color(0xFFFFB300), 
                                    onViewClick = { onViewPatientClick(alert.patientId) }, 
                                    onSendClick = { onSendMessageClick(alert.patientId) }
                                )
                            }
                        }
                    }
                }
                else -> {}
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Resolved Alerts placeholder
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                color = Color.White,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircleOutline, null, tint = Color.Gray)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Resolved Alerts (History)", color = Color.Gray, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Icon(Icons.Default.KeyboardArrowDown, null, tint = Color.Gray)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun DetailedAlertCard(name: String, tag: String, desc: String, time: String, indicatorColor: Color, onViewClick: () -> Unit, onSendClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(tag, color = indicatorColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Text(time, fontSize = 10.sp, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(desc, fontSize = 13.sp, color = Color.DarkGray, lineHeight = 18.sp)
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
            Row(modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onViewClick, modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Visibility, null, modifier = Modifier.size(16.dp), tint = Color(0xFF673AB7))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("View Patient", color = Color(0xFF673AB7))
                    }
                }
                Box(modifier = Modifier.width(1.dp).height(48.dp).background(Color.LightGray.copy(alpha = 0.3f)))
                TextButton(onClick = onSendClick, modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.Send, null, modifier = Modifier.size(16.dp), tint = Color(0xFF673AB7))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Send Message", color = Color(0xFF673AB7))
                    }
                }
            }
        }
    }
}
