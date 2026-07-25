package simats.com.oralrehab.data.model

data class DailyLogResponse(
    val logId: String,
    val nextIntensity: IntensityResponse
)

data class IntensityResponse(
    val level: String,
    val reps: Int,
    val holdSec: Int,
    val sets: Int,
    val algorithmMode: String
)
