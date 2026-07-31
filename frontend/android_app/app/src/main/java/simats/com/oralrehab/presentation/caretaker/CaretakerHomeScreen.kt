package simats.com.oralrehab.presentation.caretaker

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import simats.com.oralrehab.utils.Resource
import simats.com.oralrehab.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaretakerHomeScreen(
    onExerciseClick: (String) -> Unit,
    onCalendarClick: () -> Unit = {},
    onChartsClick: () -> Unit = {},
    onMessagesClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    viewModel: CaretakerViewModel = hiltViewModel()
) {
    val patientState by viewModel.linkedPatientState
    val exercisesState by viewModel.exercisesState
    val latestLogState by viewModel.latestLogState
    
    var painLevel by remember { mutableFloatStateOf(3f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(32.dp).clickable { onSettingsClick() }, 
                            shape = CircleShape, 
                            color = Color.LightGray
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("OralRehab", fontWeight = FontWeight.Bold, color = Color(0xFF00695C))
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Outlined.Notifications, contentDescription = "Notifications", tint = Color(0xFF00695C))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") }, selected = true, onClick = {})
                NavigationBarItem(icon = { Icon(Icons.Default.CalendarMonth, null) }, label = { Text("Calendar") }, selected = false, onClick = onCalendarClick)
                NavigationBarItem(icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("Charts") }, selected = false, onClick = onChartsClick)
                NavigationBarItem(icon = { Icon(Icons.Default.ChatBubbleOutline, null) }, label = { Text("Messages") }, selected = false, onClick = onMessagesClick)
                NavigationBarItem(icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Settings") }, selected = false, onClick = onSettingsClick)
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
            // Proxy Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFFFF8E1)
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SettingsAccessibility, null, tint = Color(0xFFBF360C), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    val patientName = if (patientState is Resource.Success) patientState.data?.name ?: "Unknown" else "..."
                    val patientAge = if (patientState is Resource.Success) patientState.data?.uid?.take(2) ?: "10" else "10" // Placeholder age logic
                    Text(
                        "Managing: $patientName — Proxy Mode Active",
                        color = Color(0xFFBF360C),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                // Greeting Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF00897B))
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Good morning,", color = Color.White, fontSize = 16.sp)
                            Text("Caretaker", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            val day = if (patientState is Resource.Success) patientState.data?.recoveryDay ?: 0 else 0
                            Text("Day $day of recovery", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocalFireDepartment, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("6 DAY STREAK", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Doctor Message Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8EAF6)),
                    border = BorderStroke(1.dp, Color(0xFFC5CAE9))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AssignmentInd, null, tint = Color(0xFF3F51B5), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Your physician has adjusted the plan.", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF303F9F))
                        }
                        Text("VIEW", color = Color(0xFF3F51B5), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    val name = if (patientState is Resource.Success) patientState.data?.name ?: "Patient" else "Patient"
                    Text("Today's Exercises for $name", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("ACTIVE", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TealPrimary)
                }

                Spacer(modifier = Modifier.height(12.dp))

                when (exercisesState) {
                    is Resource.Loading -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                    }
                    is Resource.Error -> {
                        Text("Error loading exercises", color = Color.Red)
                    }
                    is Resource.Success -> {
                        exercisesState.data?.forEach { exercise ->
                            val intensity = if (latestLogState is Resource.Success) {
                                latestLogState.data?.assignedIntensityLevel?.uppercase() ?: "EASY"
                            } else "EASY"
                            
                            val detail = if (latestLogState is Resource.Success) {
                                val reps = latestLogState.data?.assignedReps ?: 10
                                "$reps REPS"
                            } else "10 REPS"

                            val log = (latestLogState as? Resource.Success)?.data
                            val assignedReps = log?.assignedReps ?: 10
                            val assignedHold = log?.assignedHoldSec ?: 5

                            CaretakerExerciseItem(exercise.name, intensity, detail, false, Icons.Default.FitnessCenter) { 
                                onExerciseClick(simats.com.oralrehab.navigation.Screen.ExerciseSession.createRoute("caretaker", exercise.name, assignedReps, assignedHold)) 
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Pain Check-in
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1).copy(alpha = 0.6f)),
                    border = BorderStroke(1.dp, Color(0xFFFFE082).copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        val name = if (patientState is Resource.Success) patientState.data?.name ?: "the patient" else "the patient"
                        Text(
                            "How is $name feeling today?", 
                            fontWeight = FontWeight.Bold, 
                            fontSize = 15.sp, 
                            color = Color(0xFF795548)
                        )
                        Text(
                            "Log current pain level from 0 (None) to 10 (Severe)",
                            fontSize = 12.sp,
                            color = Color(0xFF795548).copy(alpha = 0.8f)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Slider(
                            value = painLevel,
                            onValueChange = { painLevel = it },
                            valueRange = 0f..10f,
                            steps = 9,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFBF360C),
                                activeTrackColor = Color(0xFFBF360C)
                            )
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            (0..10).forEach { i ->
                                Text(
                                    i.toString(), 
                                    fontSize = 12.sp, 
                                    fontWeight = if (painLevel.toInt() == i) FontWeight.Bold else FontWeight.Normal,
                                    color = if (painLevel.toInt() == i) Color(0xFFBF360C) else GrayMuted,
                                    textDecoration = if (painLevel.toInt() == i) androidx.compose.ui.text.style.TextDecoration.Underline else null
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Button(
                            onClick = { 
                                if (patientState is Resource.Success) {
                                    viewModel.submitPatientLog(patientState.data!!.uid, painLevel.toInt())
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBF360C))
                        ) {
                            Text("SUBMIT DAILY LOG", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun CaretakerExerciseItem(name: String, difficulty: String, reps: String, isDone: Boolean, icon: ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDone) Color(0xFFF1F8E9) else Color.White),
        border = BorderStroke(1.dp, if (isDone) Color(0xFFC5E1A5) else Color.LightGray.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(6.dp),
                color = if (isDone) Color(0xFF00897B) else Color(0xFFF1F4F9)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        icon, 
                        null, 
                        tint = if (isDone) Color.White else Color(0xFF78909C),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
                Text("$difficulty • $reps", fontSize = 12.sp, color = GrayMuted)
            }
            if (isDone) {
                Text("COMPLETED", color = Color(0xFF00897B), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            } else {
                Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray)
            }
        }
    }
}
