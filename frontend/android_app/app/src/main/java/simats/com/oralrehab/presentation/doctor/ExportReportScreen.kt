package simats.com.oralrehab.presentation.doctor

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
import simats.com.oralrehab.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportReportScreen(
    patientId: String? = null,
    onBackClick: () -> Unit = {},
    onDashboardClick: () -> Unit = {},
    onPatientsClick: () -> Unit = {},
    onAlertsClick: () -> Unit = {},
    onStudyClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    viewModel: DoctorViewModel = hiltViewModel()
) {
    var selectedReportType by remember { mutableStateOf("Progress Summary") }
    var exportFormat by remember { mutableStateOf("PDF") }
    val exportState by viewModel.exportState

    LaunchedEffect(patientId) {
        patientId?.let { viewModel.getPatientDetails(it) }
    }
    val patientState = viewModel.selectedPatientState.value
    val patient = (patientState as? Resource.Success)?.data
    val patientName = patient?.name ?: patientId ?: "Patient Details"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Export Report — $patientName", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.AccountCircle, null, tint = Color(0xFF00695C))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(icon = { Icon(Icons.Default.GridView, null) }, label = { Text("Dashboard") }, selected = false, onClick = onDashboardClick)
                NavigationBarItem(icon = { Icon(Icons.Default.People, null) }, label = { Text("Patients") }, selected = false, onClick = onPatientsClick)
                NavigationBarItem(icon = { Icon(Icons.Default.Notifications, null) }, label = { Text("Alerts") }, selected = false, onClick = onAlertsClick)
                NavigationBarItem(icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("Study") }, selected = false, onClick = onStudyClick)
                NavigationBarItem(icon = { Icon(Icons.Default.Person, null) }, label = { Text("Profile") }, selected = false, onClick = onSettingsClick)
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
            Column(modifier = Modifier.padding(16.dp)) {
                Text("SELECT REPORT TYPE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(12.dp))
                
                ReportTypeItem("Progress Summary Report", selectedReportType == "Progress Summary") { selectedReportType = "Progress Summary" }
                Spacer(modifier = Modifier.height(8.dp))
                ReportTypeItem("Full Session Log", selectedReportType == "Full Log") { selectedReportType = "Full Log" }
                Spacer(modifier = Modifier.height(8.dp))
                ReportTypeItem("Algorithm Comparison Export", selectedReportType == "Comparison") { selectedReportType = "Comparison" }

                Spacer(modifier = Modifier.height(24.dp))

                Text("DATE RANGE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DatePickerButton("01 Apr 2024", "START DATE", modifier = Modifier.weight(1f))
                    DatePickerButton("15 Apr 2024", "END DATE", modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text("EXPORT FORMAT", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FormatButton("PDF", exportFormat == "PDF", modifier = Modifier.weight(1f)) { exportFormat = "PDF" }
                    FormatButton("CSV", exportFormat == "CSV", modifier = Modifier.weight(1f)) { exportFormat = "CSV" }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text("REPORT SECTIONS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
                ) {
                    Column {
                        SectionToggle("Pain Data", true)
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.2f))
                        SectionToggle("Exercise Completion", true)
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.2f))
                        SectionToggle("Doctor Notes", true)
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.2f))
                        SectionToggle("Algorithm Inputs", true)
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.2f))
                        SectionToggle("Caretaker-reported flag", true)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = { patientId?.let { viewModel.exportReport(it) } },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00695C)),
                    enabled = exportState !is Resource.Loading
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (exportState is Resource.Loading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Icon(Icons.Default.Download, null)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Generate Report", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
                
                if (exportState is Resource.Success) {
                    Text("Report generated successfully!", color = Color(0xFF4CAF50), modifier = Modifier.padding(top = 8.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text("RECENT EXPORTS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(12.dp))
                RecentExportItem("Summary_Apr_14.pdf", "Generated 14 Apr, 10:24 AM", Color(0xFFFFEBEE), Color(0xFFD32F2F))
                Spacer(modifier = Modifier.height(8.dp))
                RecentExportItem("Log_Apr_07.csv", "Generated 07 Apr, 03:15 PM", Color(0xFFE8F5E9), Color(0xFF00695C))
                Spacer(modifier = Modifier.height(8.dp))
                RecentExportItem("Summary_Apr_01.pdf", "Generated 01 Apr, 09:00 AM", Color(0xFFFFEBEE), Color(0xFFD32F2F))
                
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun ReportTypeItem(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = Color.White,
        border = BorderStroke(1.dp, if (isSelected) Color(0xFF673AB7) else Color.LightGray.copy(alpha = 0.5f)),
        onClick = onClick
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = isSelected, onClick = onClick, colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF673AB7)))
            Spacer(modifier = Modifier.width(12.dp))
            Text(label, fontSize = 14.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
        }
    }
}

@Composable
fun DatePickerButton(date: String, label: String, modifier: Modifier = Modifier) {
    OutlinedCard(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarMonth, null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                Spacer(modifier = Modifier.width(8.dp))
                Text(date, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun FormatButton(label: String, isSelected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = if (isSelected) Color.White else Color(0xFFE8EAF6).copy(alpha = 0.5f),
        border = BorderStroke(1.dp, if (isSelected) Color.LightGray else Color.Transparent),
        onClick = onClick
    ) {
        Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            Text(label, fontSize = 14.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = if (isSelected) Color(0xFF7B1FA2) else Color.Gray)
        }
    }
}

@Composable
fun SectionToggle(label: String, isChecked: Boolean) {
    Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 14.sp, color = Color.DarkGray)
        Checkbox(checked = isChecked, onCheckedChange = { }, colors = CheckboxDefaults.colors(checkedColor = Color(0xFF00897B)))
    }
}

@Composable
fun RecentExportItem(filename: String, meta: String, iconBg: Color, iconColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8EAF6).copy(alpha = 0.3f))
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(40.dp), shape = RoundedCornerShape(8.dp), color = iconBg) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(if (filename.endsWith(".pdf")) Icons.Default.PictureAsPdf else Icons.Default.TableChart, null, tint = iconColor, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(filename, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(meta, fontSize = 10.sp, color = Color.Gray)
            }
            IconButton(onClick = { }) {
                Icon(Icons.Default.Share, null, tint = Color(0xFF00897B), modifier = Modifier.size(20.dp))
            }
        }
    }
}
