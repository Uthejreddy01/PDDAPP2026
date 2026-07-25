package simats.com.oralrehab.presentation.progress

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import simats.com.oralrehab.data.model.DailyLog
import simats.com.oralrehab.ui.theme.*
import simats.com.oralrehab.utils.Resource
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    role: String? = "patient",
    onBackClick: () -> Unit = {},
    onStartSessionClick: () -> Unit = {},
    onHomeNavClick: () -> Unit = {},
    onChartsNavClick: () -> Unit = {},
    onMessagesNavClick: () -> Unit = {},
    onSettingsNavClick: () -> Unit = {},
    viewModel: ProgressViewModel = hiltViewModel()
) {
    val currentCalendar by viewModel.currentCalendar
    val logsState by viewModel.logsState
    val userState by viewModel.userState
    val selectedLog by viewModel.selectedLog
    
    var showDetailsSheet by remember { mutableStateOf(false) }
    var selectedDateStr by remember { mutableStateOf("") }

    val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val dayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Progress Calendar", color = TealDark, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TealDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") }, selected = false, onClick = onHomeNavClick)
                NavigationBarItem(icon = { Icon(Icons.Default.CalendarMonth, null) }, label = { Text("Calendar") }, selected = true, onClick = {})
                NavigationBarItem(icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("Charts") }, selected = false, onClick = onChartsNavClick)
                NavigationBarItem(icon = { Icon(Icons.Default.ChatBubbleOutline, null) }, label = { Text("Messages") }, selected = false, onClick = onMessagesNavClick)
                NavigationBarItem(icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Settings") }, selected = false, onClick = onSettingsNavClick)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BackgroundPrimary)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Month Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.changeMonth(-1) }, modifier = Modifier.border(1.dp, Color.LightGray, RoundedCornerShape(4.dp)).size(32.dp)) {
                    Icon(Icons.Default.ChevronLeft, null)
                }
                Text(monthFormat.format(currentCalendar.time), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                IconButton(onClick = { viewModel.changeMonth(1) }, modifier = Modifier.border(1.dp, Color.LightGray, RoundedCornerShape(4.dp)).size(32.dp)) {
                    Icon(Icons.Default.ChevronRight, null)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Summary Card
            if (logsState is Resource.Success) {
                val logs = (logsState as Resource.Success).data ?: emptyList()
                val monthLogs = logs.filter { it.date.startsWith(SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(currentCalendar.time)) }
                val done = monthLogs.count { it.overallStatus == "COMPLETED" }
                val partial = monthLogs.count { it.overallStatus == "PARTIAL" }
                val missed = monthLogs.count { it.overallStatus == "MISSED" }
                val adherence = if (monthLogs.isNotEmpty()) (done * 100 / monthLogs.size) else 0

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = TealLight.copy(alpha = 0.3f)),
                    border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ShowChart, null, tint = TealPrimary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("MONTHLY RECOVERY SUMMARY", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = GrayMuted)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = buildAnnotatedString {
                                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = TealDark)) { append("This month: ") }
                                append("$done done, $partial partial, $missed missed — $adherence% adherence")
                            },
                            fontSize = 14.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { adherence / 100f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = TealPrimary,
                            trackColor = Color.LightGray.copy(alpha = 0.3f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Legend
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                CalendarLegendItem("COMPLETED", TealPrimary)
                CalendarLegendItem("PARTIAL", Color(0xFFC05A5A))
                CalendarLegendItem("MISSED", RedDanger)
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(16.dp))

            // Calendar Grid
            val logs = (logsState as? Resource.Success)?.data ?: emptyList()
            val surgeryDateStr = (userState as? Resource.Success)?.data?.surgeryDate
            
            DynamicCalendarGrid(
                currentCalendar = currentCalendar,
                logs = logs,
                surgeryDateStr = surgeryDateStr,
                onDateClick = { date ->
                    selectedDateStr = dayFormat.format(date.time)
                    viewModel.selectDate(selectedDateStr)
                    showDetailsSheet = true
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Daily Progress Details Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Surface(
                            modifier = Modifier.size(48.dp),
                            color = TealDark,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.EventNote, null, tint = Color.White)
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Daily Progress Details", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text(
                                "Select a date to view exercises completed and notes from your rehabilitation plan.",
                                fontSize = 13.sp,
                                color = TextSecondary,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    if (selectedLog != null) {
                        LogQuickView(selectedLog!!, onStartSessionClick)
                    } else {
                        Text("No log selected for details.", color = GrayMuted, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }

        if (showDetailsSheet) {
            DailyProgressSheet(
                log = selectedLog,
                dateStr = selectedDateStr,
                onDismiss = { showDetailsSheet = false }
            )
        }
    }
}

@Composable
fun LogQuickView(log: DailyLog, onStartSessionClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(log.date.uppercase(), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = GrayMuted)
                Text(log.overallStatus ?: "PENDING", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = TealPrimary)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("${log.exercises.size} exercises recorded", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onStartSessionClick,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TealDark)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Resume Session", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun CalendarLegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GrayMuted)
    }
}

@Composable
fun DynamicCalendarGrid(
    currentCalendar: Calendar,
    logs: List<DailyLog>,
    surgeryDateStr: String?,
    onDateClick: (Calendar) -> Unit
) {
    val daysOfWeek = listOf("S", "M", "T", "W", "T", "F", "S")
    
    val cal = currentCalendar.clone() as Calendar
    cal.set(Calendar.DAY_OF_MONTH, 1)
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1
    val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val today = sdf.format(Date())

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            daysOfWeek.forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = GrayMuted
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Box(modifier = Modifier.border(1.dp, Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(8.dp)).background(Color.White)) {
            Column {
                var dayCounter = 1
                for (row in 0..5) {
                    Row(modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        for (col in 0..6) {
                            val currentPos = row * 7 + col
                            val isDayInRange = currentPos >= firstDayOfWeek && dayCounter <= maxDays
                            
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .border(0.5.dp, Color.LightGray.copy(alpha = 0.1f))
                                    .let { 
                                        if (isDayInRange) {
                                            val cellCal = cal.clone() as Calendar
                                            cellCal.set(Calendar.DAY_OF_MONTH, dayCounter)
                                            val dateStr = sdf.format(cellCal.time)
                                            val log = logs.find { it.date == dateStr }
                                            
                                            it.clickable { onDateClick(cellCal) }
                                              .background(
                                                when (log?.overallStatus) {
                                                    "COMPLETED" -> TealPrimary.copy(alpha = 0.1f)
                                                    "PARTIAL" -> Color(0xFFC05A5A).copy(alpha = 0.1f)
                                                    "MISSED" -> RedDanger.copy(alpha = 0.1f)
                                                    else -> Color.Transparent
                                                }
                                              )
                                        } else it
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isDayInRange) {
                                    val cellCal = cal.clone() as Calendar
                                    cellCal.set(Calendar.DAY_OF_MONTH, dayCounter)
                                    val dateStr = sdf.format(cellCal.time)
                                    val isToday = dateStr == today
                                    val isSurgery = dateStr == surgeryDateStr
                                    val log = logs.find { it.date == dateStr }

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = dayCounter.toString(),
                                            color = when {
                                                isToday -> TealDark
                                                log?.overallStatus == "COMPLETED" -> TealDark
                                                log?.overallStatus == "PARTIAL" -> Color(0xFFC05A5A)
                                                log?.overallStatus == "MISSED" -> RedDanger
                                                else -> TextPrimary
                                            },
                                            fontWeight = if (isToday || log != null) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 14.sp
                                        )
                                        if (isSurgery) {
                                            Text("SURGERY", fontSize = 6.sp, fontWeight = FontWeight.Bold, color = TealDark)
                                        }
                                    }
                                    
                                    if (isToday) {
                                        Box(modifier = Modifier.size(32.dp).border(1.dp, TealDark, RoundedCornerShape(8.dp)))
                                    }
                                    dayCounter++
                                }
                            }
                        }
                    }
                    if (dayCounter > maxDays) break
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyProgressSheet(log: DailyLog?, dateStr: String, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(dateStr, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    if (log != null) {
                        Surface(color = TealPrimary, shape = RoundedCornerShape(4.dp)) {
                            Text("Log Recorded", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                
                if (log != null) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                        border = BorderStroke(1.dp, Color(0xFFFFA000).copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("PAIN", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFFFFA000))
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp)) { append("${log.painLevel}") }
                                    append("/10")
                                },
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (log != null) {
                Row(modifier = Modifier.padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusBadge(log.overallStatus ?: "RECORDED", TealPrimary)
                    if (log.algorithmMode != null) {
                        StatusBadge(log.algorithmMode.uppercase(), Color(0xFFD6E4FF), textColor = Color(0xFF2F80ED), icon = Icons.Default.AutoAwesome)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (!log.feedback.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier.padding(horizontal = 24.dp).fillMaxWidth(),
                        color = Color(0xFFF1F4F9),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(modifier = Modifier.padding(16.dp)) {
                            Icon(Icons.Default.FormatQuote, null, tint = Color.LightGray, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                log.feedback,
                                fontSize = 14.sp,
                                color = TextPrimary,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.padding(horizontal = 24.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Daily Exercises", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("${log.exercises.size} Tasks", style = MaterialTheme.typography.labelSmall, color = GrayMuted)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    log.exercises.forEach { exercise ->
                        ExerciseSummaryItem(exercise.name, if (exercise.completed) "Done" else "Pending", exercise.completed)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                    Text("No recovery logs found for this date.", color = GrayMuted, textAlign = TextAlign.Center)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun StatusBadge(text: String, bgColor: Color, textColor: Color = Color.White, icon: ImageVector? = null) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(100.dp),
        border = if (textColor != Color.White) BorderStroke(1.dp, textColor.copy(alpha = 0.2f)) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(icon, null, tint = textColor, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(text, color = textColor, fontWeight = FontWeight.Bold, fontSize = 10.sp)
        }
    }
}

@Composable
fun ExerciseSummaryItem(name: String, reps: String, isDone: Boolean, isPartial: Boolean = false) {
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
                    tint = if (isDone) TealPrimary else RedDanger,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(name, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
            Text(
                reps,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDone) TealPrimary else RedDanger
            )
        }
    }
}
