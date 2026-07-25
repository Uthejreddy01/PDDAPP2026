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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecoveryJourneyScreen(onBackClick: () -> Unit = {}) {
    var showDetails by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recovery Journey", color = Color(0xFF00695C), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF00695C))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Background content simulation for "Recovery Journey"
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF8F9FF))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "DAILY PROGRESS OVERVIEW",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.LightGray.copy(alpha = 0.5f),
                    modifier = Modifier.padding(top = 100.dp)
                )
            }

            // The Detail Overlay (Image 2 foreground)
            if (showDetails) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Black.copy(alpha = 0.3f)
                ) {
                    Box(contentAlignment = Alignment.BottomCenter) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.7f),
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

                                // Header
                                Row(
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Tuesday, April 8", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Surface(color = Color(0xFFE0F2F1), shape = RoundedCornerShape(4.dp)) {
                                        Text("Day 8", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = Color(0xFF00897B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(modifier = Modifier.padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StatusTag("COMPLETED", Color(0xFFE8F5E9), Color(0xFF4CAF50))
                                    StatusTag("DYNAMIC ALGORITHM", Color(0xFFE8EAF6), Color(0xFF3F51B5))
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                Text(
                                    "EXERCISE LIST",
                                    modifier = Modifier.padding(horizontal = 24.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Exercise List matching Image 2 icons
                                Column(modifier = Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    JourneyExerciseItem("Jaw Opening & Closing", "12/12 reps", isDone = true)
                                    JourneyExerciseItem("Tongue Press", "10/10 reps", isDone = true)
                                    JourneyExerciseItem("Lip Pucker", "8/10 reps", isDone = false, isPartial = true)
                                    JourneyExerciseItem("Mouth Opening", "0/8 reps", isDone = false)
                                }

                                Spacer(modifier = Modifier.height(32.dp))
                                
                                // Simple Bottom Bar inside sheet simulation
                                Row(
                                    modifier = Modifier.fillMaxWidth().height(64.dp).background(Color.White).border(0.5.dp, Color.LightGray.copy(alpha = 0.3f)),
                                    horizontalArrangement = Arrangement.SpaceAround,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    BottomNavItem("Today", Icons.Default.CalendarToday, true)
                                    BottomNavItem("Exercises", Icons.Default.FitnessCenter, false)
                                    BottomNavItem("Insights", Icons.Default.BarChart, false)
                                    BottomNavItem("Care", Icons.Default.MedicalServices, false)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JourneyExerciseItem(name: String, reps: String, isDone: Boolean, isPartial: Boolean = false) {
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
            Column {
                Text(name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(reps, fontSize = 13.sp, color = Color.Gray)
            }
            Icon(
                imageVector = when {
                    isDone -> Icons.Default.CheckCircle
                    isPartial -> Icons.Default.MoreHoriz
                    else -> Icons.Default.Cancel
                },
                contentDescription = null,
                tint = when {
                    isDone -> Color(0xFF00897B)
                    isPartial -> Color(0xFFF57C00)
                    else -> Color(0xFFD32F2F)
                }
            )
        }
    }
}

@Composable
fun BottomNavItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, isSelected: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = if (isSelected) Color(0xFF00897B) else Color.Gray, modifier = Modifier.size(24.dp))
        Text(label, fontSize = 10.sp, color = if (isSelected) Color(0xFF00897B) else Color.Gray)
    }
}
