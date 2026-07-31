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
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.core.entry.entryModelOf
import androidx.hilt.navigation.compose.hiltViewModel
import simats.com.oralrehab.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyComparisonScreen(
    onBackClick: () -> Unit = {},
    onDashboardClick: () -> Unit = {},
    onPatientsClick: () -> Unit = {},
    onAlertsClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    viewModel: DoctorViewModel = hiltViewModel()
) {
    val studyStatsState by viewModel.studyStatsState

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Study Comparison", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF00695C)) },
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
                NavigationBarItem(icon = { Icon(Icons.Default.GridView, null) }, label = { Text("Dashboard") }, selected = false, onClick = onDashboardClick)
                NavigationBarItem(icon = { Icon(Icons.Default.People, null) }, label = { Text("Patients") }, selected = false, onClick = onPatientsClick)
                NavigationBarItem(icon = { Icon(Icons.Default.Notifications, null) }, label = { Text("Alerts") }, selected = false, onClick = onAlertsClick)
                NavigationBarItem(icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("Study") }, selected = true, onClick = {})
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
            when (studyStatsState) {
                is Resource.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }
                is Resource.Error -> {
                    Text("Error loading study stats", color = Color.Red)
                }
                is Resource.Success -> {
                    val stats = studyStatsState.data ?: emptyMap()
                    val staticGroup = stats["staticGroup"] as? Map<String, Any>
                    val dynamicGroup = stats["dynamicGroup"] as? Map<String, Any>
                    val insight = stats["insight"] as? String ?: ""

                    // Group Stats
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        staticGroup?.let {
                            StudyGroupCard(
                                title = it["name"] as String, 
                                nValue = "N=${(it["count"] as Number).toInt()}", 
                                adherence = it["adherence"] as String, 
                                pain = (it["avgPain"] as Number).toString(), 
                                tier = "${(it["recoveryDays"] as Number).toInt()}d", 
                                color = Color(0xFF3F51B5), 
                                modifier = Modifier.weight(1f)
                            )
                        }
                        dynamicGroup?.let {
                            StudyGroupCard(
                                title = it["name"] as String, 
                                nValue = "N=${(it["count"] as Number).toInt()}", 
                                adherence = it["adherence"] as String, 
                                pain = (it["avgPain"] as Number).toString(), 
                                tier = "${(it["recoveryDays"] as Number).toInt()}d", 
                                color = Color(0xFF00897B), 
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Insight Box
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFFE0F2F1).copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFF00897B).copy(alpha = 0.2f))
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFF00897B), modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                insight,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF004D40),
                                lineHeight = 18.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))

                    // Dynamic Pain Trend Chart
                    val trajectory = (stats["trajectory"] as? List<*>)?.filterIsInstance<Map<String, Any>>() ?: emptyList()
                    val dynamicScores = trajectory.mapNotNull { (it["dynamic"] as? Number)?.toFloat() }

                    val painModel = if (dynamicScores.isNotEmpty()) {
                        entryModelOf(*dynamicScores.toFloatArray().toTypedArray())
                    } else {
                        entryModelOf(7.5f, 6.2f, 5.0f, 3.8f, 2.0f)
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Avg. Pain Reduction Trajectory (Dynamic vs Static)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(24.dp))
                            Chart(
                                chart = lineChart(),
                                model = painModel,
                                startAxis = rememberStartAxis(),
                                bottomAxis = rememberBottomAxis(),
                                modifier = Modifier.fillMaxWidth().height(200.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Group Adherence Comparison Chart
                    val staticAdherenceVal = (staticGroup?.get("adherenceScore") as? Number)?.toFloat() ?: 75f
                    val dynamicAdherenceVal = (dynamicGroup?.get("adherenceScore") as? Number)?.toFloat() ?: 90f
                    val adherenceModel = entryModelOf(staticAdherenceVal, dynamicAdherenceVal)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Adherence Rate Comparison (% Static vs % Dynamic)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(24.dp))
                            Chart(
                                chart = columnChart(),
                                model = adherenceModel,
                                startAxis = rememberStartAxis(),
                                bottomAxis = rememberBottomAxis(),
                                modifier = Modifier.fillMaxWidth().height(180.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00695C))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Download, null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Export Study Data (CSV)", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun StudyGroupCard(title: String, nValue: String, adherence: String, pain: String, tier: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(6.dp).clip(androidx.compose.foundation.shape.CircleShape).background(color))
                Spacer(modifier = Modifier.width(6.dp))
                Text(title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(nValue, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            StudyStatRow("Adherence", adherence)
            StudyStatRow("Pain Red.", pain, textColor = color)
            StudyStatRow("Hard Tier", tier)
        }
    }
}

@Composable
fun StudyStatRow(label: String, value: String, textColor: Color = Color.Black) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 12.sp, color = Color.Gray)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor)
    }
}

@Composable
fun ChartPlaceholderCard(title: String, vararg labels: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(24.dp))
            val isLineChart = title.contains("Pain")
            val model = if (isLineChart) entryModelOf(8, 7, 6, 5, 4, 3) else entryModelOf(70, 85, 90, 95)
            
            Chart(
                chart = if (isLineChart) lineChart() else columnChart(),
                model = model,
                startAxis = rememberStartAxis(),
                bottomAxis = rememberBottomAxis(),
                modifier = Modifier.fillMaxWidth().height(200.dp)
            )
        }
    }
}
