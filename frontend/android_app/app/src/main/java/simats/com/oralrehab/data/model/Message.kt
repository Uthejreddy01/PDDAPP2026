package simats.com.oralrehab.data.model

data class Message(
    val id: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val content: String = "",
    val timestamp: String = "",
    val isRead: Boolean = false
)
