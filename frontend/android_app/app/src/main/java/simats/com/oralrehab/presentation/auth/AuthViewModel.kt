package simats.com.oralrehab.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import simats.com.oralrehab.data.local.TokenManager
import simats.com.oralrehab.data.model.LoginRequest
import simats.com.oralrehab.data.remote.ApiService
import javax.inject.Inject

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val role: String, val isOnboarded: Boolean = true) : AuthState()
    data class Error(val message: String) : AuthState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val request = LoginRequest(email, password)
                val response = apiService.login(request)
                
                // Save the JWT token for future requests
                tokenManager.saveToken(response.token)
                
                _authState.value = AuthState.Success(response.user.role, response.user.isOnboarded)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "An unknown error occurred")
            }
        }
    }

    fun register(user: simats.com.oralrehab.data.model.User) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val response = apiService.register(user)
                
                // Save the JWT token
                tokenManager.saveToken(response.token)
                
                _authState.value = AuthState.Success(response.user.role, response.user.isOnboarded)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Registration failed")
            }
        }
    }

    fun checkSession() {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val user = apiService.getCurrentUser()
                _authState.value = AuthState.Success(user.role, user.isOnboarded)
            } catch (e: Exception) {
                _authState.value = AuthState.Idle // Not logged in or token expired
            }
        }
    }
}
