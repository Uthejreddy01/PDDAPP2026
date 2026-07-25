package simats.com.oralrehab.presentation.settings

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.ShowChart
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
fun HelpAboutScreen(
    role: String? = "patient",
    onBackClick: () -> Unit,
    onHomeNavClick: () -> Unit = {},
    onExercisesNavClick: () -> Unit = {},
    onVitalsNavClick: () -> Unit = {},
    // Doctor specific nav
    onDashboardNavClick: () -> Unit = {},
    onAlertsNavClick: () -> Unit = {},
    onStudyNavClick: () -> Unit = {},
    onProfileNavClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Help & About", fontWeight = FontWeight.Bold, color = Color(0xFF00695C)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF00695C))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                if (role == "doctor") {
                    NavigationBarItem(icon = { Icon(Icons.Default.GridView, null) }, label = { Text("Dashboard") }, selected = false, onClick = onDashboardNavClick)
                    NavigationBarItem(icon = { Icon(Icons.Default.People, null) }, label = { Text("Patients") }, selected = false, onClick = onHomeNavClick)
                    NavigationBarItem(icon = { Icon(Icons.Default.Notifications, null) }, label = { Text("Alerts") }, selected = false, onClick = onAlertsNavClick)
                    NavigationBarItem(icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("Study") }, selected = false, onClick = onStudyNavClick)
                    NavigationBarItem(icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Profile") }, selected = false, onClick = onProfileNavClick)
                } else {
                    NavigationBarItem(icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") }, selected = false, onClick = onHomeNavClick)
                    NavigationBarItem(icon = { Icon(Icons.Default.FitnessCenter, null) }, label = { Text("Exercises") }, selected = false, onClick = onExercisesNavClick)
                    NavigationBarItem(icon = { Icon(Icons.AutoMirrored.Filled.ShowChart, null) }, label = { Text("Vitals") }, selected = false, onClick = onVitalsNavClick)
                    NavigationBarItem(icon = { Icon(Icons.AutoMirrored.Filled.HelpOutline, null) }, label = { Text("Help") }, selected = true, onClick = {})
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FF))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(64.dp),
                        color = Color(0xFF00897B),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.MedicalServices, null, tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("OralRehab", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Text("Version v2.4.0", fontSize = 14.sp, color = Color.Gray)
                    Text("Build Date: May 2024", fontSize = 14.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Research Study Notice
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFFFF8E1),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFFFFE082).copy(alpha = 0.5f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Info, null, tint = Color(0xFFF57C00), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "This app is part of a comparative research study. Your anonymised data may be used for research purposes.",
                        fontSize = 14.sp,
                        color = Color(0xFF795548),
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "FREQUENTLY ASKED QUESTIONS",
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(12.dp))

            FAQItem("What is the difference between Static and Dynamic mode?")
            Spacer(modifier = Modifier.height(8.dp))
            FAQItem("Who can see my data?")
            Spacer(modifier = Modifier.height(8.dp))
            FAQItem("How is my pain score used?")
            Spacer(modifier = Modifier.height(8.dp))
            FAQItem("Can I change my exercise intensity?")
            Spacer(modifier = Modifier.height(8.dp))
            FAQItem("How do I contact my doctor?")

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "SUPPORT",
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)),
                onClick = { }
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MailOutline, null, tint = Color(0xFF00695C))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Contact Support", color = Color(0xFF00695C), fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = { }) {
                Text("Privacy Policy", color = Color.Gray)
            }
            TextButton(onClick = { }) {
                Text("Terms of Service", color = Color.Gray)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun FAQItem(question: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(question, modifier = Modifier.weight(1f), fontSize = 14.sp, color = Color.Black)
            Icon(Icons.Default.KeyboardArrowDown, null, tint = Color.Gray)
        }
    }
}
