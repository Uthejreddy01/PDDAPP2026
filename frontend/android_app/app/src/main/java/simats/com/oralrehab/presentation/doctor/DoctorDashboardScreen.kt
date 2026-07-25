package simats.com.oralrehab.presentation.doctor

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import simats.com.oralrehab.utils.Resource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import simats.com.oralrehab.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorDashboardScreen(
    viewModel: DoctorViewModel = hiltViewModel(),
    onPatientListClick: () -> Unit = {},
    onStudyCompClick: () -> Unit = {},
    onSendMessageClick: () -> Unit = {},
    onAlertsClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    // Avoid delegated property to allow smart casting
    val dashboardStatsState = viewModel.dashboardStatsState.value

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(36.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = PurpleLight
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Dashboard, contentDescription = null, tint = PurpleDoctor, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Doctor Dashboard", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = TextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = onAlertsClick) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = TextSecondary)
                    }
                    IconButton(onClick = onSettingsClick) {
                        Surface(
                            modifier = Modifier.size(36.dp).clip(CircleShape),
                            color = GrayMuted.copy(alpha = 0.2f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = TextSecondary)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundPrimary)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(icon = { Icon(Icons.Default.GridView, null) }, label = { Text("Overview") }, selected = true, onClick = {})
                NavigationBarItem(icon = { Icon(Icons.Default.People, null) }, label = { Text("Patients") }, selected = false, onClick = onPatientListClick)
                NavigationBarItem(icon = { Icon(Icons.Default.Notifications, null) }, label = { Text("Alerts") }, selected = false, onClick = onAlertsClick)
                NavigationBarItem(icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("Analytics") }, selected = false, onClick = onStudyCompClick)
                NavigationBarItem(icon = { Icon(Icons.Default.Person, null) }, label = { Text("Settings") }, selected = false, onClick = onSettingsClick)
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(BackgroundPrimary)) {
            if (dashboardStatsState is Resource.Loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter), color = PurpleDoctor)
            }

            if (dashboardStatsState is Resource.Error) {
                Column(modifier = Modifier.align(Alignment.Center).padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ErrorOutline, null, tint = RedDanger, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(dashboardStatsState.message ?: "Server unavailable", color = TextSecondary, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Button(onClick = { viewModel.getDashboardStats() }, modifier = Modifier.padding(top = 16.dp), colors = ButtonDefaults.buttonColors(containerColor = PurpleDoctor)) {
                        Text("Retry")
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Summary Cards with Gradient
                val stats = (dashboardStatsState as? Resource.Success)?.data
                
                Text("Clinical Summary", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary)
                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    val patientCount = stats?.activePatients?.toString() ?: "..."
                    DashboardStatCard("ACTIVE PATIENTS", patientCount, "Live", icon = Icons.Default.Group, gradient = listOf(PurpleDoctor, Color(0xFF4527A0)), modifier = Modifier.weight(1f), onClick = onPatientListClick)
                    
                    val adherence = stats?.averageAdherence?.toInt()?.toString() ?: "..."
                    DashboardStatCard("ADHERENCE", "$adherence%", "Average", icon = Icons.Default.Timeline, gradient = listOf(TealGradientStart, TealGradientEnd), modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    val pain = String.format(Locale.US, "%.1f", stats?.averagePainToday ?: 0.0)
                    DashboardStatCard("AVG. PAIN", pain, "Latest", icon = Icons.Default.TrendingDown, gradient = listOf(Color(0xFFEF6C00), Color(0xFFE65100)), modifier = Modifier.weight(1f))
                    
                    val needsAttention = stats?.needsAttentionCount?.toString() ?: "0"
                    DashboardStatCard("ALERTS", needsAttention, "Critical", icon = Icons.Default.Warning, gradient = listOf(Color(0xFFC62828), Color(0xFFB71C1C)), modifier = Modifier.weight(1f), onClick = onAlertsClick)
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Quick Actions
                Text("Quick Access", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary)
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionButton(Icons.Default.PersonSearch, "PATIENTS", modifier = Modifier.weight(1f), onClick = onPatientListClick)
                    QuickActionButton(Icons.AutoMirrored.Filled.CompareArrows, "INSIGHTS", modifier = Modifier.weight(1f), onClick = onStudyCompClick)
                    QuickActionButton(Icons.Default.ChatBubbleOutline, "MESSAGES", modifier = Modifier.weight(1f), onClick = onSendMessageClick)
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Alerts Section
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Urgent Alerts", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    TextButton(onClick = onAlertsClick) {
                        Text("View All", color = PurpleDoctor, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (stats?.alerts.isNullOrEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                        Text("No critical alerts today", color = TextTertiary, fontSize = 14.sp)
                    }
                } else {
                    stats?.alerts?.forEach { alert ->
                        AlertCard(alert.name, alert.description, alert.isHigh) { onPatientListClick() }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text("Recent Activity", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderColor.copy(alpha = 0.5f))
                ) {
                    Column {
                        if (stats?.recentActivity.isNullOrEmpty()) {
                            Text("No activity reported", modifier = Modifier.padding(24.dp).align(Alignment.CenterHorizontally), color = TextTertiary)
                        } else {
                            stats?.recentActivity?.forEachIndexed { index, activity ->
                                ActivityItem(
                                    if (activity.isAlert) Icons.Default.Warning else Icons.Default.CheckCircle,
                                    activity.title,
                                    activity.desc,
                                    activity.time,
                                    isAlert = activity.isAlert
                                ) { onPatientListClick() }
                                
                                if (index < stats.recentActivity.size - 1) {
                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = BorderColor.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun DashboardStatCard(label: String, value: String, subValue: String, icon: androidx.compose.ui.graphics.vector.ImageVector, gradient: List<Color>, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.background(Brush.linearGradient(gradient)).padding(16.dp)) {
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(label, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color.White.copy(alpha = 0.7f))
                    Icon(icon, null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(subValue, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.8f))
            }
        }
    }
}

@Composable
fun QuickActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(64.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderColor.copy(alpha = 0.5f))
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, null, modifier = Modifier.size(20.dp), tint = PurpleDoctor)
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AlertCard(name: String, description: String, isHigh: Boolean, onClick: () -> Unit = {}) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, if (isHigh) RedDanger.copy(alpha = 0.2f) else BorderColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.width(4.dp).height(32.dp).clip(CircleShape).background(if (isHigh) RedDanger else AmberWarning))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                Text(description, color = if (isHigh) RedDanger else TextSecondary, fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = GrayMuted)
        }
    }
}

@Composable
fun ActivityItem(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, desc: String, time: String, isAlert: Boolean = false, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(10.dp),
            color = if (isAlert) RedLight else GreenLight
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = if (isAlert) RedDanger else GreenSuccess, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
            Text(desc, color = TextSecondary, fontSize = 12.sp)
        }
        Text(time, fontSize = 10.sp, color = TextTertiary)
    }
}
