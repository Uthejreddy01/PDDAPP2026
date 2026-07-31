package simats.com.oralrehab.presentation.messages

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import simats.com.oralrehab.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(
    role: String? = "patient",
    onBackClick: () -> Unit = {},
    onMessageClick: (String) -> Unit = {},
    onHomeNavClick: () -> Unit = {},
    onRehabNavClick: () -> Unit = {},
    onProfileNavClick: () -> Unit = {},
    // Doctor specific nav
    onDashboardNavClick: () -> Unit = {},
    onAlertsNavClick: () -> Unit = {},
    onStudyNavClick: () -> Unit = {},
    viewModel: MessagesViewModel = hiltViewModel()
) {
    val messagesState by viewModel.messagesState
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (role == "doctor") "Patient Messages" else "Messages", fontWeight = FontWeight.Bold, color = Color(0xFF00695C), fontSize = 18.sp) },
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
                    NavigationBarItem(icon = { Icon(Icons.Default.FitnessCenter, null) }, label = { Text("Rehab") }, selected = false, onClick = onRehabNavClick)
                    NavigationBarItem(icon = { Icon(Icons.Default.ChatBubble, null) }, label = { Text("Inbox") }, selected = true, onClick = {})
                    NavigationBarItem(icon = { Icon(Icons.Default.Person, null) }, label = { Text("Profile") }, selected = false, onClick = onProfileNavClick)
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
        ) {
            when (messagesState) {
                is Resource.Loading -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF00897B))
                    }
                }
                is Resource.Error -> {
                    Text("Error loading messages: ${messagesState.message}", modifier = Modifier.padding(16.dp), color = Color.Red)
                }
                is Resource.Success -> {
                    val messages = messagesState.data ?: emptyList()
                    val otherUser = (viewModel.otherUserState.value as? Resource.Success)?.data
                    val currentUser = (viewModel.currentUserState.value as? Resource.Success)?.data

                    val targetDoctorName = if (otherUser != null) {
                        if (otherUser.name.startsWith("Dr.", ignoreCase = true)) otherUser.name else "Dr. ${otherUser.name}"
                    } else "Clinical Specialist"

                    val displayTitle = if (role == "doctor") "Patient" else targetDoctorName
                    val displayInitials = if (role == "doctor") "PT" else displayTitle.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString("").uppercase()

                    if (messages.isEmpty()) {
                        InboxItem(
                            initials = displayInitials,
                            title = displayTitle,
                            time = "Today",
                            preview = if (role == "doctor") "Tap to open conversation with patient" else "Tap to message $targetDoctorName",
                            isUnread = false,
                            onClick = { 
                                val targetId = if (role == "doctor") currentUser?.uid ?: "" else (currentUser?.doctorId ?: otherUser?.uid ?: "")
                                if (targetId.isNotBlank()) onMessageClick(targetId)
                            }
                        )
                    } else {
                        messages.forEach { msg ->
                            InboxItem(
                                initials = displayInitials,
                                title = displayTitle,
                                time = msg.timestamp.take(10),
                                preview = msg.content,
                                isUnread = !msg.isRead,
                                onClick = { onMessageClick(if (role == "doctor") msg.senderId else (currentUser?.doctorId ?: msg.senderId)) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Guidance Notice
            Surface(
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Info, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "This inbox is for receiving clinical guidance. For urgent medical concerns, please contact your care facility directly.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Recovery Tip
            Card(
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8EAF6).copy(alpha = 0.8f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("RECOVERY TIP", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00897B))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Hydration & Healing", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Patients who maintain high hydration levels see faster tissue recovery post-op.",
                        fontSize = 13.sp,
                        color = Color.DarkGray,
                        lineHeight = 18.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun InboxItem(initials: String, title: String, time: String, preview: String, isUnread: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .border(0.5.dp, Color.LightGray.copy(alpha = 0.3f))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(12.dp),
            color = if (isUnread) Color(0xFF00897B) else Color(0xFFE0E0E0)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(initials, color = if (isUnread) Color.White else Color.Gray, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Normal, fontSize = 14.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(time, fontSize = 12.sp, color = if (isUnread) Color(0xFF00897B) else Color.Gray, fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Normal)
                    if (isUnread) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.size(8.dp).background(Color(0xFF00897B), CircleShape))
                    }
                }
            }
            Text(preview, fontSize = 13.sp, color = if (isUnread) Color.Black else Color.Gray, fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Normal, maxLines = 1)
        }
    }
}
