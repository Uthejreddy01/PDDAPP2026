package simats.com.oralrehab.presentation.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import simats.com.oralrehab.ui.theme.*

import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurgeryDateScreen(
    viewModel: OnboardingViewModel,
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit
) {
    var calendar by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedDate by remember { mutableStateOf(Calendar.getInstance()) }
    var surgeryType by remember { mutableStateOf("Wisdom tooth removal") }
    var expanded by remember { mutableStateOf(false) }

    val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
    val backendDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    val surgeryOptions = listOf(
        "Wisdom tooth removal",
        "Dental implant surgery",
        "Corrective jaw surgery (Orthognathic)",
        "TMJ arthroscopy",
        "Cleft lip/palate repair",
        "Maxillofacial trauma repair"
    )

    // Calculate recovery day
    val today = Calendar.getInstance()
    val diffInMillis = today.timeInMillis - selectedDate.timeInMillis
    val recoveryDay = if (diffInMillis >= 0) (diffInMillis / (24 * 60 * 60 * 1000)).toInt() + 1 else 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Surgery Information",
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TealPrimary)
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.DarkGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BackgroundPrimary)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Segmented Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(4) { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(if (index < 2) TealDark else Color.LightGray.copy(alpha = 0.3f))
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Calendar Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = monthYearFormat.format(calendar.time),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Row {
                    IconButton(onClick = {
                        val newCal = calendar.clone() as Calendar
                        newCal.add(Calendar.MONTH, -1)
                        calendar = newCal
                    }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = GrayMuted)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = {
                        val newCal = calendar.clone() as Calendar
                        newCal.add(Calendar.MONTH, 1)
                        calendar = newCal
                    }) {
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = GrayMuted)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dynamic Calendar Grid
            DynamicCalendar(
                calendar = calendar,
                selectedDate = selectedDate,
                onDateSelected = { selectedDate = it }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = TealLight.copy(alpha = 0.3f)),
                border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarToday, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Surgery date: ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = dateFormat.format(selectedDate.time),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TealPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.StackedLineChart, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Recovery day: ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = recoveryDay.toString(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TealPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Surgery Type
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "SURGERY TYPE",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = GrayMuted
                )
                Spacer(modifier = Modifier.height(8.dp))
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = surgeryType,
                        onValueChange = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = RoundedCornerShape(8.dp),
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                            focusedBorderColor = TealPrimary
                        ),
                        readOnly = true
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        surgeryOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    surgeryType = option
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = GrayMuted,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Your exercise plan starts from Day 1 post-surgery.",
                    style = MaterialTheme.typography.bodySmall,
                    color = GrayMuted,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    viewModel.updateSurgeryDate(backendDateFormat.format(selectedDate.time))
                    onContinueClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TealDark)
            ) {
                Text("Continue", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            TextButton(
                onClick = onBackClick,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Text("Back", color = TealDark, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun DynamicCalendar(
    calendar: Calendar,
    selectedDate: Calendar,
    onDateSelected: (Calendar) -> Unit
) {
    val days = listOf("S", "M", "T", "W", "T", "F", "S")
    
    // Copy calendar to avoid modifying the original
    val cal = calendar.clone() as Calendar
    cal.set(Calendar.DAY_OF_MONTH, 1)
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1
    val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    
    // Previous month days to fill the first week
    val prevCal = cal.clone() as Calendar
    prevCal.add(Calendar.MONTH, -1)
    val prevMaxDays = prevCal.getActualMaximum(Calendar.DAY_OF_MONTH)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            days.forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall,
                    color = GrayMuted
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))

        // Grid of dates
        var dayCount = 1
        var nextMonthDayCount = 1
        
        for (i in 0 until 6) { // Max 6 weeks
            Row(modifier = Modifier.fillMaxWidth()) {
                for (j in 0 until 7) {
                    val currentDayIndex = i * 7 + j
                    
                    if (currentDayIndex < firstDayOfWeek) {
                        // Previous month days
                        val day = prevMaxDays - (firstDayOfWeek - currentDayIndex - 1)
                        CalendarDateCell(day.toString(), false, false, modifier = Modifier.weight(1f)) {}
                    } else if (dayCount <= maxDays) {
                        // Current month days
                        val isSelected = selectedDate.get(Calendar.DAY_OF_MONTH) == dayCount &&
                                selectedDate.get(Calendar.MONTH) == cal.get(Calendar.MONTH) &&
                                selectedDate.get(Calendar.YEAR) == cal.get(Calendar.YEAR)
                        
                        val dayToSelect = dayCount
                        CalendarDateCell(dayCount.toString(), true, isSelected, modifier = Modifier.weight(1f)) {
                            val newSelectedDate = cal.clone() as Calendar
                            newSelectedDate.set(Calendar.DAY_OF_MONTH, dayToSelect)
                            onDateSelected(newSelectedDate)
                        }
                        dayCount++
                    } else {
                        // Next month days
                        CalendarDateCell(nextMonthDayCount.toString(), false, false, modifier = Modifier.weight(1f)) {}
                        nextMonthDayCount++
                    }
                }
            }
            if (dayCount > maxDays) break
        }
    }
}

@Composable
fun CalendarDateCell(
    text: String,
    isCurrentMonth: Boolean,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(CircleShape)
            .background(if (isSelected) TealDark else Color.Transparent)
            .clickable(enabled = isCurrentMonth) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.White else if (!isCurrentMonth) Color.LightGray else TextPrimary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
