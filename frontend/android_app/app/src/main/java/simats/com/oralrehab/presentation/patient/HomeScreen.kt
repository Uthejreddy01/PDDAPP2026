package simats.com.oralrehab.presentation.patient

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import simats.com.oralrehab.ui.theme.*
import simats.com.oralrehab.utils.DateUtils
import simats.com.oralrehab.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: PatientViewModel = hiltViewModel(),
    onExerciseClick: (String) -> Unit,
    onViewReportClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onChartsClick: () -> Unit,
    onMessagesClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    
    // Avoid delegated properties to allow smart casting
    val userState = viewModel.userState.value
    val exercisesState = viewModel.exercisesState.value
    val latestLogState = viewModel.latestLogState.value
    
    var painLevel by remember { mutableFloatStateOf(3f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(36.dp).clickable { onSettingsClick() }, 
                            shape = CircleShape, 
                            color = TealLight
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = TealDark, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("OralRehab", fontWeight = FontWeight.ExtraBold, color = TealPrimary, letterSpacing = (-0.5).sp)
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Outlined.Notifications, contentDescription = "Notifications", tint = TextSecondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundPrimary)
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") }, selected = true, onClick = {})
                NavigationBarItem(icon = { Icon(Icons.Default.CalendarMonth, null) }, label = { Text("Calendar") }, selected = false, onClick = onCalendarClick)
                NavigationBarItem(icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("Charts") }, selected = false, onClick = onChartsClick)
                NavigationBarItem(icon = { Icon(Icons.Default.ChatBubbleOutline, null) }, label = { Text("Messages") }, selected = false, onClick = onMessagesClick)
                NavigationBarItem(icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Settings") }, selected = false, onClick = onSettingsClick)
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(BackgroundPrimary)) {
            if (userState is Resource.Loading || exercisesState is Resource.Loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter), color = TealPrimary)
            }

            if (userState is Resource.Error) {
                ErrorView(userState.message ?: "Connection error", onRetry = { viewModel.loadData() })
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Premium Greeting Card with Gradient
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Brush.linearGradient(listOf(TealGradientStart, TealGradientEnd)))
                                .padding(24.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    val name = if (userState is Resource.Success) userState.data?.name ?: "Patient" else "..."
                                    val day = if (userState is Resource.Success) userState.data?.recoveryDay ?: 0 else 0
                                    Text("Good morning,", color = Color.White.copy(alpha = 0.9f), fontSize = 16.sp)
                                    Text(name, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        color = Color.White.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(100.dp)
                                    ) {
                                        Text(
                                            "DAY $day OF RECOVERY", 
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                            color = Color.White, 
                                            fontWeight = FontWeight.Bold, 
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.LocalFireDepartment, null, tint = Color.White, modifier = Modifier.size(32.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Doctor's Message Card
                    val doctor = (viewModel.doctorState.value as? Resource.Success)?.data
                    val latestMessage = (viewModel.doctorMessageState.value as? Resource.Success)?.data

                    if (doctor != null) {
                        Text("From your Physician", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, BorderColor)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(color = BlueLight, shape = RoundedCornerShape(8.dp)) {
                                        Icon(Icons.Default.AssignmentInd, null, tint = BluePrimary, modifier = Modifier.padding(8.dp))
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(doctor.name, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text("Clinical Specialist", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    latestMessage?.content ?: "Your clinical team is monitoring your progress. Keep following your daily routine for optimal recovery.",
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Exercises Header
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        val count = if (exercisesState is Resource.Success) exercisesState.data?.size ?: 0 else 0
                        Text("Today's Exercises", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                        Text("$count TASKS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TealPrimary)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Exercise List Items
                    when (exercisesState) {
                        is Resource.Loading -> {
                            Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = TealPrimary)
                            }
                        }
                        is Resource.Error -> {
                            Text("Error loading exercises", color = RedDanger, modifier = Modifier.padding(16.dp))
                        }
                        is Resource.Success -> {
                            val user = (userState as? Resource.Success)?.data
                            val day = user?.recoveryDay ?: 0
                            val exercises = exercisesState.data ?: emptyList()
                            val log = (latestLogState as? Resource.Success)?.data
                            val isTodayLog = log != null && log.date == DateUtils.getTodayString()

                            if (day == 0) {
                                // Rest Day View
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = BlueLight.copy(alpha = 0.5f)),
                                    border = BorderStroke(1.dp, BluePrimary.copy(alpha = 0.2f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(Icons.Default.SelfImprovement, null, tint = BluePrimary, modifier = Modifier.size(48.dp))
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text("Rest & Recovery Day", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = BluePrimary)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            "Today is your surgery day. Focus on resting and managing pain. Your active exercise plan will begin on Day 1.",
                                            textAlign = TextAlign.Center,
                                            fontSize = 14.sp,
                                            color = TextSecondary,
                                            lineHeight = 20.sp
                                        )
                                    }
                                }
                            } else if (exercises.isEmpty()) {
                                // Empty State View
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Default.Inbox, null, tint = GrayMuted, modifier = Modifier.size(48.dp))
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text("No exercises assigned yet", color = TextSecondary, fontWeight = FontWeight.Medium)
                                    Text("Check back later or contact your doctor.", fontSize = 12.sp, color = TextTertiary)
                                }
                            } else {
                                exercises.forEach { exercise ->
                                    val mode = user?.algorithmMode?.lowercase() ?: "static"
                                    val reps: Int
                                    val hold: Int
                                    val sets: Int
                                    val intensity: String
                                    
                                    if (mode == "static") {
                                        reps = 10
                                        hold = 5
                                        sets = 2
                                        intensity = "static"
                                    } else {
                                        val recoveryDay = user?.recoveryDay ?: 1
                                        intensity = "dynamic"
                                        when {
                                            recoveryDay <= 1 -> {
                                                reps = 5
                                                hold = 3
                                                sets = 1
                                            }
                                            recoveryDay == 2 -> {
                                                reps = 6
                                                hold = 3
                                                sets = 1
                                            }
                                            recoveryDay == 3 -> {
                                                reps = 7
                                                hold = 4
                                                sets = 1
                                            }
                                            else -> {
                                                reps = minOf(15, 8 + (recoveryDay - 4))
                                                hold = minOf(8, 4 + (recoveryDay - 4) / 2)
                                                sets = if (recoveryDay >= 6) 2 else 1
                                            }
                                        }
                                    }

                                    val isExerciseCompleted = if (isTodayLog) {
                                        log!!.exercises.any { it.name == exercise.name && it.completed }
                                    } else {
                                        false
                                    }

                                    PremiumExerciseItem(
                                        name = exercise.name, 
                                        intensity = intensity.uppercase(), 
                                        detail = "$sets SETS • $reps REPS", 
                                        isDone = isExerciseCompleted 
                                    ) { 
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onExerciseClick(simats.com.oralrehab.navigation.Screen.ExerciseSession.createRoute("patient", exercise.name, reps, hold)) 
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Pain Log Card - Redesigned
                    Text("Daily Check-in", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = AmberLight.copy(alpha = 0.3f)),
                        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.2f))
                    ) {
                        val user = (userState as? Resource.Success)?.data
                        val day = user?.recoveryDay ?: 0
                        val exercises = (exercisesState as? Resource.Success)?.data ?: emptyList()
                        val log = (latestLogState as? Resource.Success)?.data
                        val isTodayLog = log != null && log.date == DateUtils.getTodayString()

                        val hasCompletedExercises = if (exercises.isNotEmpty() && day > 0) {
                            isTodayLog && exercises.all { ex ->
                                log!!.exercises.any { it.name == ex.name && it.completed }
                            }
                        } else {
                            true
                        }

                        Column(modifier = Modifier.padding(24.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(40.dp).clip(CircleShape).background(AmberWarning.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.SentimentDissatisfied, null, tint = AmberWarning)
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Text("Pain Level Today", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary)
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                            Slider(
                                value = painLevel,
                                onValueChange = { 
                                    if (hasCompletedExercises) {
                                        painLevel = it 
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                },
                                enabled = hasCompletedExercises,
                                valueRange = 0f..10f,
                                steps = 9,
                                colors = SliderDefaults.colors(
                                    thumbColor = if (hasCompletedExercises) AmberWarning else Color.Gray, 
                                    activeTrackColor = if (hasCompletedExercises) AmberWarning else Color.Gray,
                                    inactiveTrackColor = Color.Gray.copy(alpha = 0.1f)
                                )
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("NO PAIN", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextTertiary)
                                Text(painLevel.toInt().toString(), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = AmberWarning)
                                Text("SEVERE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextTertiary)
                            }
                            
                            if (!hasCompletedExercises) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFFFEBEE), shape = RoundedCornerShape(8.dp))
                                        .padding(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Color(0xFFC62828),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Please complete today's exercises first to submit your pain log.",
                                        color = Color(0xFFC62828),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = { 
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (userState is Resource.Success) {
                                        val currentExercises = if (isTodayLog) {
                                            log!!.exercises.map {
                                                simats.com.oralrehab.data.model.DailyLogRequest.ExerciseLogDto(
                                                    exerciseId = it.exerciseId,
                                                    name = it.name,
                                                    completed = it.completed
                                                )
                                            }
                                        } else emptyList()

                                        viewModel.submitDailyLog(
                                            userId = userState.data?.uid ?: "",
                                            date = DateUtils.getTodayString(),
                                            painLevel = painLevel.toInt(),
                                            feedback = "Self-checkin from home",
                                            exercises = currentExercises,
                                            status = if (currentExercises.count { it.completed } >= exercises.size && exercises.isNotEmpty()) "done" else "partial"
                                        )
                                    }
                                },
                                enabled = hasCompletedExercises,
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TealPrimary,
                                    disabledContainerColor = TealPrimary.copy(alpha = 0.5f)
                                )
                            ) {
                                Text("Submit Pain Log", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}

@Composable
fun PremiumExerciseItem(
    name: String, 
    intensity: String, 
    detail: String, 
    isDone: Boolean, 
    onToggleDone: () -> Unit = {},
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderColor.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (isDone) GreenLight else BlueLight
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = if (isDone) GreenSuccess else BluePrimary
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = if (isDone) TextTertiary else TextPrimary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = when(intensity) {
                            "HARD" -> RedLight
                            "MEDIUM" -> AmberLight
                            else -> GreenLight
                        },
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            intensity,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = when(intensity) {
                                "HARD" -> RedDanger
                                "MEDIUM" -> AmberWarning
                                else -> GreenSuccess
                            }
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(detail, style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                }
            }
            IconButton(
                onClick = onToggleDone,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.CheckBoxOutlineBlank,
                    contentDescription = "Toggle Complete",
                    tint = if (isDone) GreenSuccess else BorderColor
                )
            }
        }
    }
}

@Composable
fun ErrorView(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.CloudOff, null, tint = GrayMuted, modifier = Modifier.size(64.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text(message, color = TextSecondary, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
        ) {
            Text("Retry Connection")
        }
    }
}
