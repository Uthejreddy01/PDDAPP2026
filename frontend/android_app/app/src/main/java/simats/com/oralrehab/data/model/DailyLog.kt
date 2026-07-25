package simats.com.oralrehab.data.model

data class DailyLog(
    val id: String? = null,
    val date: String = "",
    val exercises: List<ExerciseLog> = emptyList(),
    val painLevel: Int = 0,
    val feedback: String? = null,
    val reportedBy: String = "self",
    val algorithmMode: String? = null,
    val assignedIntensityLevel: String? = null,
    val assignedReps: Int? = null,
    val assignedHoldSec: Int? = null,
    val assignedSets: Int? = null,
    val overallStatus: String? = null
)

data class ExerciseLog(
    val id: String? = null,
    val exerciseId: String? = null,
    val name: String = "",
    val completed: Boolean = false
)
