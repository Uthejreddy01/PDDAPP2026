package simats.com.oralrehab.presentation.doctor

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.core.entry.entryModelOf
import simats.com.oralrehab.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PainAdherenceChartScreen(
    patientId: String? = null,
    onBackClick: () -> Unit = {},
    viewModel: DoctorViewModel = hiltViewModel(),
    onDashboardNavClick: () -> Unit = {},
    onPatientsNavClick: () -> Unit = {},
    onAlertsNavClick: () -> Unit = {},
    onStudyNavClick: () -> Unit = {},
    onSettingsNavClick: () -> Unit = {}
) {
    // Avoid delegated properties to allow smart casting and fix getValue error
    val patientState = viewModel.selectedPatientState.value
    val logsState = viewModel.selectedPatientLogsState.value

    androidx.compose.runtime.LaunchedEffect(patientId) {
        patientId?.let { viewModel.getPatientDetails(it) }
    }

    val patient = (patientState as? Resource.Success)?.data
    val logs = (logsState as? Resource.Success)?.data ?: emptyList()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(patient?.name ?: patientId ?: "Leo Smith", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(icon = { Icon(Icons.Default.GridView, null) }, label = { Text("Dashboard") }, selected = false, onClick = onDashboardNavClick)
                NavigationBarItem(icon = { Icon(Icons.Default.People, null) }, label = { Text("Patients") }, selected = true, onClick = onPatientsNavClick)
                NavigationBarItem(icon = { Icon(Icons.Default.Notifications, null) }, label = { Text("Alerts") }, selected = false, onClick = onAlertsNavClick)
                NavigationBarItem(icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("Study") }, selected = false, onClick = onStudyNavClick)
                NavigationBarItem(icon = { Icon(Icons.Default.Person, null) }, label = { Text("Profile") }, selected = false, onClick = onSettingsNavClick)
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
            // Time Range Selectors
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TimeChip("7d", false)
                TimeChip("14d", true)
                TimeChip("30d", false)
                TimeChip("All", false)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Pain Trend Chart Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Pain Trend (0-10)", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ChartLegendItem("Score", Color(0xFF673AB7))
                            Spacer(modifier = Modifier.width(12.dp))
                            ChartLegendItem("Avg", Color.LightGray, isDashed = true)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    val painEntryModel = if (logs.isNotEmpty()) {
                        val scores = logs.map { it.painLevel.toFloat() }.toFloatArray()
                        entryModelOf(*scores.toTypedArray())
                    } else {
                        entryModelOf(0f)
                    }
                    
                    Chart(
                        chart = lineChart(),
                        model = painEntryModel,
                        startAxis = rememberStartAxis(),
                        bottomAxis = rememberBottomAxis(),
                        modifier = Modifier.fillMaxWidth().height(200.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Day 1", fontSize = 10.sp, color = Color.Gray)
                        Text("Day 7", fontSize = 10.sp, color = Color.Gray)
                        Text("Day 14", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Daily Adherence Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Daily Adherence", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    val adherenceEntryModel = if (logs.isNotEmpty()) {
                        val adherence = logs.map { 
                            if (it.overallStatus.equals("completed", ignoreCase = true) || 
                                it.overallStatus.equals("done", ignoreCase = true) || 
                                it.overallStatus.equals("good", ignoreCase = true)) 1f else 0.5f 
                        }.toFloatArray()
                        entryModelOf(*adherence.toTypedArray())
                    } else {
                        entryModelOf(0f)
                    }

                    Chart(
                        chart = columnChart(),
                        model = adherenceEntryModel,
                        startAxis = rememberStartAxis(),
                        bottomAxis = rememberBottomAxis(),
                        modifier = Modifier.fillMaxWidth().height(150.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("14d ago", fontSize = 10.sp, color = Color.Gray)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF00695C)))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Done", fontSize = 10.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.width(12.dp))
                            Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFFFFB300)))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Partial", fontSize = 10.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.width(12.dp))
                            Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(Color.Red))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Missed", fontSize = 10.sp, color = Color.Gray)
                        }
                        Text("Today", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Exercise Adherence (Progress Bars)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Exercise Adherence", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    val allExercises = logs.flatMap { it.exercises ?: emptyList() }
                    val groupedExercises = allExercises.groupBy { it.name }
                    if (groupedExercises.isNotEmpty()) {
                        groupedExercises.forEach { (exName, exList) ->
                            val completedCount = exList.count { it.completed }
                            val totalCount = exList.size
                            val progress = if (totalCount == 0) 1.0f else completedCount.toFloat() / totalCount
                            val barColor = when {
                                progress >= 0.8f -> Color(0xFF00695C)
                                progress >= 0.5f -> Color(0xFFFFB300)
                                else -> Color(0xFFD32F2F)
                            }
                            ExerciseAdherenceItem(exName, progress, barColor)
                        }
                    } else {
                        ExerciseAdherenceItem("Jaw Opening", 0.0f, Color.LightGray)
                        ExerciseAdherenceItem("Side-to-Side", 0.0f, Color.LightGray)
                        ExerciseAdherenceItem("Pucker", 0.0f, Color.LightGray)
                        ExerciseAdherenceItem("Protrusion", 0.0f, Color.LightGray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Clinical Insight
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFF3E5F5),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp)) {
                    Icon(Icons.Default.Lightbulb, null, tint = Color(0xFF7B1FA2), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Clinical Insight", fontWeight = FontWeight.Bold, color = Color(0xFF4A148C))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Patient completed Exercise 1 (Jaw Opening) at 90% but only 45% for Exercise 5 (Chewing). Consider adjusting intensity or frequency for masticatory recovery.",
                            fontSize = 13.sp,
                            color = Color(0xFF4A148C),
                            lineHeight = 18.sp
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun TimeChip(label: String, isSelected: Boolean) {
    Surface(
        modifier = Modifier.padding(vertical = 4.dp),
        shape = RoundedCornerShape(100.dp),
        color = if (isSelected) Color(0xFFF3E5F5) else Color.White,
        border = BorderStroke(1.dp, if (isSelected) Color(0xFF7B1FA2) else Color.LightGray.copy(alpha = 0.5f))
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (isSelected) Color(0xFF7B1FA2) else Color.Gray
        )
    }
}

@Composable
fun ChartLegendItem(label: String, color: Color, isDashed: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.width(12.dp).height(2.dp).background(color)) // Simplified dashed line
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, fontSize = 10.sp, color = Color.Gray)
    }
}

@Composable
fun ExerciseAdherenceItem(name: String, percentage: Float, color: Color) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(name, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text("${(percentage * 100).toInt()}%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { percentage },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = Color.LightGray.copy(alpha = 0.2f)
        )
    }
}
