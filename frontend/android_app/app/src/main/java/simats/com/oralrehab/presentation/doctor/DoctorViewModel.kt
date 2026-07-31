package simats.com.oralrehab.presentation.doctor

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import simats.com.oralrehab.data.model.*
import simats.com.oralrehab.domain.repository.OralRehabRepository
import simats.com.oralrehab.utils.Resource
import javax.inject.Inject

@HiltViewModel
class DoctorViewModel @Inject constructor(
    private val repository: OralRehabRepository
) : ViewModel() {

    private val _exportState = mutableStateOf<Resource<Unit>?>(null)
    val exportState: State<Resource<Unit>?> = _exportState

    private val _overrideState = mutableStateOf<Resource<Unit>?>(null)
    val overrideState: State<Resource<Unit>?> = _overrideState

    private val _patientsState = mutableStateOf<Resource<List<User>>?>(null)
    val patientsState: State<Resource<List<User>>?> = _patientsState

    private val _selectedPatientState = mutableStateOf<Resource<User>?>(null)
    val selectedPatientState: State<Resource<User>?> = _selectedPatientState

    private val _selectedPatientLogsState = mutableStateOf<Resource<List<DailyLog>>?>(null)
    val selectedPatientLogsState: State<Resource<List<DailyLog>>?> = _selectedPatientLogsState

    private val _dashboardStatsState = mutableStateOf<Resource<DoctorDashboardStats>>(Resource.Loading())
    val dashboardStatsState: State<Resource<DoctorDashboardStats>> = _dashboardStatsState

    private val _studyStatsState = mutableStateOf<Resource<Map<String, Any>>>(Resource.Loading())
    val studyStatsState: State<Resource<Map<String, Any>>> = _studyStatsState

    private val _inviteCodeState = mutableStateOf<Resource<String>?>(null)
    val inviteCodeState: State<Resource<String>?> = _inviteCodeState

    init {
        getDashboardStats()
        loadPatients()
        getStudyStats()
    }

    fun generateInviteCode() {
        viewModelScope.launch {
            _inviteCodeState.value = Resource.Loading()
            repository.generateInviteCode().collect { _inviteCodeState.value = it }
        }
    }

    fun clearInviteCode() {
        _inviteCodeState.value = null
    }

    fun loadPatients() {
        viewModelScope.launch {
            while (isActive) {
                repository.getPatients().collect { _patientsState.value = it }
                delay(3000)
            }
        }
    }

    fun getDashboardStats() {
        viewModelScope.launch {
            while (isActive) {
                repository.getDoctorStats().collect { resource ->
                    _dashboardStatsState.value = resource
                }
                delay(3000)
            }
        }
    }

    fun getStudyStats() {
        viewModelScope.launch {
            while (isActive) {
                repository.getStudyStats().collect { _studyStatsState.value = it }
                delay(3000)
            }
        }
    }

    fun exportReport(patientId: String) {
        viewModelScope.launch {
            _exportState.value = Resource.Loading()
            repository.exportReport(patientId).collect { resource ->
                if (resource is Resource.Success) {
                    _exportState.value = Resource.Success(Unit)
                } else if (resource is Resource.Error) {
                    _exportState.value = Resource.Error(resource.message ?: "Export failed")
                }
            }
        }
    }

    fun overrideIntensity(patientId: String, reps: Int, sets: Int, hold: Int) {
        viewModelScope.launch {
            _overrideState.value = Resource.Loading()
            repository.overrideIntensity(patientId, reps, sets, hold).collect { resource ->
                if (resource is Resource.Success) {
                    _overrideState.value = Resource.Success(Unit)
                    getPatientDetails(patientId)
                } else if (resource is Resource.Error) {
                    _overrideState.value = Resource.Error(resource.message ?: "Override failed")
                }
            }
        }
    }

    fun getPatientDetails(patientId: String) {
        viewModelScope.launch {
            while (isActive) {
                repository.getUserById(patientId).collect { _selectedPatientState.value = it }
                repository.getDailyLogsForUser(patientId).collect { _selectedPatientLogsState.value = it }
                delay(3000)
            }
        }
    }
}
