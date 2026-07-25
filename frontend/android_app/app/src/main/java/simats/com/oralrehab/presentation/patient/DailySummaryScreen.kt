package simats.com.oralrehab.presentation.patient

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import simats.com.oralrehab.utils.Resource
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DailySummaryScreen(
    viewModel: PatientViewModel = hiltViewModel(),
    role: String? = "patient",
    onViewFullPlanClick: () -> Unit = {},
    onGoToHomeClick: () -> Unit = {},
    onExercisesNavClick: () -> Unit = {},
    onProgressNavClick: () -> Unit = {},
    onProfileNavClick: () -> Unit = {}
) {
    val userState by viewModel.userState
    val latestLogState by viewModel.latestLogState

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") }, selected = true, onClick = onGoToHomeClick)
                NavigationBarItem(icon = { Icon(Icons.Default.FitnessCenter, null) }, label = { Text("Exercises") }, selected = false, onClick = onExercisesNavClick)
                NavigationBarItem(icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("Progress") }, selected = false, onClick = onProgressNavClick)
                NavigationBarItem(icon = { Icon(Icons.Default.Person, null) }, label = { Text("Profile") }, selected = false, onClick = onProfileNavClick)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FF))
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Success Icon
            Surface(
                modifier = Modifier.size(80.dp),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF00897B)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.CheckCircle, null, tint = Color.White, modifier = Modifier.size(40.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Day Complete!", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
            val dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy"))
            Text(dateStr, fontSize = 16.sp, color = Color(0xFF757575))

            Spacer(modifier = Modifier.height(32.dp))

            // Summary Stats Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val pain = (latestLogState as? Resource.Success)?.data?.painLevel ?: 0
                val day = (userState as? Resource.Success)?.data?.recoveryDay ?: 0
                SummaryCard("Exercises Done", "ALL", Icons.Default.CheckCircle, modifier = Modifier.weight(1f))
                SummaryCard("Pain Logged", "$pain/10", Icons.Default.SentimentDissatisfied, modifier = Modifier.weight(1f))
                SummaryCard("Recovery Day", "Day $day", Icons.Default.LocalFireDepartment, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Performance Header
            Text(
                "Today's Performance",
                modifier = Modifier.fillMaxWidth(),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF212121),
                textAlign = TextAlign.Start
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Multi-color Progress Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                Box(modifier = Modifier.weight(0.8f).fillMaxHeight().background(Color(0xFF00897B)), contentAlignment = Alignment.Center) {
                    Text("80% DONE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                }
                Box(modifier = Modifier.weight(0.1f).fillMaxHeight().background(Color(0xFFFFB300)))
                Box(modifier = Modifier.weight(0.1f).fillMaxHeight().background(Color(0xFFD0D7DE)))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                PerformanceLegend("Done", Color(0xFF00897B))
                PerformanceLegend("Partial", Color(0xFFFFB300))
                PerformanceLegend("Missed", Color(0xFFD0D7DE))
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Tomorrow's Plan Card
            Text(
                "Tomorrow's Plan",
                modifier = Modifier.fillMaxWidth(),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF212121),
                textAlign = TextAlign.Start
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val logData = (latestLogState as? Resource.Success)?.data
                    val user = (userState as? Resource.Success)?.data
                    val mode = user?.algorithmMode?.uppercase() ?: logData?.algorithmMode?.uppercase() ?: "STATIC"
                    
                    val reps: Int
                    val sets: Int
                    val intensity: String
                    
                    if (mode == "STATIC") {
                        reps = 10
                        sets = 2
                        intensity = "STATIC"
                    } else {
                        val tomorrowDay = (user?.recoveryDay ?: 0) + 1
                        intensity = "DYNAMIC"
                        when {
                            tomorrowDay <= 1 -> {
                                reps = 5
                                sets = 1
                            }
                            tomorrowDay == 2 -> {
                                reps = 6
                                sets = 1
                            }
                            tomorrowDay == 3 -> {
                                reps = 7
                                sets = 1
                            }
                            else -> {
                                reps = minOf(15, 8 + (tomorrowDay - 4))
                                sets = if (tomorrowDay >= 6) 2 else 1
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = Color(0xFFFFF8E1), shape = RoundedCornerShape(4.dp)) {
                            Text(intensity, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), color = Color(0xFFF57C00), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Text("$sets Sets • $reps Reps", fontSize = 14.sp, color = Color(0xFF212121))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFF9E9E9E), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("GENERATED BY $mode ALGORITHM", fontSize = 10.sp, color = Color(0xFF9E9E9E), fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFFE0F2F1).copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        val painVal = logData?.painLevel ?: 0
                        Text(
                            "Based on your pain score of $painVal, your next session plan has been optimized for your recovery progress.",
                            modifier = Modifier.padding(12.dp),
                            fontSize = 13.sp,
                            color = Color(0xFF00695C),
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedButton(
                onClick = onViewFullPlanClick,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFF00897B))
            ) {
                Text("View Full Plan", color = Color(0xFF00897B), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onGoToHomeClick,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B))
            ) {
                Text("Go to Home", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SummaryCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = Color(0xFF00897B), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(label, fontSize = 10.sp, color = Color(0xFF9E9E9E), textAlign = TextAlign.Center)
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
        }
    }
}

@Composable
fun PerformanceLegend(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, fontSize = 12.sp, color = Color(0xFF9E9E9E))
    }
}
