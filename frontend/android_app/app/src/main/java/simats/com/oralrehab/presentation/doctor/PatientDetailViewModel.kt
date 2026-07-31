package simats.com.oralrehab.presentation.doctor

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import simats.com.oralrehab.data.model.DailyLog
import simats.com.oralrehab.data.model.User
import simats.com.oralrehab.domain.repository.OralRehabRepository
import simats.com.oralrehab.utils.Resource
import javax.inject.Inject

@HiltViewModel
class PatientDetailViewModel @Inject constructor(
    private val repository: OralRehabRepository
) : ViewModel() {

    private val _patientState = mutableStateOf<Resource<User>>(Resource.Loading())
    val patientState: State<Resource<User>> = _patientState

    private val _logsState = mutableStateOf<Resource<List<DailyLog>>>(Resource.Loading())
    val logsState: State<Resource<List<DailyLog>>> = _logsState

    fun loadPatient(patientId: String) {
        viewModelScope.launch {
            while (isActive) {
                repository.getUserById(patientId).collect { _patientState.value = it }
                repository.getDailyLogsForUser(patientId).collect { _logsState.value = it }
                delay(3000)
            }
        }
    }
}
