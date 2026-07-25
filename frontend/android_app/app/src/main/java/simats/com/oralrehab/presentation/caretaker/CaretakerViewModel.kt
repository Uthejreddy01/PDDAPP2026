package simats.com.oralrehab.presentation.caretaker

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import simats.com.oralrehab.data.model.DailyLog
import simats.com.oralrehab.data.model.Exercise
import simats.com.oralrehab.data.model.User
import simats.com.oralrehab.domain.repository.OralRehabRepository
import simats.com.oralrehab.utils.Resource
import javax.inject.Inject

@HiltViewModel
class CaretakerViewModel @Inject constructor(
    private val repository: OralRehabRepository
) : ViewModel() {

    private val _linkedPatientState = mutableStateOf<Resource<User>>(Resource.Loading())
    val linkedPatientState: State<Resource<User>> = _linkedPatientState

    private val _exercisesState = mutableStateOf<Resource<List<Exercise>>>(Resource.Loading())
    val exercisesState: State<Resource<List<Exercise>>> = _exercisesState

    private val _latestLogState = mutableStateOf<Resource<DailyLog?>>(Resource.Loading())
    val latestLogState: State<Resource<DailyLog?>> = _latestLogState

    init {
        getLinkedPatient()
    }

    fun getLinkedPatient() {
        viewModelScope.launch {
            repository.getCurrentUser().collect { resource ->
                if (resource is Resource.Success && resource.data != null) {
                    val patientId = resource.data.linkedPatientId
                    if (!patientId.isNullOrEmpty()) {
                        repository.getUserById(patientId).collect { patientResource ->
                            _linkedPatientState.value = patientResource
                            if (patientResource is Resource.Success) {
                                getExercises()
                                getLatestLog(patientId)
                            }
                        }
                    } else {
                        _linkedPatientState.value = Resource.Error("No patient linked to this account")
                    }
                } else if (resource is Resource.Error) {
                    _linkedPatientState.value = Resource.Error(resource.message ?: "Error fetching caretaker info")
                }
            }
        }
    }

    private fun getExercises() {
        viewModelScope.launch {
            repository.getAllExercises().collect { _exercisesState.value = it }
        }
    }

    private fun getLatestLog(patientId: String) {
        viewModelScope.launch {
            repository.getLatestLog(patientId).collect { _latestLogState.value = it }
        }
    }

    fun submitPatientLog(patientId: String, painLevel: Int) {
        viewModelScope.launch {
            val request = simats.com.oralrehab.data.model.DailyLogRequest(
                userId = patientId,
                date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date()),
                painLevel = painLevel,
                feedback = "Reported by caretaker",
                reportedBy = "caretaker",
                overallStatus = "normal",
                exercises = emptyList()
            )
            repository.submitDailyLog(request).collect {
                if (it is Resource.Success) {
                    getLatestLog(patientId)
                }
            }
        }
    }
}
