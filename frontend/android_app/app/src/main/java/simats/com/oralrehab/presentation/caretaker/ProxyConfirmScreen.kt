package simats.com.oralrehab.presentation.caretaker

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import simats.com.oralrehab.ui.theme.*

import androidx.hilt.navigation.compose.hiltViewModel
import simats.com.oralrehab.utils.Resource

@Composable
fun ProxyConfirmScreen(
    onBackClick: () -> Unit = {},
    onContinueClick: () -> Unit,
    viewModel: CaretakerViewModel = hiltViewModel()
) {
    val patientState by viewModel.linkedPatientState
    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                .background(Color.White)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            
            // Header Icon
            Surface(
                modifier = Modifier.size(80.dp),
                color = Color(0xFFE3F2FD),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.MedicalServices, 
                        contentDescription = null, 
                        tint = Color(0xFF1976D2),
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                "Caretaker Account Setup",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1C1E)
            )
            Text(
                "Finalizing your clinical connection",
                style = MaterialTheme.typography.bodyMedium,
                color = GrayMuted
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Linked Patient Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FF)),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("YOU ARE LINKED TO:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = TealPrimary)
                    Spacer(modifier = Modifier.height(16.dp))
                    when (patientState) {
                        is Resource.Loading -> {
                            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                        }
                        is Resource.Error -> {
                            Text(patientState.message ?: "Link Error", color = Color.Red, fontSize = 14.sp)
                        }
                        is Resource.Success -> {
                            val patient = patientState.data!!
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    modifier = Modifier.size(60.dp),
                                    color = Color(0xFFD6E4FF),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Person, null, tint = BluePrimary, modifier = Modifier.size(32.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(patient.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Row {
                                        Column {
                                            Text("Surgery Date:", fontSize = 12.sp, color = GrayMuted)
                                            Text("Recovery Day:", fontSize = 12.sp, color = GrayMuted)
                                        }
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Column {
                                            Text(patient.surgeryDate.ifEmpty { "N/A" }, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                            Text("Day ${patient.recoveryDay}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TealPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Info Items
            InfoItem(Icons.AutoMirrored.Filled.PlaylistAddCheck, "Log exercises on behalf of Leo Smith")
            Spacer(modifier = Modifier.height(16.dp))
            InfoItem(Icons.Default.SentimentSatisfiedAlt, "Report pain levels as observed")
            Spacer(modifier = Modifier.height(16.dp))
            InfoItem(Icons.Default.ChatBubbleOutline, "Receive messages from the doctor")
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Notice Box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFFFF8E1),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Info, null, tint = Color(0xFFE65100), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "All data you enter will be marked as caretaker-reported. Your doctor will see this distinction to ensure clinical accuracy.",
                        fontSize = 12.sp,
                        color = Color(0xFF5D4037),
                        lineHeight = 18.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = onContinueClick,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00695C))
            ) {
                Text("I Understand, Continue", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            
            TextButton(onClick = { }) {
                Text("Contact support", color = GrayMuted, fontSize = 14.sp)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun InfoItem(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier.size(40.dp),
            color = Color(0xFFF1F4F9),
            shape = RoundedCornerShape(8.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = TealPrimary, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(text, color = TextPrimary, fontSize = 15.sp)
    }
}
