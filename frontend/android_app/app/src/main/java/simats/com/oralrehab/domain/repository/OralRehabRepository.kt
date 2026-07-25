package simats.com.oralrehab.domain.repository

import simats.com.oralrehab.data.model.DailyLog
import simats.com.oralrehab.data.model.Exercise
import simats.com.oralrehab.data.model.User
import simats.com.oralrehab.data.model.Message
import simats.com.oralrehab.utils.Resource
import kotlinx.coroutines.flow.Flow

interface OralRehabRepository {
    suspend fun getCurrentUser(): Flow<Resource<User>>
    suspend fun getUserById(userId: String): Flow<Resource<User>>
    suspend fun getPatients(): Flow<Resource<List<User>>>
    suspend fun getPatientsByDoctor(doctorId: String): Flow<Resource<List<User>>>
    suspend fun getAllExercises(): Flow<Resource<List<Exercise>>>
    suspend fun addExercise(exercise: Exercise): Flow<Resource<Exercise>>
    suspend fun submitDailyLog(request: simats.com.oralrehab.data.model.DailyLogRequest): Flow<Resource<simats.com.oralrehab.data.model.DailyLogResponse>>
    suspend fun getDailyLogsForUser(userId: String): Flow<Resource<List<DailyLog>>>
    suspend fun updateProfile(profileUpdates: User): Flow<Resource<User>>
    suspend fun linkDoctor(doctorId: String, code: String? = null): Flow<Resource<User>>
    suspend fun linkCaretaker(caretakerId: String): Flow<Resource<User>>
    suspend fun sendMessage(message: Message): Flow<Resource<Message>>
    suspend fun getConversation(otherUserId: String): Flow<Resource<List<Message>>>
    suspend fun getUnreadMessages(): Flow<Resource<List<Message>>>
    suspend fun getLatestLog(userId: String): Flow<Resource<DailyLog?>>
    suspend fun overrideIntensity(userId: String, reps: Int, sets: Int, hold: Int): Flow<Resource<Unit>>
    suspend fun getDoctorStats(): Flow<Resource<simats.com.oralrehab.data.model.DoctorDashboardStats>>
    suspend fun verifyInviteCode(code: String): Flow<Resource<User>>
    suspend fun generateInviteCode(): Flow<Resource<String>>
    suspend fun exportReport(patientId: String): Flow<Resource<okhttp3.ResponseBody>>
    suspend fun getStudyStats(): Flow<Resource<Map<String, Any>>>
    suspend fun logout()
}
