package simats.com.oralrehab.presentation.progress

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import simats.com.oralrehab.data.model.DailyLog
import simats.com.oralrehab.domain.repository.OralRehabRepository
import simats.com.oralrehab.data.model.User
import simats.com.oralrehab.utils.Resource
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val repository: OralRehabRepository
) : ViewModel() {

    private val _userState = mutableStateOf<Resource<User>>(Resource.Loading())
    val userState: State<Resource<User>> = _userState

    private val _logsState = mutableStateOf<Resource<List<DailyLog>>>(Resource.Loading())
    val logsState: State<Resource<List<DailyLog>>> = _logsState

    private val _selectedLog = mutableStateOf<DailyLog?>(null)
    val selectedLog: State<DailyLog?> = _selectedLog

    private val _currentCalendar = mutableStateOf(Calendar.getInstance())
    val currentCalendar: State<Calendar> = _currentCalendar

    init {
        loadLogs()
    }

    fun loadLogs() {
        viewModelScope.launch {
            repository.getCurrentUser().collect { userResource ->
                _userState.value = userResource
                if (userResource is Resource.Success && userResource.data != null) {
                    repository.getDailyLogsForUser(userResource.data.uid).collect { logsResource ->
                        _logsState.value = logsResource
                        if (logsResource is Resource.Success && logsResource.data!!.isNotEmpty()) {
                            // Find log for today if exists
                            val todayStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
                            _selectedLog.value = logsResource.data.find { it.date == todayStr } ?: logsResource.data.last()
                        }
                    }
                }
            }
        }
    }

    fun selectLog(log: DailyLog) {
        _selectedLog.value = log
    }

    fun selectDate(date: String) {
        if (logsState.value is Resource.Success) {
            _selectedLog.value = (logsState.value as Resource.Success).data?.find { it.date == date }
        }
    }

    fun changeMonth(delta: Int) {
        val newCal = _currentCalendar.value.clone() as Calendar
        newCal.add(Calendar.MONTH, delta)
        _currentCalendar.value = newCal
    }
}
