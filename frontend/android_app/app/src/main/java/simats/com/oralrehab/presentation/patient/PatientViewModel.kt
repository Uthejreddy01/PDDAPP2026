package simats.com.oralrehab.presentation.patient

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import simats.com.oralrehab.data.model.DailyLog
import simats.com.oralrehab.data.model.DailyLogRequest
import simats.com.oralrehab.data.model.DailyLogResponse
import simats.com.oralrehab.data.model.Exercise
import simats.com.oralrehab.data.model.User
import simats.com.oralrehab.domain.repository.OralRehabRepository
import simats.com.oralrehab.utils.Resource
import javax.inject.Inject

@HiltViewModel
class PatientViewModel @Inject constructor(
    private val repository: OralRehabRepository
) : ViewModel() {

    private val _userState = mutableStateOf<Resource<User>>(Resource.Loading())
    val userState: State<Resource<User>> = _userState

    private val _exercisesState = mutableStateOf<Resource<List<Exercise>>>(Resource.Loading())
    val exercisesState: State<Resource<List<Exercise>>> = _exercisesState

    private val _latestLogState = mutableStateOf<Resource<DailyLog?>>(Resource.Loading())
    val latestLogState: State<Resource<DailyLog?>> = _latestLogState

    private val _submitLogState = mutableStateOf<Resource<DailyLogResponse>?>(null)
    val submitLogState: State<Resource<DailyLogResponse>?> = _submitLogState

    private val _doctorState = mutableStateOf<Resource<User>?>(null)
    val doctorState: State<Resource<User>?> = _doctorState

    private val _doctorMessageState = mutableStateOf<Resource<simats.com.oralrehab.data.model.Message?>>(Resource.Loading())
    val doctorMessageState: State<Resource<simats.com.oralrehab.data.model.Message?>> = _doctorMessageState

    init {
        loadData()
    }

    fun loadData() {
        getCurrentUser()
        getAllExercises()
    }

    private fun getCurrentUser() {
        viewModelScope.launch {
            repository.getCurrentUser().collect { resource ->
                _userState.value = resource
                if (resource is Resource.Success && resource.data != null) {
                    getLatestLog(resource.data.uid)
                    resource.data.doctorId?.let { doctorId ->
                        getDoctorInfo(doctorId)
                        getLatestDoctorMessage(doctorId)
                    }
                }
            }
        }
    }

    private fun getAllExercises() {
        viewModelScope.launch {
            repository.getAllExercises().collect { resource ->
                _exercisesState.value = resource
            }
        }
    }

    private fun getLatestLog(userId: String) {
        viewModelScope.launch {
            repository.getLatestLog(userId).collect { resource ->
                _latestLogState.value = resource
            }
        }
    }

    private fun getDoctorInfo(doctorId: String) {
        viewModelScope.launch {
            repository.getUserById(doctorId).collect { resource ->
                _doctorState.value = resource
            }
        }
    }

    private fun getLatestDoctorMessage(doctorId: String) {
        viewModelScope.launch {
            repository.getConversation(doctorId).collect { resource ->
                if (resource is Resource.Success) {
                    val latestMessage = resource.data?.filter { it.senderId == doctorId }?.lastOrNull()
                    _doctorMessageState.value = Resource.Success(latestMessage)
                } else if (resource is Resource.Error) {
                    _doctorMessageState.value = Resource.Error(resource.message ?: "Failed to fetch messages")
                }
            }
        }
    }

    fun submitDailyLog(
        userId: String,
        date: String,
        painLevel: Int,
        romMm: Int? = null,
        feedback: String,
        exercises: List<DailyLogRequest.ExerciseLogDto>,
        status: String
    ) {
        val request = DailyLogRequest(
            userId = userId,
            date = date,
            painLevel = painLevel,
            romMm = romMm,
            feedback = feedback,
            overallStatus = status,
            exercises = exercises
        )
        viewModelScope.launch {
            repository.submitDailyLog(request).collect { resource ->
                _submitLogState.value = resource
                if (resource is Resource.Success) {
                    // Refresh latest log after submission
                    getLatestLog(userId)
                }
            }
        }
    }

    fun resetSubmitState() {
        _submitLogState.value = null
    }
}
