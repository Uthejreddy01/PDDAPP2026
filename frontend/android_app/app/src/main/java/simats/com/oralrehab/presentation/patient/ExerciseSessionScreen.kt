package simats.com.oralrehab.presentation.patient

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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import simats.com.oralrehab.ui.theme.*

import androidx.compose.ui.viewinterop.AndroidView
import android.net.Uri
import android.widget.VideoView
import android.widget.MediaController
import simats.com.oralrehab.R

data class ExerciseInfo(
    val videoRes: Int?,
    val description: String,
    val reps: Int,
    val holdTime: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseSessionScreen(
    exerciseName: String?,
    reps: Int = 10,
    holdTime: Int = 5,
    sets: Int = 2,
    onBackClick: () -> Unit,
    onCompleteClick: (String, Boolean) -> Unit
) {
    val exerciseData = when (exerciseName?.trim()) {
        "Jaw Stretch" -> ExerciseInfo(
            videoRes = R.raw.jaw_stretch,
            description = "Slowly open your mouth as wide as comfortable. Hold for 5 seconds, then slowly close. Repeat with controlled movement.",
            reps = 12,
            holdTime = 5
        )
        "Tongue Press" -> ExerciseInfo(
            videoRes = R.raw.tongue_press,
            description = "Press your tongue against the roof of your mouth firmly. Hold for 5 seconds, then relax. This strengthens the tongue muscles.",
            reps = 10,
            holdTime = 5
        )
        "Mouth Opening" -> ExerciseInfo(
            videoRes = R.raw.mouth_opening,
            description = "Open your mouth wide while keeping your lips relaxed. Hold the position and focus on the stretch in your jaw.",
            reps = 15,
            holdTime = 3
        )
        "Soft Tissue Massage" -> ExerciseInfo(
            videoRes = R.raw.tissue_massage,
            description = "Gently massage the soft tissues around your jaw and cheeks in circular motions to relieve tension.",
            reps = 1,
            holdTime = 60 // 60 seconds of massage
        )
        "Jaw Opening & Closing" -> ExerciseInfo(
            videoRes = R.raw.jaw_stretch,
            description = "Open and close your mouth slowly and smoothly, avoiding any jerky movements.",
            reps = 12,
            holdTime = 2
        )
        "Side-to-Side" -> ExerciseInfo(
            videoRes = R.raw.jaw_stretch,
            description = "Slowly move your lower jaw from side to side as far as comfortable. Hold for a second at each side.",
            reps = 10,
            holdTime = 2
        )
        "Lip Pucker" -> ExerciseInfo(
            videoRes = R.raw.mouth_opening,
            description = "Pucker your lips as if you are going to whistle. Hold for 5 seconds, then relax.",
            reps = 10,
            holdTime = 5
        )
        "Tongue Stretch" -> ExerciseInfo(
            videoRes = R.raw.tongue_press,
            description = "Stick your tongue out as far as possible towards your chin. Hold for 5 seconds, then relax.",
            reps = 10,
            holdTime = 5
        )
        else -> ExerciseInfo(
            videoRes = null,
            description = "Perform the exercise as instructed by your therapist. Maintain controlled movements.",
            reps = reps,
            holdTime = holdTime
        )
    }.let { info ->
        info.copy(
            reps = if (reps > 0) reps else info.reps,
            holdTime = if (holdTime > 0) holdTime else info.holdTime
        )
    }

    var currentSet by remember { mutableIntStateOf(1) }
    var currentRep by remember { mutableIntStateOf(1) }
    var timeLeft by remember { mutableIntStateOf(exerciseData.holdTime) }
    var isHolding by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(1f) }

    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning, currentSet, currentRep, timeLeft) {
        if (isRunning) {
            kotlinx.coroutines.delay(1000L)
            if (timeLeft > 1) {
                timeLeft--
                progress = timeLeft.toFloat() / exerciseData.holdTime
            } else {
                progress = 1f
                if (currentRep < exerciseData.reps) {
                    currentRep++
                    timeLeft = exerciseData.holdTime
                } else if (currentSet < sets) {
                    currentSet++
                    currentRep = 1
                    timeLeft = exerciseData.holdTime
                } else {
                    isRunning = false
                    onCompleteClick(exerciseName ?: "", true)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(exerciseName ?: "Exercise", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE0F2F1))
                        Text("SET $currentSet OF $sets", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00897B))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F172A))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.White)
                .verticalScroll(rememberScrollState())
        ) {
            // Video Player or Placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .background(Color(0xFF0F172A)),
                contentAlignment = Alignment.Center
            ) {
                if (exerciseData.videoRes != null) {
                    AndroidView(
                        factory = { context ->
                            VideoView(context).apply {
                                setVideoURI(Uri.parse("android.resource://${context.packageName}/${exerciseData.videoRes}"))
                                val mc = MediaController(context)
                                mc.setAnchorView(this)
                                setMediaController(mc)
                                setOnPreparedListener { it.isLooping = true }
                                start()
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Background Illustration Placeholder
                    Icon(
                        imageVector = Icons.Default.Face,
                        contentDescription = null,
                        modifier = Modifier.size(150.dp),
                        tint = Color.White.copy(alpha = 0.1f)
                    )

                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = CircleShape,
                        color = Color(0xFF00897B)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.PlayArrow, null, tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(24.dp)) {
                // Instructions
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
                ) {
                    Text(
                        exerciseData.description,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF757575),
                        lineHeight = 22.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Stats Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExerciseStatChip("REPS: ${exerciseData.reps}")
                    ExerciseStatChip("HOLD: ${exerciseData.holdTime}S")
                    ExerciseStatChip("SETS: $sets")
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(100.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFD32F2F).copy(alpha = 0.5f))
                    ) {
                        Row(modifier = Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, null, tint = Color(0xFFD32F2F), modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PAIN?", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(48.dp))

                // Circular Timer
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    Canvas(modifier = Modifier.size(180.dp)) {
                        drawCircle(
                            color = Color(0xFF00897B).copy(alpha = 0.1f),
                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = Color(0xFF00897B),
                            startAngle = -90f,
                            sweepAngle = progress * 360f,
                            useCenter = false,
                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${timeLeft}s", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                        Text(if (isHolding) "HOLDING" else "REST", fontSize = 14.sp, color = Color(0xFF9E9E9E), letterSpacing = 1.sp)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    "Rep $currentRep / ${exerciseData.reps}  •  Set $currentSet / $sets",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF212121)
                )

                Spacer(modifier = Modifier.height(48.dp))

                // Playback Control Buttons: START, PAUSE, STOP
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { isRunning = !isRunning },
                        modifier = Modifier.weight(2f).height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRunning) Color(0xFFF57C00) else Color(0xFF00897B)
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isRunning) "PAUSE" else if (currentRep > 1 || timeLeft < exerciseData.holdTime) "RESUME" else "START",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            isRunning = false
                            currentRep = 1
                            currentSet = 1
                            timeLeft = exerciseData.holdTime
                        },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFD32F2F).copy(alpha = 0.5f))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Stop, null, tint = Color(0xFFD32F2F))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("STOP", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onCompleteClick(exerciseName ?: "", true) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B).copy(alpha = 0.85f))
                ) {
                    Text("Tick & Complete Exercise", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(
                    onClick = { onCompleteClick(exerciseName ?: "", false) }, 
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Skip Exercise", color = Color.Gray, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun RowScope.ExerciseStatChip(text: String) {
    Surface(
        modifier = Modifier.weight(1f),
        shape = RoundedCornerShape(100.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFF00897B).copy(alpha = 0.5f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(vertical = 8.dp),
            textAlign = TextAlign.Center,
            color = Color(0xFF00897B),
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp
        )
    }
}
