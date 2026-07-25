package simats.com.oralrehab.presentation.doctor

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import simats.com.oralrehab.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntensityOverrideScreen(
    patientId: String? = null,
    onBackClick: () -> Unit = {},
    viewModel: DoctorViewModel = hiltViewModel()
) {
    var reps by remember { mutableIntStateOf(10) }
    var sets by remember { mutableIntStateOf(2) }
    var holdTime by remember { mutableIntStateOf(5) }
    var selectedTier by remember { mutableStateOf("Hard") }
    var customIntensity by remember { mutableStateOf(false) }
    var overrideDays by remember { mutableIntStateOf(7) }
    
    // Avoid delegated properties to allow smart casting
    val overrideState = viewModel.overrideState.value
    val patientState = viewModel.selectedPatientState.value
    val logsState = viewModel.selectedPatientLogsState.value

    LaunchedEffect(patientId) {
        patientId?.let { viewModel.getPatientDetails(it) }
    }

    val patient = (patientState as? Resource.Success)?.data
    val latestLog = (logsState as? Resource.Success)?.data?.lastOrNull()

    // Sync initial values with current state
    LaunchedEffect(patient, latestLog) {
        reps = latestLog?.assignedReps ?: patient?.assignedReps ?: 10
        sets = latestLog?.assignedSets ?: patient?.assignedSets ?: 2
        holdTime = latestLog?.assignedHoldSec ?: patient?.assignedHoldSec ?: 5
        selectedTier = latestLog?.assignedIntensityLevel ?: patient?.algorithmMode ?: "Hard"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Override Exercise Plan", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF00695C)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF00695C))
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
            // Warning Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFFFF8E1)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Warning, null, tint = Color(0xFFF57C00), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "This will override the Dynamic algorithm assignment for the selected period.",
                        fontSize = 13.sp,
                        color = Color(0xFF795548),
                        lineHeight = 18.sp
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                // Patient Info
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFE8EAF6)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("AT", fontWeight = FontWeight.Bold, color = Color(0xFF3F51B5))
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(patient?.name ?: "Loading...", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("CURRENT TIER:", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Surface(color = Color(0xFFF1F1F1), shape = RoundedCornerShape(4.dp)) {
                                val currentTier = latestLog?.assignedIntensityLevel ?: patient?.algorithmMode ?: "Manual"
                                Text(currentTier, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text("Current Plan", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
                ) {
                    Column {
                        val currentReps = latestLog?.assignedReps ?: patient?.assignedReps ?: 10
                        val currentSets = latestLog?.assignedSets ?: patient?.assignedSets ?: 2
                        val currentHold = latestLog?.assignedHoldSec ?: patient?.assignedHoldSec ?: 5
                        val planDesc = "$currentReps reps • ${currentHold}s hold • $currentSets sets"
                        
                        PlanRow("Jaw Opening", planDesc)
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.2f))
                        PlanRow("Tongue Extension", planDesc)
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.2f))
                        PlanRow("Smile Wide", planDesc)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text("Adjust Intensity Parameters", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(12.dp))
                
                ParameterAdjuster("REPS", reps, onValueChange = { reps = it })
                Spacer(modifier = Modifier.height(12.dp))
                ParameterAdjuster("SETS", sets, onValueChange = { sets = it })
                Spacer(modifier = Modifier.height(12.dp))
                ParameterAdjuster("HOLD (SEC)", holdTime, onValueChange = { holdTime = it })

                Spacer(modifier = Modifier.height(24.dp))

                Text("New difficulty tier", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TierButton("Easy", selectedTier == "Easy", modifier = Modifier.weight(1f)) { selectedTier = "Easy" }
                    TierButton("Medium", selectedTier == "Medium", modifier = Modifier.weight(1f)) { selectedTier = "Medium" }
                    TierButton("Hard", selectedTier == "Hard", modifier = Modifier.weight(1f)) { selectedTier = "Hard" }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Custom per-exercise intensity", fontSize = 14.sp, color = Color.Gray)
                    Switch(checked = customIntensity, onCheckedChange = { customIntensity = it })
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Reason for override *", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color.LightGray)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Recovery faster than expected", fontSize = 14.sp)
                        Icon(Icons.Default.KeyboardArrowDown, null)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // New Plan Preview
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFFE0F2F1).copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFF00897B).copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Filled.EventNote, null, tint = Color(0xFF00897B), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("New Plan Preview", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00897B))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = buildAnnotatedString {
                                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) { append("Hard intensity") }
                                append(" for $overrideDays days.")
                            },
                            fontSize = 14.sp
                        )
                        Text(
                            "Protocol: 15 reps, 7s hold, 3 sets per exercise.",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { patientId?.let { viewModel.overrideIntensity(it, reps, sets, holdTime) } },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.Red),
                    enabled = overrideState !is Resource.Loading
                ) {
                    if (overrideState is Resource.Loading) {
                        CircularProgressIndicator(color = Color.Red, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Apply Override", color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
                
                if (overrideState is Resource.Success) {
                    Text("Override applied successfully!", color = Color(0xFF4CAF50), modifier = Modifier.padding(top = 8.dp))
                }
                
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun ParameterAdjuster(label: String, value: Int, onValueChange: (Int) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontWeight = FontWeight.Medium, color = Color.Gray, fontSize = 14.sp)
        OutlinedCard(
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, Color.LightGray)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (value > 1) onValueChange(value - 1) }) {
                    Icon(Icons.Default.Remove, null, tint = Color(0xFF00695C))
                }
                Text(value.toString(), fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                IconButton(onClick = { onValueChange(value + 1) }) {
                    Icon(Icons.Default.Add, null, tint = Color(0xFF00695C))
                }
            }
        }
    }
}

@Composable
fun PlanRow(name: String, desc: String) {
    Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(desc, fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
fun TierButton(label: String, isSelected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = if (isSelected) Color.White else Color(0xFFE8EAF6).copy(alpha = 0.5f),
        border = BorderStroke(1.dp, if (isSelected) Color.LightGray else Color.Transparent),
        onClick = onClick,
        shadowElevation = if (isSelected) 2.dp else 0.dp
    ) {
        Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            Text(label, fontSize = 14.sp, color = if (isSelected) Color.Black else Color.Gray)
        }
    }
}
