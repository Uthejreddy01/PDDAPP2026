package simats.com.oralrehab.presentation.patient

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
import androidx.hilt.navigation.compose.hiltViewModel
import simats.com.oralrehab.data.model.DailyLogRequest
import simats.com.oralrehab.utils.Resource
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostExerciseLogScreen(
    exerciseName: String? = null,
    completed: Boolean = false,
    viewModel: PatientViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onSubmitClick: () -> Unit
) {
    val userState by viewModel.userState
    val submitState by viewModel.submitLogState
    val exercisesState by viewModel.exercisesState
    
    var painLevel by remember { mutableFloatStateOf(3f) }
    var notes by remember { mutableStateOf("") }

    // Navigate back or to summary on success
    LaunchedEffect(submitState) {
        if (submitState is Resource.Success) {
            onSubmitClick()
            viewModel.resetSubmitState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Log Session", color = Color(0xFF00695C), fontWeight = FontWeight.Bold) },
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
                .padding(24.dp)
        ) {
            Text(
                "How was your exercise session?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF212121)
            )
            
            Spacer(modifier = Modifier.height(24.dp))

            // Pain Level Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SentimentDissatisfied, null, tint = Color(0xFFFFA000))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Pain Level", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Slider(
                        value = painLevel,
                        onValueChange = { painLevel = it },
                        valueRange = 0f..10f,
                        steps = 9,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFF009688), activeTrackColor = Color(0xFF009688))
                    )
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("No Pain", fontSize = 12.sp, color = Color(0xFF9E9E9E))
                        Text(painLevel.toInt().toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF009688))
                        Text("Severe", fontSize = 12.sp, color = Color(0xFF9E9E9E))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Mouth Opening ROM Section
            var romMm by remember { mutableFloatStateOf(35f) }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Straighten, null, tint = Color(0xFF0288D1))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Maximum Mouth Opening (ROM)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Slider(
                        value = romMm,
                        onValueChange = { romMm = it },
                        valueRange = 10f..60f,
                        steps = 50,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFF0288D1), activeTrackColor = Color(0xFF0288D1))
                    )
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("10mm (Severe)", fontSize = 11.sp, color = Color(0xFF9E9E9E))
                        Text("${romMm.toInt()} mm", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0288D1))
                        Text("60mm (Full)", fontSize = 11.sp, color = Color(0xFF9E9E9E))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Notes Section
            Text("Additional Notes", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF212121))
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                modifier = Modifier.fillMaxWidth().height(150.dp),
                placeholder = { Text("How do you feel? (e.g., stiff, better than yesterday)") },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF009688),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { 
                    if (userState is Resource.Success) {
                        val user = userState.data!!
                        
                        // Fetch existing exercises from today's log, if any
                        val existingExercises = (viewModel.latestLogState.value as? Resource.Success)?.data?.let { log ->
                            if (log.date == simats.com.oralrehab.utils.DateUtils.getTodayString()) {
                                log.exercises.map {
                                    DailyLogRequest.ExerciseLogDto(
                                        exerciseId = it.exerciseId,
                                        name = it.name,
                                        completed = it.completed
                                    )
                                }
                            } else null
                        } ?: emptyList()

                        // Merge current exercise
                        val updatedExercises = if (exerciseName != null) {
                            val newDto = DailyLogRequest.ExerciseLogDto(
                                exerciseId = null,
                                name = exerciseName,
                                completed = completed
                            )
                            existingExercises.filter { it.name != exerciseName } + newDto
                        } else {
                            existingExercises
                        }

                        // Calculate overallStatus
                        val totalExercisesCount = (exercisesState as? Resource.Success)?.data?.size ?: 0
                        val completedCount = updatedExercises.count { it.completed }
                        val status = if (completedCount >= totalExercisesCount && totalExercisesCount > 0) "done" else "partial"

                        viewModel.submitDailyLog(
                            userId = user.uid,
                            date = simats.com.oralrehab.utils.DateUtils.getTodayString(),
                            painLevel = painLevel.toInt(),
                            romMm = romMm.toInt(),
                            feedback = notes,
                            exercises = updatedExercises,
                            status = status
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = submitState !is Resource.Loading,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00695C))
            ) {
                if (submitState is Resource.Loading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Submit Log", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
            
            if (submitState is Resource.Error) {
                Text(
                    text = (submitState as Resource.Error).message ?: "Error",
                    color = Color.Red,
                    modifier = Modifier.padding(top = 8.dp).align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}
