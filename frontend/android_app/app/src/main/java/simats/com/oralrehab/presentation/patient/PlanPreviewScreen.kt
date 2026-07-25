package simats.com.oralrehab.presentation.patient

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanPreviewScreen(
    onBackClick: () -> Unit,
    onGotItClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Tomorrow's Plan", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                        Text("Tuesday, 15 April 2025", fontSize = 12.sp, color = Color(0xFF757575))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF00897B))
                    }
                },
                actions = {
                    Surface(color = Color(0xFFE0F2F1), shape = RoundedCornerShape(100.dp)) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFF00897B), modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("DYNAMIC ALGORITHM", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00897B))
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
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
                .padding(16.dp)
        ) {
            // Plan Reasoning Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFF00897B).copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.Assignment, null, tint = Color(0xFF00897B), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("PLAN REASONING", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00897B))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        ReasoningItem("Daily Score", "7.2", modifier = Modifier.weight(1f))
                        ReasoningItem("Pain Level", "3/10", modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        ReasoningItem("Completion", "85%", modifier = Modifier.weight(1f))
                        ReasoningItem("Trend", "Improving", isTrend = true, modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Conclusion: Hard intensity assigned",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00695C),
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Exercises List", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
            Spacer(modifier = Modifier.height(12.dp))

            // Exercise List
            PlanExerciseItem("Jaw Opening & Closing", "HARD", "8 MINS", "15 Reps", "5s Hold", "3 Sets")
            Spacer(modifier = Modifier.height(12.dp))
            PlanExerciseItem("Tongue Press", "HARD", "5 MINS", "12 Reps", "3s Hold", "2 Sets")
            Spacer(modifier = Modifier.height(12.dp))
            PlanExerciseItem("Lip Pucker", "MEDIUM", "4 MINS", "10 Reps", "5s Hold", "2 Sets")
            Spacer(modifier = Modifier.height(12.dp))
            PlanExerciseItem("Mouth Opening", "HARD", "10 MINS", "8 Reps", "10s Hold", "3 Sets")
            Spacer(modifier = Modifier.height(12.dp))
            PlanExerciseItem("Soft Tissue Massage", "EASY", "5 MINS", "1 Set", "5 Mins", "")

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total Estimated Session", color = Color(0xFF757575))
                Text("32 minutes", fontWeight = FontWeight.Bold, color = Color(0xFF00897B))
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "Your doctor can adjust this plan at any time.",
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                fontSize = 12.sp,
                color = Color(0xFF9E9E9E)
            )

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onGotItClick,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00695C))
            ) {
                Text("Got it", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun ReasoningItem(label: String, value: String, modifier: Modifier = Modifier, isTrend: Boolean = false) {
    Column(modifier = modifier) {
        Text(label, fontSize = 12.sp, color = Color(0xFF9E9E9E))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (isTrend) Color(0xFF00897B) else Color(0xFF212121))
            if (isTrend) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Filled.TrendingUp, null, tint = Color(0xFF00897B), modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun PlanExerciseItem(name: String, diff: String, time: String, rep: String, hold: String, sets: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(name, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = when(diff) {
                        "HARD" -> Color(0xFFD32F2F).copy(alpha = 0.1f)
                        "MEDIUM" -> Color(0xFF00897B).copy(alpha = 0.1f)
                        else -> Color(0xFF00C853).copy(alpha = 0.1f)
                    },
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(diff, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = when(diff) {
                        "HARD" -> Color(0xFFD32F2F)
                        "MEDIUM" -> Color(0xFF00897B)
                        else -> Color(0xFF00C853)
                    })
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, null, tint = Color(0xFF9E9E9E), modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(time, fontSize = 10.sp, color = Color(0xFF9E9E9E))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(rep, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                Text(hold, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                if (sets.isNotEmpty()) {
                    Text(sets, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                }
            }
        }
    }
}
