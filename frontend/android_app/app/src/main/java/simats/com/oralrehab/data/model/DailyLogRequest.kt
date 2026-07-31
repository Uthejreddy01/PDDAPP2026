package simats.com.oralrehab.data.model

/**
 * DTO for submitting a daily log to the backend.
 * Matches the backend DailyLogRequest.java structure.
 */
data class DailyLogRequest(
    val userId: String,
    val date: String,
    val painLevel: Int,
    val romMm: Int? = null,
    val feedback: String,
    val reportedBy: String = "self",
    val algorithmMode: String? = null,
    val overallStatus: String,
    val exercises: List<ExerciseLogDto>
) {
    data class ExerciseLogDto(
        val exerciseId: String?,
        val name: String,
        val completed: Boolean
    )
}
