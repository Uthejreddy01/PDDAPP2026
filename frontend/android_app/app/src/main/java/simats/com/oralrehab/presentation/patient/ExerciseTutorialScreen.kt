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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseTutorialScreen() {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Jaw Opening & Closing", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Set 1 of 2", fontSize = 12.sp, color = Color(0xFF00897B))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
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
            // Video (Person exercising)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(Color(0xFF0F172A)),
                contentAlignment = Alignment.Center
            ) {
                // Exercise Man Illustration placeholder
                Icon(Icons.Default.Accessibility, null, modifier = Modifier.size(200.dp), tint = Color.White.copy(alpha = 0.2f))
                
                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.3f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.PlayArrow, null, tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }
            }

            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    "Slowly open your mouth as wide as comfortable. Hold for 5 seconds, then slowly close. Repeat with controlled movement.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF757575),
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TutorialStatChip("REPS: 12")
                    TutorialStatChip("HOLD: 5s")
                    TutorialStatChip("SETS: 2")
                }

                Spacer(modifier = Modifier.height(48.dp))

                // Timer
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    Canvas(modifier = Modifier.size(160.dp)) {
                        drawCircle(color = Color(0xFF00897B).copy(alpha = 0.1f), style = Stroke(width = 8.dp.toPx()))
                        drawArc(color = Color(0xFF00897B), startAngle = -90f, sweepAngle = 270f, useCenter = false, style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("5s", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                        Text("HOLD", fontSize = 14.sp, color = Color(0xFF9E9E9E))
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text("Rep 4 / 12", modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(48.dp))

                Button(
                    onClick = { },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B))
                ) {
                    Text("Complete Set", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFFFFA000))
                    ) {
                        Text("Partial", color = Color(0xFFFFA000))
                    }
                    TextButton(
                        onClick = { },
                        modifier = Modifier.weight(1f).height(56.dp)
                    ) {
                        Text("Skip Exercise", color = Color(0xFFD32F2F))
                    }
                }
            }
        }
    }
}

@Composable
fun RowScope.TutorialStatChip(text: String) {
    Surface(
        modifier = Modifier.weight(1f),
        color = Color(0xFFF1F4F9),
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(text, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00897B), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}
