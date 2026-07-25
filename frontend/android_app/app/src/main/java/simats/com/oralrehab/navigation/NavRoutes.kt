package simats.com.oralrehab.navigation

sealed class Screen(val route: String) {
  // Auth
  object Splash : Screen("splash")
  object Login : Screen("login/{role}") {
      fun createRoute(role: String) = "login/$role"
  }
  object ForgotPassword : Screen("forgot_password")
  
  // Onboarding
  object PatientDetails : Screen("onboarding/details")
  object SurgeryDate : Screen("onboarding/surgery_date")
  object DoctorInvite : Screen("onboarding/doctor_invite")
  object NotificationPerm : Screen("onboarding/notifications")
  
  // Patient
  object PatientHome : Screen("patient/home")
  object ExerciseSession : Screen("patient/exercise/{role}/{exerciseId}/{reps}/{holdTime}") {
      fun createRoute(role: String, exerciseId: String, reps: Int = 10, holdTime: Int = 5) =
          "patient/exercise/$role/$exerciseId/$reps/$holdTime"
  }
  object PostExerciseLog : Screen("patient/log/{role}?exerciseName={exerciseName}&completed={completed}") {
      fun createRoute(role: String, exerciseName: String? = null, completed: Boolean? = null) =
          "patient/log/$role" + 
          (if (exerciseName != null) "?exerciseName=$exerciseName&completed=${completed ?: true}" else "")
  }
  object DailySummary : Screen("patient/summary/{role}") {
      fun createRoute(role: String) = "patient/summary/$role"
  }
  object PlanPreview : Screen("patient/plan_preview")
  object Calendar : Screen("patient/calendar/{role}") {
      fun createRoute(role: String) = "patient/calendar/$role"
  }
  object RecoveryJourney : Screen("patient/recovery_journey")
  object PainTrend : Screen("patient/pain_trend/{role}") {
      fun createRoute(role: String) = "patient/pain_trend/$role"
  }
  object Inbox : Screen("shared/inbox/{role}") {
      fun createRoute(role: String) = "shared/inbox/$role"
  }
  object MessageDetail : Screen("shared/message/{messageId}") {
      fun createRoute(messageId: String) = "shared/message/$messageId"
  }
  object ProfileSettings : Screen("shared/settings/{role}") {
      fun createRoute(role: String) = "shared/settings/$role"
  }
  object HelpAbout : Screen("shared/help/{role}") {
      fun createRoute(role: String) = "shared/help/$role"
  }
  
  // Caretaker
  object ProxyConfirm : Screen("caretaker/confirm")
  object CaretakerHome : Screen("caretaker/home")
  
  // Doctor
  object DoctorDashboard : Screen("doctor/dashboard")
  object PatientList : Screen("doctor/patients")
  object PatientDetail : Screen("doctor/patient/{patientId}") {
      fun createRoute(patientId: String) = "doctor/patient/$patientId"
  }
  object AlertsList : Screen("doctor/alerts")
  object StudyComparison : Screen("doctor/study")
  object PainAdherenceChart : Screen("doctor/chart/{patientId}") {
      fun createRoute(patientId: String) = "doctor/chart/$patientId"
  }
  object AlgorithmDebug : Screen("doctor/debug/{patientId}") {
      fun createRoute(patientId: String) = "doctor/debug/$patientId"
  }
  object SendRecommendation : Screen("doctor/message/{patientId}") {
      fun createRoute(patientId: String) = "doctor/message/$patientId"
  }
  object IntensityOverride : Screen("doctor/override/{patientId}") {
      fun createRoute(patientId: String) = "doctor/override/$patientId"
  }
  object ExportReport : Screen("doctor/export/{patientId}") {
      fun createRoute(patientId: String) = "doctor/export/$patientId"
  }
}
