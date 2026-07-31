package simats.com.oralrehab.presentation.doctor

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.*
import simats.com.oralrehab.utils.Resource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientDetailScreen(
    patientId: String? = null,
    onBackClick: () -> Unit = {},
    onViewChartsClick: () -> Unit = {},
    onAlgorithmDebugClick: () -> Unit = {},
    onSendMessageClick: () -> Unit = {},
    onIntensityOverrideClick: () -> Unit = {},
    onReportsClick: () -> Unit = {},
    onDashboardClick: () -> Unit = {},
    onPatientsClick: () -> Unit = {},
    onAlertsClick: () -> Unit = {},
    onStudyClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    viewModel: PatientDetailViewModel = hiltViewModel()
) {
    val patientState by viewModel.patientState
    val logsState by viewModel.logsState

    LaunchedEffect(patientId) {
        patientId?.let { viewModel.loadPatient(it) }
    }
    Scaffold(
        topBar = {
            val patientName = (patientState as? Resource.Success)?.data?.name ?: patientId ?: "Patient Details"
            TopAppBar(
                title = { Text(patientName, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    val currentMode = (patientState as? Resource.Success)?.data?.algorithmMode?.uppercase() ?: "STATIC"
                    Surface(
                        color = if (currentMode == "DYNAMIC") Color(0xFFE8EAF6) else Color(0xFFE0F2F1),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.clickable { onAlgorithmDebugClick() }
                    ) {
                        Text(
                            currentMode,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = if (currentMode == "DYNAMIC") Color(0xFF3F51B5) else Color(0xFF00897B),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onSendMessageClick) {
                        Icon(Icons.Default.ChatBubbleOutline, contentDescription = "Message")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(icon = { Icon(Icons.Default.GridView, null) }, label = { Text("Dashboard") }, selected = false, onClick = onDashboardClick)
                NavigationBarItem(icon = { Icon(Icons.Default.People, null) }, label = { Text("Patients") }, selected = true, onClick = onPatientsClick)
                NavigationBarItem(icon = { Icon(Icons.Default.Notifications, null) }, label = { Text("Alerts") }, selected = false, onClick = onAlertsClick)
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
                .padding(16.dp)
        ) {
            when (patientState) {
                is Resource.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF00897B))
                    }
                }
                is Resource.Error -> {
                    Text("Error loading patient data: ${(patientState as Resource.Error).message}", color = Color.Red)
                }
                is Resource.Success -> {
                    val patient = patientState.data!!
                    
                    // Header Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.size(64.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFE0F2F1)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = patient.name.split(" ").mapNotNull { it.firstOrNull()?.toString() }.joinToString(""),
                                        color = Color(0xFF00897B),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(patient.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Surface(color = Color(0xFFF1F1F1), shape = RoundedCornerShape(4.dp)) {
                                        Text(patient.gender.uppercase(), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text("Surgery: ${patient.surgeryDate.ifEmpty { "N/A" }}", fontSize = 12.sp, color = Color.Gray)
                                Text("Recovery Day: ${patient.recoveryDay}", fontSize = 12.sp, color = Color(0xFF00897B))
                            }
                            Surface(color = Color(0xFF00897B), shape = RoundedCornerShape(8.dp)) {
                                Text("DAY ${patient.recoveryDay}", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    // Compute dynamic stats from patient and logsState
                    val logs = (logsState as? Resource.Success)?.data ?: emptyList()
                    
                    val latestLog = logs.maxByOrNull { it.date }
                    val painLevelStr = if (latestLog != null) "${latestLog.painLevel} / 10" else "0 / 10"
                    
                    val adherenceRate = if (logs.isNotEmpty()) {
                        val totalExercises = logs.flatMap { it.exercises ?: emptyList() }.size
                        val completedExercises = logs.flatMap { it.exercises ?: emptyList() }.count { it.completed }
                        if (totalExercises == 0) 100.0 else (completedExercises.toDouble() / totalExercises) * 100.0
                    } else 100.0
                    val adherenceStr = "${adherenceRate.toInt()} %"
                    
                    val intensityStr = if (latestLog != null) {
                        latestLog.assignedIntensityLevel ?: patient.algorithmMode
                    } else {
                        patient.algorithmMode
                    }
                    
                    val lastActiveStr = if (latestLog != null) {
                        try {
                            val logDate = java.time.LocalDate.parse(latestLog.date)
                            val today = java.time.LocalDate.now()
                            val daysBetween = java.time.temporal.ChronoUnit.DAYS.between(logDate, today)
                            when (daysBetween) {
                                0L -> "Today"
                                1L -> "Yesterday"
                                else -> "$daysBetween days ago"
                            }
                        } catch (e: Exception) {
                            latestLog.date
                        }
                    } else {
                        "No activity yet"
                    }

                    // Stats Grid
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PatientStatItem("PAIN LEVEL", painLevelStr, modifier = Modifier.weight(1f))
                        PatientStatItem("ADHERENCE", adherenceStr, modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PatientStatItem("INTENSITY", intensityStr.uppercase(), modifier = Modifier.weight(1f))
                        PatientStatItem("LAST ACTIVE", lastActiveStr, modifier = Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Actions
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onViewChartsClick, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp)) {
                            Text("Charts", fontSize = 11.sp)
                        }
                        OutlinedButton(onClick = onIntensityOverrideClick, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp)) {
                            Text("Override", fontSize = 11.sp)
                        }
                        OutlinedButton(onClick = onSendMessageClick, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp)) {
                            Text("Message", fontSize = 11.sp)
                        }
                        OutlinedButton(onClick = onReportsClick, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp)) {
                            Text("Export", fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text("RECENT SESSIONS (7 DAYS)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        val today = java.time.LocalDate.now()
                        (0..6).reversed().forEach { daysAgo ->
                            val checkDate = today.minusDays(daysAgo.toLong())
                            val checkDateStr = checkDate.toString()
                            
                            val matchingLog = logs.firstOrNull { it.date == checkDateStr }
                            
                            val dayOfWeekChar = checkDate.dayOfWeek.name.take(1)
                            
                            val indicatorColor = when {
                                matchingLog == null -> Color.LightGray.copy(alpha = 0.5f)
                                matchingLog.overallStatus.equals("completed", ignoreCase = true) ||
                                matchingLog.overallStatus.equals("done", ignoreCase = true) ||
                                matchingLog.overallStatus.equals("good", ignoreCase = true) -> Color(0xFF00897B)
                                else -> Color(0xFFFFB300)
                            }
                            
                            DayIndicator(dayOfWeekChar, indicatorColor)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text("RECENT FEEDBACK", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    val feedbackLogs = logs.filter { !it.feedback.isNullOrBlank() }
                        .sortedByDescending { it.date }
                        .take(3)
                        
                    if (feedbackLogs.isEmpty()) {
                        Text("No feedback recorded yet.", color = Color.Gray, fontSize = 14.sp)
                    } else {
                        feedbackLogs.forEach { logItem ->
                            FeedbackCard(logItem.feedback ?: "", logItem.date)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("DOCTOR NOTES (PRIVATE)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Icon(Icons.Default.Edit, null, tint = Color(0xFF00897B), modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                    ) {
                        val notesText = if (!patient.condition.isNullOrBlank()) {
                            patient.condition
                        } else {
                            "Patient is on Day ${patient.recoveryDay} of recovery. Current mode is ${patient.algorithmMode.uppercase()}. Progressing consistently with prescribed oral rehabilitation protocol."
                        }
                        Text(
                            notesText,
                            modifier = Modifier.padding(16.dp),
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = Color.DarkGray
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun PatientStatItem(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DayIndicator(day: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(day, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Spacer(modifier = Modifier.height(4.dp))
        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(color))
    }
}

@Composable
fun FeedbackCard(text: String, time: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8EAF6).copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("\"$text\"", fontSize = 14.sp, color = Color.DarkGray)
            Spacer(modifier = Modifier.height(8.dp))
            Text(time, fontSize = 10.sp, color = Color.Gray)
        }
    }
}
