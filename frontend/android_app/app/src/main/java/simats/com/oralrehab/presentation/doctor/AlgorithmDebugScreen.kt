package simats.com.oralrehab.presentation.doctor

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.patrykandpatrick.vico.core.entry.entryModelOf

import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import simats.com.oralrehab.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlgorithmDebugScreen(
    patientId: String? = null,
    onBackClick: () -> Unit = {},
    onInsightsClick: () -> Unit = {},
    viewModel: DoctorViewModel = hiltViewModel()
) {
    LaunchedEffect(patientId) {
        patientId?.let { viewModel.getPatientDetails(it) }
    }
    val patientState = viewModel.selectedPatientState.value
    val patient = (patientState as? Resource.Success)?.data
    val patientName = patient?.name ?: patientId ?: "Patient Details"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Algorithm Decisions — $patientName", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF00695C))
                    }
                },
                actions = {
                    IconButton(onClick = onInsightsClick) {
                        Icon(Icons.Default.Insights, null, tint = Color(0xFF00695C))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FF))
                .verticalScroll(rememberScrollState())
        ) {
            // Header Status
            Surface(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                color = Color(0xFFE0F2F1).copy(alpha = 0.5f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFF00897B).copy(alpha = 0.2f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Campaign, null, tint = Color(0xFF00897B))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Dynamic Mode Active", fontWeight = FontWeight.Bold, color = Color(0xFF004D40))
                        Text("The system is adjusting difficulty based on real-time pain and compliance telemetry.", fontSize = 12.sp, color = Color(0xFF004D40))
                    }
                    Surface(color = Color(0xFF004D40), shape = RoundedCornerShape(4.dp)) {
                        Text("OPTIMIZED", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Date Selector (Horizontal)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("APR 10", "APR 11", "APR 12", "APR 13", "APR 14", "APR 15").forEach { date ->
                    val isSelected = date == "APR 14"
                    Surface(
                        modifier = Modifier.width(60.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) Color(0xFF00897B) else Color.White,
                        border = BorderStroke(1.dp, if (isSelected) Color(0xFF00897B) else Color.LightGray.copy(alpha = 0.5f)),
                        onClick = { }
                    ) {
                        Column(modifier = Modifier.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(date.split(" ")[0], fontSize = 10.sp, color = if (isSelected) Color.White else Color.Gray)
                            Text(date.split(" ")[1], fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else Color.Black)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Decision Logic Card
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Decision Logic: Apr 14", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Icon(Icons.Default.Terminal, null, tint = Color(0xFF673AB7), modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        DebugParam("Pain Score", "4/10", modifier = Modifier.weight(1f))
                        DebugParam("Completion", "75 %", modifier = Modifier.weight(1f))
                        DebugParam("Trend", "Stable", isTrend = true, modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Internal Score Calculation", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "(10-4)*0.4 + 7.5*0.4 + 5*0.2 = 6.4",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Decision Output", color = Color.Gray, fontSize = 12.sp)
                            Text("Medium Intensity Assigned", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, Color(0xFF4CAF50))) {
                            Text("6.4", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Assigned Plan
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Assigned Plan", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    AssignedPlanItem("Jaw Opening", "12 reps / 5s hold", true)
                    Spacer(modifier = Modifier.height(12.dp))
                    AssignedPlanItem("Pucker", "10 reps / 3s hold", true)
                    Spacer(modifier = Modifier.height(12.dp))
                    AssignedPlanItem("Tongue Stretch", "8 reps / 10s hold", false)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Decision History Table
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Decision History", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Viewing telemetric log v2.4", fontSize = 10.sp, color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Table Header
                    Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFF1F1F1)).padding(8.dp)) {
                        Text("Date", modifier = Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Inputs [P/C]", modifier = Modifier.weight(1.5f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Calculated Score", modifier = Modifier.weight(1.5f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Final Decision", modifier = Modifier.weight(1.5f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    
                    // Table Rows
                    HistoryRow("Apr 13", "Pain: 5 | Comp: 60%", "5.2", "LOW MEDIUM", Color(0xFFE8EAF6), Color(0xFF3F51B5))
                    HistoryRow("Apr 14", "Pain: 4 | Comp: 75%", "6.4", "MEDIUM", Color(0xFFE0F2F1), Color(0xFF00897B), isSelected = true)
                    HistoryRow("Apr 12", "Pain: 3 | Comp: 90%", "7.8", "HIGH", Color(0xFFE8F5E9), Color(0xFF4CAF50))
                    HistoryRow("Apr 11", "Pain: 8 | Comp: 40%", "3.9", "MAINTENANCE", Color(0xFFFFEBEE), Color(0xFFD32F2F))
                    HistoryRow("Apr 10", "Pain: 4 | Comp: 80%", "6.8", "MEDIUM", Color(0xFFE0F2F1), Color(0xFF00897B))
                    HistoryRow("Apr 09", "Pain: 5 | Comp: 70%", "5.4", "LOW MEDIUM", Color(0xFFE8EAF6), Color(0xFF3F51B5))
                    HistoryRow("Apr 08", "Pain: 6 | Comp: 55%", "4.2", "LOW", Color(0xFFF1F1F1), Color.Gray)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Trend Visualization Footer
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text("Score Trend History", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(12.dp))
                Chart(
                    chart = columnChart(),
                    model = entryModelOf(4.2, 5.4, 6.8, 3.9, 7.8, 6.4, 5.2),
                    startAxis = rememberStartAxis(),
                    bottomAxis = rememberBottomAxis(),
                    modifier = Modifier.fillMaxWidth().height(150.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun DebugParam(label: String, value: String, modifier: Modifier = Modifier, isTrend: Boolean = false) {
    Column(modifier = modifier) {
        Text(label, fontSize = 12.sp, color = Color.Gray)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            if (isTrend) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Default.Remove, null, tint = Color.Gray, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun AssignedPlanItem(name: String, desc: String, isDone: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            if (isDone) Icons.Default.CheckCircle else Icons.Default.Schedule, 
            null, 
            tint = if (isDone) Color(0xFF00897B) else Color.LightGray,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(desc, color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
fun HistoryRow(date: String, inputs: String, score: String, decision: String, bgColor: Color, textColor: Color, isSelected: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(date, modifier = Modifier.weight(1f), fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = if (isSelected) Color(0xFF00897B) else Color.Black)
        Text(inputs, modifier = Modifier.weight(1.5f), fontSize = 10.sp, color = Color.Gray)
        Text(score, modifier = Modifier.weight(1.5f), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color(0xFF00897B) else Color.Black)
        Surface(modifier = Modifier.weight(1.5f), color = bgColor, shape = RoundedCornerShape(4.dp)) {
            Text(decision, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = textColor)
        }
    }
}
