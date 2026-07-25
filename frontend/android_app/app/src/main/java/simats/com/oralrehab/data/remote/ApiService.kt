package simats.com.oralrehab.data.remote

import okhttp3.ResponseBody
import retrofit2.http.*
import simats.com.oralrehab.data.model.*

interface ApiService {
    @POST("api/auth/register")
    suspend fun register(@Body user: User): AuthResponse

    @POST("api/auth/login")
    suspend fun login(@Body loginRequest: LoginRequest): AuthResponse

    @GET("api/users/me")
    suspend fun getCurrentUser(): User

    @GET("api/users/{id}")
    suspend fun getUserById(@Path("id") userId: String): User

    @GET("api/users/doctor/{doctorId}")
    suspend fun getPatientsByDoctor(@Path("doctorId") doctorId: String): List<User>

    @GET("api/users/patients")
    suspend fun getPatients(): List<User>

    @GET("api/exercises")
    suspend fun getAllExercises(): List<Exercise>

    @POST("api/exercises")
    suspend fun addExercise(@Body exercise: Exercise): Exercise

    @POST("api/logs")
    suspend fun submitDailyLog(@Body request: DailyLogRequest): DailyLogResponse

    @GET("api/logs/user/{userId}")
    suspend fun getDailyLogsForUser(@Path("userId") userId: String): List<DailyLog>

    @GET("api/logs/user/{userId}/latest")
    suspend fun getLatestLog(@Path("userId") userId: String): DailyLog

    @PATCH("api/users/me")
    suspend fun updateProfile(@Body profileUpdates: User): User

    @POST("api/users/link-doctor/{doctorId}")
    suspend fun linkDoctor(
        @Path("doctorId") doctorId: String,
        @Query("code") code: String? = null
    ): User

    @POST("api/users/link-caretaker/{caretakerId}")
    suspend fun linkCaretaker(@Path("caretakerId") caretakerId: String): User

    @POST("api/messages")
    suspend fun sendMessage(@Body message: Message): Message

    @GET("api/messages/conversation/{otherUserId}")
    suspend fun getConversation(@Path("otherUserId") otherUserId: String): List<Message>

    @GET("api/messages/unread")
    suspend fun getUnreadMessages(): List<Message>

    @POST("api/users/{userId}/override-intensity")
    suspend fun overrideIntensity(
        @Path("userId") userId: String,
        @Query("reps") reps: Int,
        @Query("sets") sets: Int,
        @Query("holdSec") holdSec: Int
    )

    @GET("api/dashboard/doctor/stats")
    suspend fun getDoctorDashboardStats(): DoctorDashboardStats

    @GET("api/invites/verify/{code}")
    suspend fun verifyInviteCode(@Path("code") code: String): User

    @POST("api/invites/generate")
    suspend fun generateInviteCode(): InviteResponse

    @GET("api/study/comparison")
    suspend fun getStudyStats(): Map<String, Any>

    @Streaming
    @GET("api/reports/export/{userId}")
    suspend fun exportPatientReport(@Path("userId") userId: String): ResponseBody
}
