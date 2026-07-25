package simats.com.oralrehab.data.model

data class IntensityOverride(
    val patientId: String = "",
    val doctorId: String = "",
    val intensity: ExerciseIntensity = ExerciseIntensity(),
    val reason: String = "",
    val timestamp: Long = 0L
)
