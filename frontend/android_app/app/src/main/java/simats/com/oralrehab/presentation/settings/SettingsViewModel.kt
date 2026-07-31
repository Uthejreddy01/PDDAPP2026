package simats.com.oralrehab.presentation.settings

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import simats.com.oralrehab.data.model.User
import simats.com.oralrehab.domain.repository.OralRehabRepository
import simats.com.oralrehab.utils.Resource
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: OralRehabRepository
) : ViewModel() {

    private val _userState = mutableStateOf<Resource<User>>(Resource.Loading())
    val userState: State<Resource<User>> = _userState

    init {
        getCurrentUser()
    }

    fun getCurrentUser() {
        viewModelScope.launch {
            repository.getCurrentUser().collect { resource ->
                _userState.value = resource
            }
        }
    }

    fun updateAlgorithmMode(mode: String) {
        val currentUser = (_userState.value as? Resource.Success)?.data ?: return
        viewModelScope.launch {
            repository.updateProfile(currentUser.copy(algorithmMode = mode, isOnboarded = true)).collect { resource ->
                _userState.value = resource
            }
        }
    }

    fun updateProfileDetails(name: String, gender: String, dob: String) {
        val currentUser = (_userState.value as? Resource.Success)?.data ?: return
        viewModelScope.launch {
            repository.updateProfile(currentUser.copy(name = name, gender = gender, dob = dob, isOnboarded = true)).collect { resource ->
                _userState.value = resource
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }
}
