package simats.com.oralrehab.data.model

data class DoctorMessage(
    val id: String = "",
    val doctorId: String = "",
    val patientId: String = "",
    val content: String = "",
    val timestamp: Long = 0L,
    val type: String = "text" // "text", "recommendation", "override"
)
