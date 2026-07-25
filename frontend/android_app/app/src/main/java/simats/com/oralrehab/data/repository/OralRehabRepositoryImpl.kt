package simats.com.oralrehab.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.ResponseBody
import retrofit2.HttpException
import simats.com.oralrehab.data.local.TokenManager
import simats.com.oralrehab.data.model.*
import simats.com.oralrehab.data.remote.ApiService
import simats.com.oralrehab.domain.repository.OralRehabRepository
import simats.com.oralrehab.utils.Resource
import java.io.IOException
import javax.inject.Inject

class OralRehabRepositoryImpl @Inject constructor(
    private val api: ApiService,
    private val tokenManager: TokenManager
) : OralRehabRepository {

    override suspend fun getCurrentUser(): Flow<Resource<User>> = flow {
        emit(Resource.Loading())
        try {
            val user = api.getCurrentUser()
            emit(Resource.Success(user))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Unknown error occurred"))
        }
    }

    override suspend fun getUserById(userId: String): Flow<Resource<User>> = flow {
        emit(Resource.Loading())
        try {
            val user = api.getUserById(userId)
            emit(Resource.Success(user))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Unknown error occurred"))
        }
    }

    override suspend fun getPatientsByDoctor(doctorId: String): Flow<Resource<List<User>>> = flow {
        emit(Resource.Loading())
        try {
            val patients = api.getPatientsByDoctor(doctorId)
            emit(Resource.Success(patients))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Unknown error occurred"))
        }
    }

    override suspend fun getPatients(): Flow<Resource<List<User>>> = flow {
        emit(Resource.Loading())
        try {
            val patients = api.getPatients()
            emit(Resource.Success(patients))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Unknown error occurred"))
        }
    }

    override suspend fun getAllExercises(): Flow<Resource<List<Exercise>>> = flow {
        emit(Resource.Loading())
        try {
            val exercises = api.getAllExercises()
            emit(Resource.Success(exercises))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Unknown error occurred"))
        }
    }

    override suspend fun addExercise(exercise: Exercise): Flow<Resource<Exercise>> = flow {
        emit(Resource.Loading())
        try {
            val savedExercise = api.addExercise(exercise)
            emit(Resource.Success(savedExercise))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Unknown error occurred"))
        }
    }

    override suspend fun submitDailyLog(request: DailyLogRequest): Flow<Resource<DailyLogResponse>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.submitDailyLog(request)
            emit(Resource.Success(response))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Unknown error occurred"))
        }
    }

    override suspend fun getDailyLogsForUser(userId: String): Flow<Resource<List<DailyLog>>> = flow {
        emit(Resource.Loading())
        try {
            val logs = api.getDailyLogsForUser(userId)
            emit(Resource.Success(logs))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Unknown error occurred"))
        }
    }

    override suspend fun getLatestLog(userId: String): Flow<Resource<DailyLog?>> = flow {
        emit(Resource.Loading())
        try {
            val log = api.getLatestLog(userId)
            emit(Resource.Success(log))
        } catch (e: HttpException) {
             if (e.code() == 204) {
                 emit(Resource.Success(null))
             } else {
                 emit(Resource.Error(e.localizedMessage ?: "Unknown error occurred"))
             }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Unknown error occurred"))
        }
    }

    override suspend fun updateProfile(profileUpdates: User): Flow<Resource<User>> = flow {
        emit(Resource.Loading())
        try {
            val updatedUser = api.updateProfile(profileUpdates)
            emit(Resource.Success(updatedUser))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Update failed"))
        }
    }

    override suspend fun linkDoctor(doctorId: String, code: String?): Flow<Resource<User>> = flow {
        emit(Resource.Loading())
        try {
            val user = api.linkDoctor(doctorId, code)
            emit(Resource.Success(user))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to link doctor"))
        }
    }

    override suspend fun linkCaretaker(caretakerId: String): Flow<Resource<User>> = flow {
        emit(Resource.Loading())
        try {
            val user = api.linkCaretaker(caretakerId)
            emit(Resource.Success(user))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to link caretaker"))
        }
    }

    override suspend fun sendMessage(message: Message): Flow<Resource<Message>> = flow {
        emit(Resource.Loading())
        try {
            val sentMessage = api.sendMessage(message)
            emit(Resource.Success(sentMessage))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to send message"))
        }
    }

    override suspend fun getConversation(otherUserId: String): Flow<Resource<List<Message>>> = flow {
        emit(Resource.Loading())
        try {
            val conversation = api.getConversation(otherUserId)
            emit(Resource.Success(conversation))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to fetch conversation"))
        }
    }

    override suspend fun getUnreadMessages(): Flow<Resource<List<Message>>> = flow {
        emit(Resource.Loading())
        try {
            val messages = api.getUnreadMessages()
            emit(Resource.Success(messages))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to fetch unread messages"))
        }
    }

    override suspend fun overrideIntensity(userId: String, reps: Int, sets: Int, hold: Int): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            api.overrideIntensity(userId, reps, sets, hold)
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to override intensity"))
        }
    }

    override suspend fun getDoctorStats(): Flow<Resource<DoctorDashboardStats>> = flow {
        emit(Resource.Loading())
        try {
            val stats = api.getDoctorDashboardStats()
            emit(Resource.Success(stats))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to fetch dashboard stats"))
        }
    }

    override suspend fun verifyInviteCode(code: String): Flow<Resource<User>> = flow {
        emit(Resource.Loading())
        try {
            val doctor = api.verifyInviteCode(code)
            emit(Resource.Success(doctor))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Invalid or expired invite code"))
        }
    }

    override suspend fun generateInviteCode(): Flow<Resource<String>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.generateInviteCode()
            emit(Resource.Success(response.code))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to generate invite code"))
        }
    }

    override suspend fun exportReport(patientId: String): Flow<Resource<ResponseBody>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.exportPatientReport(patientId)
            emit(Resource.Success(response))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "An error occurred"))
        }
    }

    override suspend fun getStudyStats(): Flow<Resource<Map<String, Any>>> = flow {
        emit(Resource.Loading())
        try {
            val response = api.getStudyStats()
            emit(Resource.Success(response))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "An error occurred"))
        }
    }

    override suspend fun logout() {
        tokenManager.clearToken()
    }
}
