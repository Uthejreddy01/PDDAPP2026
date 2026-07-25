package simats.com.oralrehab.data.model

data class DoctorDashboardStats(
    val activePatients: Long,
    val averageAdherence: Double,
    val averagePainToday: Double,
    val needsAttentionCount: Long,
    val recentActivity: List<ActivityItem>,
    val alerts: List<DashboardAlert>
)

data class ActivityItem(
    val title: String,
    val desc: String,
    val time: String,
    val isAlert: Boolean
)

data class DashboardAlert(
    val name: String,
    val description: String,
    val isHigh: Boolean,
    val patientId: String
)
