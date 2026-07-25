package simats.com.oralrehab.presentation.progress

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.core.entry.entryModelOf
import androidx.hilt.navigation.compose.hiltViewModel
import simats.com.oralrehab.utils.Resource
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecoveryTrackerScreen(
    role: String? = "patient",
    onBackClick: () -> Unit = {},
    onHomeNavClick: () -> Unit = {},
    onCalendarNavClick: () -> Unit = {},
    onMessagesNavClick: () -> Unit = {},
    onSettingsNavClick: () -> Unit = {},
    viewModel: ProgressViewModel = hiltViewModel()
) {
    val logsState by viewModel.logsState
    val selectedLog by viewModel.selectedLog
    val userState by viewModel.userState
    
    var showDetails by remember { mutableStateOf(false) }
    
    // Auto-show details if a log is selected
    LaunchedEffect(selectedLog) {
        if (selectedLog != null) showDetails = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recovery Tracker", color = Color(0xFF00695C), fontWeight = FontWeight.Bold) },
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
                NavigationBarItem(icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") }, selected = false, onClick = onHomeNavClick)
                NavigationBarItem(icon = { Icon(Icons.Default.CalendarMonth, null) }, label = { Text("Calendar") }, selected = false, onClick = onCalendarNavClick)
                NavigationBarItem(icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("Charts") }, selected = true, onClick = {})
                NavigationBarItem(icon = { Icon(Icons.Default.ChatBubbleOutline, null) }, label = { Text("Messages") }, selected = false, onClick = onMessagesNavClick)
                NavigationBarItem(icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Settings") }, selected = false, onClick = onSettingsNavClick)
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Background content (Charts)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF8F9FF))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val logs = (logsState as? Resource.Success)?.data ?: emptyList()
                // Pain History Chart
                Card(
                    modifier = Modifier.fillMaxWidth().height(280.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timeline, null, tint = Color(0xFF00695C), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("PAIN LEVEL TREND", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        val painPoints = logs.map { it.painLevel.toFloat() }
                        
                        if (painPoints.isNotEmpty()) {
                            Chart(
                                chart = lineChart(
                                    lines = listOf(
                                        com.patrykandpatrick.vico.core.chart.line.LineChart.LineSpec(
                                            lineColor = android.graphics.Color.parseColor("#00897B"),
                                            lineThicknessDp = 2f
                                        )
                                    )
                                ),
                                model = entryModelOf(*painPoints.toTypedArray()),
                                startAxis = rememberStartAxis(),
                                bottomAxis = rememberBottomAxis(),
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("Not enough data for chart", color = Color.LightGray)
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Summary Stats
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    RecoveryStatCard("Avg Pain", if (logs.isNotEmpty()) "%.1f".format(logs.map { it.painLevel }.average()) else "N/A", Icons.Default.Warning, Color(0xFFF57C00), Modifier.weight(1f))
                    RecoveryStatCard("Sessions", "${logs.size}", Icons.Default.TaskAlt, Color(0xFF00897B), Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = { showDetails = true },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00695C))
                ) {
                    Text("View Detailed Daily Logs", fontWeight = FontWeight.Bold)
                }
            }

            // The Detail Overlay
            if (showDetails && selectedLog != null) {
                val log = selectedLog!!
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Black.copy(alpha = 0.4f)
                ) {
                    Box(contentAlignment = Alignment.BottomCenter) {
                        // Clickable background to dismiss
                        Box(modifier = Modifier.fillMaxSize().clickable { showDetails = false })
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.85f)
                                .clickable(enabled = false) {}, // Prevent clicks through to background
                            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                // Drag Handle
                                Box(
                                    modifier = Modifier
                                        .padding(vertical = 12.dp)
                                        .width(40.dp)
                                        .height(4.dp)
                                        .background(Color.LightGray, RoundedCornerShape(2.dp))
                                        .align(Alignment.CenterHorizontally)
                                )

                                // Header Row
                                Row(
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(log.date, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            StatusTag(log.overallStatus ?: "RECORDED", Color(0xFFE8F5E9), Color(0xFF4CAF50))
                                            if (log.algorithmMode != null) {
                                                StatusTag(log.algorithmMode.uppercase(), Color(0xFFE8EAF6), Color(0xFF3F51B5))
                                            }
                                        }
                                    }
                                    
                                    // Pain Badge
                                    Card(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                                        border = BorderStroke(1.dp, Color(0xFFFFE082).copy(alpha = 0.5f))
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("PAIN", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFFF57C00))
                                            Text(
                                                text = buildAnnotatedString {
                                                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp)) { append("${log.painLevel}") }
                                                    append("/10")
                                                },
                                                color = Color.Black
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                // User Note
                                if (!log.feedback.isNullOrBlank()) {
                                    Surface(
                                        modifier = Modifier.padding(horizontal = 24.dp).fillMaxWidth(),
                                        color = Color(0xFFF1F4F9),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(modifier = Modifier.padding(16.dp)) {
                                            Icon(Icons.Default.FormatQuote, null, tint = Color.LightGray, modifier = Modifier.size(24.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                log.feedback,
                                                fontSize = 15.sp,
                                                color = Color.DarkGray,
                                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                Row(
                                    modifier = Modifier.padding(horizontal = 24.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Text("Recorded Exercises", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                                    Text("${log.exercises.size} Tasks", fontSize = 12.sp, color = Color.Gray)
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Exercise List
                                Column(modifier = Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    log.exercises.forEach { exercise ->
                                        ProgressExerciseItem(
                                            name = exercise.name, 
                                            status = if (exercise.completed) "Done" else "Pending", 
                                            isDone = exercise.completed
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(32.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecoveryStatCard(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Text(label, fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@Composable
fun StatusTag(text: String, bgColor: Color, textColor: Color) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

@Composable
fun ProgressExerciseItem(name: String, status: String, isDone: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.Cancel,
                    contentDescription = null,
                    tint = if (isDone) Color(0xFF00897B) else Color(0xFFD32F2F),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = if (isDone) Color.Black else Color.Gray)
            }
            Text(
                status,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDone) Color(0xFF00897B) else Color(0xFFD32F2F)
            )
        }
    }
}
