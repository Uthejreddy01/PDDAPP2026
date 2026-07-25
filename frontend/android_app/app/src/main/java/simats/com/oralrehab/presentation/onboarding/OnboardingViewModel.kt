package simats.com.oralrehab.presentation.onboarding

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import simats.com.oralrehab.data.model.User
import simats.com.oralrehab.domain.repository.OralRehabRepository
import simats.com.oralrehab.utils.Resource
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val repository: OralRehabRepository
) : ViewModel() {

    private val _onboardingState = mutableStateOf<Resource<User>?>(null)
    val onboardingState: State<Resource<User>?> = _onboardingState

    private val _inviteCodeState = mutableStateOf<Resource<User>?>(null)
    val inviteCodeState: State<Resource<User>?> = _inviteCodeState

    // Temporary state to hold data across screens
    private var tempUser = User()

    fun updatePersonalDetails(name: String, dob: String, gender: String) {
        tempUser = tempUser.copy(name = name, dob = dob, gender = gender)
    }

    fun updateSurgeryDate(date: String) {
        tempUser = tempUser.copy(surgeryDate = date)
    }

    fun updateDoctorLink(doctorId: String) {
        tempUser = tempUser.copy(doctorId = doctorId)
    }

    fun verifyInviteCode(code: String) {
        viewModelScope.launch {
            repository.verifyInviteCode(code).collect { resource ->
                _inviteCodeState.value = resource
            }
        }
    }

    fun linkDoctor(doctorId: String, code: String) {
        viewModelScope.launch {
            _onboardingState.value = Resource.Loading()
            // 1. Update general profile details first + mark onboarded
            val userToUpdate = tempUser.copy(isOnboarded = true)
            repository.updateProfile(userToUpdate).collect { resource ->
                if (resource is Resource.Success) {
                    // 2. Then link the doctor using the code
                    repository.linkDoctor(doctorId, code).collect { linkResource ->
                        _onboardingState.value = linkResource
                    }
                } else if (resource is Resource.Error) {
                    _onboardingState.value = resource
                }
            }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            _onboardingState.value = Resource.Loading()
            val userToUpdate = tempUser.copy(isOnboarded = true)
            repository.updateProfile(userToUpdate).collect { resource ->
                _onboardingState.value = resource
            }
        }
    }
}
