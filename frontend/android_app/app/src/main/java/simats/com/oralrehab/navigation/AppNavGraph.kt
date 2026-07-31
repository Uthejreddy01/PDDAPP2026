package simats.com.oralrehab.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import simats.com.oralrehab.presentation.patient.*
import simats.com.oralrehab.presentation.auth.*
import simats.com.oralrehab.presentation.onboarding.*
import simats.com.oralrehab.presentation.caretaker.*
import simats.com.oralrehab.presentation.doctor.*
import simats.com.oralrehab.presentation.settings.*
import simats.com.oralrehab.presentation.messages.*
import simats.com.oralrehab.presentation.progress.*

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // Auth
        composable(Screen.Splash.route) {
            SplashScreen(
                onRoleSelected = { role ->
                    navController.navigate(Screen.Login.createRoute(role))
                },
                onLoginClick = {
                    // Navigate to general login or patient login by default
                    navController.navigate(Screen.Login.createRoute("patient"))
                },
                onAutoLoginSuccess = { actualRole, isOnboarded ->
                    when (actualRole.lowercase()) {
                        "doctor" -> {
                            navController.navigate(Screen.DoctorDashboard.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                        "caretaker" -> {
                            navController.navigate(Screen.ProxyConfirm.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                        else -> {
                            val destination = if (isOnboarded) Screen.PatientHome.route else Screen.PatientDetails.route
                            navController.navigate(destination) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    }
                }
            )
        }
        composable(Screen.Login.route) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role")
            LoginScreen(
                role = role,
                onBackClick = { navController.popBackStack() },
                onLoginSuccess = { actualRole, isOnboarded ->
                    when (actualRole.lowercase()) {
                        "doctor" -> {
                            navController.navigate(Screen.DoctorDashboard.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                        "caretaker" -> {
                            navController.navigate(Screen.ProxyConfirm.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                        else -> {
                            val destination = if (isOnboarded) Screen.PatientHome.route else Screen.PatientDetails.route
                            navController.navigate(destination) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    }
                },
                onForgotPasswordClick = { navController.navigate(Screen.ForgotPassword.route) },
                onRegisterClick = { /* Handle register logic if separate */ }
            )
        }
        composable(Screen.ForgotPassword.route) { 
            ForgotPasswordScreen(onBackClick = { navController.popBackStack() }) 
        }

        // Onboarding
        composable(Screen.PatientDetails.route) {
            val onboardingViewModel: OnboardingViewModel = hiltViewModel()
            PatientDetailsScreen(
                viewModel = onboardingViewModel,
                onBackClick = { navController.popBackStack() },
                onContinueClick = { navController.navigate(Screen.SurgeryDate.route) }
            )
        }
        composable(Screen.SurgeryDate.route) {
            // Retrieve the ViewModel from the previous backstack entry to share state
            val prevBackStackEntry = remember(it) { navController.getBackStackEntry(Screen.PatientDetails.route) }
            val onboardingViewModel: OnboardingViewModel = hiltViewModel(prevBackStackEntry)
            SurgeryDateScreen(
                viewModel = onboardingViewModel,
                onBackClick = { navController.popBackStack() },
                onContinueClick = { navController.navigate(Screen.DoctorInvite.route) }
            )
        }
        composable(Screen.DoctorInvite.route) {
            val prevBackStackEntry = remember(it) { navController.getBackStackEntry(Screen.PatientDetails.route) }
            val onboardingViewModel: OnboardingViewModel = hiltViewModel(prevBackStackEntry)
            DoctorInviteScreen(
                viewModel = onboardingViewModel,
                onBackClick = { navController.popBackStack() },
                onSkipClick = { navController.navigate(Screen.NotificationPerm.route) },
                onContinueClick = { navController.navigate(Screen.NotificationPerm.route) }
            )
        }
        composable(Screen.NotificationPerm.route) {
            NotificationPermissionScreen(
                onBackClick = { navController.popBackStack() },
                onAllowClick = {
                    navController.navigate(Screen.PatientHome.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNotNowClick = {
                    navController.navigate(Screen.PatientHome.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // Patient
        composable(Screen.PatientHome.route) {
            HomeScreen(
                onExerciseClick = { route -> 
                    navController.navigate(route) 
                },
                onViewReportClick = { navController.navigate(Screen.PainTrend.createRoute("patient")) },
                onCalendarClick = { navController.navigate(Screen.Calendar.createRoute("patient")) },
                onChartsClick = { navController.navigate(Screen.PainTrend.createRoute("patient")) },
                onMessagesClick = { navController.navigate(Screen.Inbox.createRoute("patient")) },
                onSettingsClick = { navController.navigate(Screen.ProfileSettings.createRoute("patient")) }
            )
        }
        composable(
            route = Screen.ExerciseSession.route,
            arguments = listOf(
                navArgument("role") { type = NavType.StringType },
                navArgument("exerciseId") { type = NavType.StringType },
                navArgument("reps") { type = NavType.IntType; defaultValue = 10 },
                navArgument("holdTime") { type = NavType.IntType; defaultValue = 5 }
            )
        ) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role")
            val exerciseId = backStackEntry.arguments?.getString("exerciseId")
            val reps = backStackEntry.arguments?.getInt("reps") ?: 10
            val holdTime = backStackEntry.arguments?.getInt("holdTime") ?: 5
            val patientViewModel: PatientViewModel = hiltViewModel()

            ExerciseSessionScreen(
                exerciseName = exerciseId,
                reps = reps,
                holdTime = holdTime,
                sets = (patientViewModel.userState.value as? simats.com.oralrehab.utils.Resource.Success)?.data?.assignedSets ?: 2,
                onBackClick = { navController.popBackStack() },
                onCompleteClick = { name, completed -> 
                    val user = (patientViewModel.userState.value as? simats.com.oralrehab.utils.Resource.Success)?.data
                    if (user != null) {
                        val existingExercises = (patientViewModel.latestLogState.value as? simats.com.oralrehab.utils.Resource.Success)?.data?.let { log ->
                            if (log.date == simats.com.oralrehab.utils.DateUtils.getTodayString()) {
                                log.exercises.map {
                                    simats.com.oralrehab.data.model.DailyLogRequest.ExerciseLogDto(
                                        exerciseId = it.exerciseId,
                                        name = it.name,
                                        completed = it.completed
                                    )
                                }
                            } else null
                        } ?: emptyList()

                        val updatedExercises = existingExercises.filter { it.name != name } + 
                            simats.com.oralrehab.data.model.DailyLogRequest.ExerciseLogDto(
                                exerciseId = null,
                                name = name ?: "",
                                completed = completed
                            )

                        val currentPain = (patientViewModel.latestLogState.value as? simats.com.oralrehab.utils.Resource.Success)?.data?.painLevel ?: 3

                        patientViewModel.submitDailyLog(
                            userId = user.uid,
                            date = simats.com.oralrehab.utils.DateUtils.getTodayString(),
                            painLevel = currentPain,
                            feedback = "Exercise completed via session",
                            exercises = updatedExercises,
                            status = "partial"
                        )
                    }
                    navController.popBackStack()
                }
            )
        }
        composable(
            route = Screen.PostExerciseLog.route,
            arguments = listOf(
                navArgument("role") { type = NavType.StringType },
                navArgument("exerciseName") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("completed") { type = NavType.BoolType; defaultValue = false }
            )
        ) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role")
            val exerciseName = backStackEntry.arguments?.getString("exerciseName")
            val completed = backStackEntry.arguments?.getBoolean("completed") ?: false
            PostExerciseLogScreen(
                exerciseName = exerciseName,
                completed = completed,
                onBackClick = { navController.popBackStack() },
                onSubmitClick = { 
                    navController.navigate(Screen.DailySummary.createRoute(role ?: "patient")) {
                        popUpTo(if (role == "caretaker") Screen.CaretakerHome.route else Screen.PatientHome.route) { inclusive = false }
                    }
                }
            ) 
        }
        composable(
            route = Screen.DailySummary.route,
            arguments = listOf(navArgument("role") { type = NavType.StringType })
        ) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role")
            DailySummaryScreen(
                role = role,
                onViewFullPlanClick = { navController.navigate(Screen.PlanPreview.route) },
                onGoToHomeClick = { 
                    val dest = if (role == "caretaker") Screen.CaretakerHome.route else Screen.PatientHome.route
                    navController.navigate(dest) {
                        popUpTo(dest) { inclusive = true }
                    }
                },
                onExercisesNavClick = { 
                    val dest = if (role == "caretaker") Screen.CaretakerHome.route else Screen.PatientHome.route
                    navController.navigate(dest) 
                },
                onProgressNavClick = { navController.navigate(Screen.PainTrend.createRoute(role ?: "patient")) },
                onProfileNavClick = { navController.navigate(Screen.ProfileSettings.createRoute(role ?: "patient")) }
            )
        }
        composable(Screen.PlanPreview.route) {
            PlanPreviewScreen(
                onBackClick = { navController.popBackStack() },
                onGotItClick = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.Calendar.route,
            arguments = listOf(navArgument("role") { type = NavType.StringType })
        ) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role")
            CalendarScreen(
                role = role,
                onBackClick = { navController.popBackStack() },
                onStartSessionClick = { 
                    navController.navigate(Screen.ExerciseSession.createRoute(role ?: "patient", "Jaw Stretch"))
                },
                onHomeNavClick = { 
                    if (role == "caretaker") navController.navigate(Screen.CaretakerHome.route)
                    else navController.navigate(Screen.PatientHome.route) 
                },
                onChartsNavClick = { navController.navigate(Screen.PainTrend.createRoute(role ?: "patient")) },
                onMessagesNavClick = { navController.navigate(Screen.Inbox.createRoute(role ?: "patient")) },
                onSettingsNavClick = { navController.navigate(Screen.ProfileSettings.createRoute(role ?: "patient")) }
            ) 
        }
        composable(Screen.RecoveryJourney.route) {
            RecoveryJourneyScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.PainTrend.route,
            arguments = listOf(navArgument("role") { type = NavType.StringType })
        ) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role")
            RecoveryTrackerScreen(
                role = role,
                onBackClick = { navController.popBackStack() },
                onHomeNavClick = { 
                    if (role == "caretaker") navController.navigate(Screen.CaretakerHome.route)
                    else navController.navigate(Screen.PatientHome.route) 
                },
                onCalendarNavClick = { navController.navigate(Screen.Calendar.createRoute(role ?: "patient")) },
                onMessagesNavClick = { navController.navigate(Screen.Inbox.createRoute(role ?: "patient")) },
                onSettingsNavClick = { navController.navigate(Screen.ProfileSettings.createRoute(role ?: "patient")) }
            )
        }

        // Shared
        composable(
            route = Screen.Inbox.route,
            arguments = listOf(navArgument("role") { type = NavType.StringType })
        ) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role")
            InboxScreen(
                role = role,
                onBackClick = { navController.popBackStack() },
                onMessageClick = { messageId -> navController.navigate(Screen.MessageDetail.createRoute(messageId)) },
                onHomeNavClick = { 
                    if (role == "doctor") navController.navigate(Screen.PatientList.route)
                    else navController.navigate(Screen.PatientHome.route) 
                },
                onRehabNavClick = { navController.navigate(Screen.ExerciseSession.createRoute(role ?: "patient", "Jaw Stretch")) },
                onProfileNavClick = { navController.navigate(Screen.ProfileSettings.createRoute(role ?: "patient")) },
                onDashboardNavClick = { navController.navigate(Screen.DoctorDashboard.route) },
                onAlertsNavClick = { navController.navigate(Screen.AlertsList.route) },
                onStudyNavClick = { navController.navigate(Screen.StudyComparison.route) }
            ) 
        }
        composable(
            route = Screen.MessageDetail.route,
            arguments = listOf(navArgument("messageId") { type = NavType.StringType })
        ) { backStackEntry ->
            val messageId = backStackEntry.arguments?.getString("messageId")
            MessageDetailScreen(otherUserId = messageId, onBackClick = { navController.popBackStack() })
        }
        composable(
            route = Screen.ProfileSettings.route,
            arguments = listOf(navArgument("role") { type = NavType.StringType })
        ) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role")
            ProfileSettingsScreen(
                role = role,
                onBackClick = { navController.popBackStack() },
                onHomeNavClick = { 
                    if (role == "doctor") navController.navigate(Screen.PatientList.route)
                    else navController.navigate(Screen.PatientHome.route) 
                },
                onExercisesNavClick = { navController.navigate(Screen.PatientHome.route) },
                onMessagesNavClick = { navController.navigate(Screen.Inbox.createRoute(role ?: "patient")) },
                onHelpAboutClick = { navController.navigate(Screen.HelpAbout.createRoute(role ?: "patient")) },
                onLogoutClick = { 
                    navController.navigate(Screen.Splash.route) {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                },
                onDashboardNavClick = { navController.navigate(Screen.DoctorDashboard.route) },
                onAlertsNavClick = { navController.navigate(Screen.AlertsList.route) },
                onStudyNavClick = { navController.navigate(Screen.StudyComparison.route) }
            ) 
        }
        composable(
            route = Screen.HelpAbout.route,
            arguments = listOf(navArgument("role") { type = NavType.StringType })
        ) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role")
            HelpAboutScreen(
                role = role,
                onBackClick = { navController.popBackStack() },
                onHomeNavClick = { 
                    if (role == "doctor") navController.navigate(Screen.PatientList.route)
                    else navController.navigate(Screen.PatientHome.route) 
                },
                onExercisesNavClick = { navController.navigate(Screen.PatientHome.route) },
                onVitalsNavClick = { navController.navigate(Screen.PainTrend.createRoute(role ?: "patient")) },
                onDashboardNavClick = { navController.navigate(Screen.DoctorDashboard.route) },
                onAlertsNavClick = { navController.navigate(Screen.AlertsList.route) },
                onStudyNavClick = { navController.navigate(Screen.StudyComparison.route) },
                onProfileNavClick = { navController.navigate(Screen.ProfileSettings.createRoute(role ?: "patient")) }
            ) 
        }

        // Caretaker
        composable(Screen.ProxyConfirm.route) { 
            ProxyConfirmScreen(
                onBackClick = { navController.popBackStack() },
                onContinueClick = {
                    navController.navigate(Screen.CaretakerHome.route) {
                        popUpTo(Screen.ProxyConfirm.route) { inclusive = true }
                    }
                }
            ) 
        }
        composable(Screen.CaretakerHome.route) { 
            CaretakerHomeScreen(
                onExerciseClick = { route ->
                    navController.navigate(route)
                },
                onCalendarClick = { navController.navigate(Screen.Calendar.createRoute("caretaker")) },
                onChartsClick = { navController.navigate(Screen.PainTrend.createRoute("caretaker")) },
                onMessagesClick = { navController.navigate(Screen.Inbox.createRoute("caretaker")) },
                onSettingsClick = { navController.navigate(Screen.ProfileSettings.createRoute("caretaker")) }
            ) 
        }

        // Doctor
        composable(Screen.DoctorDashboard.route) { 
            DoctorDashboardScreen(
                onPatientListClick = { navController.navigate(Screen.PatientList.route) },
                onStudyCompClick = { navController.navigate(Screen.StudyComparison.route) },
                onSendMessageClick = { navController.navigate(Screen.Inbox.createRoute("doctor")) },
                onAlertsClick = { navController.navigate(Screen.AlertsList.route) },
                onSettingsClick = { navController.navigate(Screen.ProfileSettings.createRoute("doctor")) }
            ) 
        }
        composable(Screen.PatientList.route) { 
            PatientListScreen(
                onBackClick = { navController.popBackStack() },
                onPatientClick = { patientId -> navController.navigate(Screen.PatientDetail.createRoute(patientId)) },
                onDashboardClick = { navController.navigate(Screen.DoctorDashboard.route) },
                onAlertsClick = { navController.navigate(Screen.AlertsList.route) },
                onInsightsClick = { navController.navigate(Screen.StudyComparison.route) },
                onSettingsClick = { navController.navigate(Screen.ProfileSettings.createRoute("doctor")) }
            ) 
        }
        composable(
            route = Screen.PatientDetail.route,
            arguments = listOf(navArgument("patientId") { type = NavType.StringType })
        ) { backStackEntry ->
            val patientId = backStackEntry.arguments?.getString("patientId")
            PatientDetailScreen(
                patientId = patientId,
                onBackClick = { navController.popBackStack() },
                onViewChartsClick = { navController.navigate(Screen.PainAdherenceChart.createRoute(patientId ?: "")) },
                onAlgorithmDebugClick = { navController.navigate(Screen.AlgorithmDebug.createRoute(patientId ?: "")) },
                onSendMessageClick = { navController.navigate(Screen.SendRecommendation.createRoute(patientId ?: "")) },
                onIntensityOverrideClick = { navController.navigate(Screen.IntensityOverride.createRoute(patientId ?: "")) },
                onReportsClick = { navController.navigate(Screen.ExportReport.createRoute(patientId ?: "")) },
                onDashboardClick = { navController.navigate(Screen.DoctorDashboard.route) },
                onPatientsClick = { navController.navigate(Screen.PatientList.route) },
                onAlertsClick = { navController.navigate(Screen.AlertsList.route) },
                onStudyClick = { navController.navigate(Screen.StudyComparison.route) },
                onSettingsClick = { navController.navigate(Screen.ProfileSettings.createRoute("doctor")) }
            )
        }
        composable(Screen.AlertsList.route) { 
            AlertsScreen(
                onBackClick = { navController.popBackStack() },
                onViewPatientClick = { patientId -> navController.navigate(Screen.PatientDetail.createRoute(patientId)) },
                onSendMessageClick = { patientId -> navController.navigate(Screen.SendRecommendation.createRoute(patientId)) },
                onDashboardClick = { navController.navigate(Screen.DoctorDashboard.route) },
                onPatientsClick = { navController.navigate(Screen.PatientList.route) },
                onStudyClick = { navController.navigate(Screen.StudyComparison.route) },
                onSettingsClick = { navController.navigate(Screen.ProfileSettings.createRoute("doctor")) }
            ) 
        }
        composable(Screen.StudyComparison.route) { 
            StudyComparisonScreen(
                onBackClick = { navController.popBackStack() },
                onDashboardClick = { navController.navigate(Screen.DoctorDashboard.route) },
                onPatientsClick = { navController.navigate(Screen.PatientList.route) },
                onAlertsClick = { navController.navigate(Screen.AlertsList.route) },
                onSettingsClick = { navController.navigate(Screen.ProfileSettings.createRoute("doctor")) }
            )
        }
        composable(
            route = Screen.PainAdherenceChart.route,
            arguments = listOf(navArgument("patientId") { type = NavType.StringType })
        ) { backStackEntry ->
            val patientId = backStackEntry.arguments?.getString("patientId")
            PainAdherenceChartScreen(
                patientId = patientId,
                onBackClick = { navController.popBackStack() },
                onDashboardNavClick = { navController.navigate(Screen.DoctorDashboard.route) },
                onPatientsNavClick = { navController.navigate(Screen.PatientList.route) },
                onAlertsNavClick = { navController.navigate(Screen.AlertsList.route) },
                onStudyNavClick = { navController.navigate(Screen.StudyComparison.route) },
                onSettingsNavClick = { navController.navigate(Screen.ProfileSettings.createRoute("doctor")) }
            )
        }
        composable(
            route = Screen.AlgorithmDebug.route,
            arguments = listOf(navArgument("patientId") { type = NavType.StringType })
        ) { backStackEntry ->
            val patientId = backStackEntry.arguments?.getString("patientId")
            AlgorithmDebugScreen(
                patientId = patientId,
                onBackClick = { navController.popBackStack() },
                onInsightsClick = { navController.navigate(Screen.StudyComparison.route) }
            )
        }
        composable(
            route = Screen.SendRecommendation.route,
            arguments = listOf(navArgument("patientId") { type = NavType.StringType })
        ) { backStackEntry ->
            val patientId = backStackEntry.arguments?.getString("patientId")
            SendRecommendationScreen(
                patientId = patientId,
                onCloseClick = { navController.popBackStack() },
                onSendClick = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.IntensityOverride.route,
            arguments = listOf(navArgument("patientId") { type = NavType.StringType })
        ) { backStackEntry ->
            val patientId = backStackEntry.arguments?.getString("patientId")
            IntensityOverrideScreen(
                patientId = patientId,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.ExportReport.route,
            arguments = listOf(navArgument("patientId") { type = NavType.StringType })
        ) { backStackEntry ->
            val patientId = backStackEntry.arguments?.getString("patientId")
            ExportReportScreen(
                patientId = patientId,
                onBackClick = { navController.popBackStack() },
                onDashboardClick = { navController.navigate(Screen.DoctorDashboard.route) },
                onPatientsClick = { navController.navigate(Screen.PatientList.route) },
                onAlertsClick = { navController.navigate(Screen.AlertsList.route) },
                onStudyClick = { navController.navigate(Screen.StudyComparison.route) },
                onSettingsClick = { navController.navigate(Screen.ProfileSettings.createRoute("doctor")) }
            )
        }
    }
}
