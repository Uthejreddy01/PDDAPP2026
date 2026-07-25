package simats.com.oralrehab.presentation.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import simats.com.oralrehab.ui.theme.*

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SplashScreen(
    onRoleSelected: (String) -> Unit,
    onLoginClick: () -> Unit,
    onAutoLoginSuccess: (String, Boolean) -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var selectedRole by remember { mutableStateOf("patient") }
    val authState by viewModel.authState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        // viewModel.checkSession() // Commented out for testing session to prevent auto-login
    }

    LaunchedEffect(authState) {
        if (authState is AuthState.Success) {
            val success = authState as AuthState.Success
            onAutoLoginSuccess(success.role, success.isOnboarded)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundPrimary)
            // .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // Logo
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(TealLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.MedicalServices,
                contentDescription = null,
                modifier = Modifier.size(60.dp),
                tint = TealDark
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "OralRehab",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Text(
            text = "Your guided recovery companion",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "CONTINUE AS",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = GrayMuted,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        RoleCard(
            title = "Patient",
            subtitle = "Manage my own recovery",
            icon = Icons.Default.Person,
            iconBackground = TealPrimary,
            isSelected = selectedRole == "patient",
            onClick = { 
                selectedRole = "patient"
                onRoleSelected("patient") 
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        RoleCard(
            title = "Caretaker",
            subtitle = "For patients under 15",
            icon = Icons.Default.AccountTree,
            iconBackground = BlueLight,
            iconTint = BluePrimary,
            isSelected = selectedRole == "caretaker",
            onClick = { 
                selectedRole = "caretaker"
                onRoleSelected("caretaker") 
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        RoleCard(
            title = "Doctor",
            subtitle = "Monitor patient progress",
            icon = Icons.Default.HealthAndSafety,
            iconBackground = BlueLight,
            iconTint = BluePrimary,
            isSelected = selectedRole == "doctor",
            onClick = { 
                selectedRole = "doctor"
                onRoleSelected("doctor") 
            }
        )

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Already have an account? ",
                color = TextSecondary
            )
            Text(
                text = "Log in",
                color = TealPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onLoginClick() }
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Footer
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.MedicalServices,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = GrayMuted
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "OralRehab",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = GrayMuted
            )
        }
        Text(
            text = "© 2024 OralRehab Clinical Systems",
            style = MaterialTheme.typography.labelSmall,
            color = GrayMuted
        )
    }
}

@Composable
fun RoleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBackground: Color,
    iconTint: Color = Color.White,
    isSelected: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) TealDark else Color.LightGray.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 18.sp
                )
                Text(
                    text = subtitle,
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = if (isSelected) TealDark else Color.LightGray
            )
        }
    }
}
