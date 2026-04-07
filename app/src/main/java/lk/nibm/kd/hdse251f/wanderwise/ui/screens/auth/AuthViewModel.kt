package lk.nibm.kd.hdse251f.wanderwise.ui.screens.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import lk.nibm.kd.hdse251f.wanderwise.data.repository.AuthRepository
import lk.nibm.kd.hdse251f.wanderwise.domain.model.UiState
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val loginState: StateFlow<UiState<String>> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val registerState: StateFlow<UiState<String>> = _registerState.asStateFlow()

    /** Whether the session has been loaded from DataStore. */
    var sessionReady by mutableStateOf(false)
        private set

    val isLoggedIn: Boolean get() = authRepository.isLoggedIn
    val currentUserEmail: String? get() = authRepository.currentUser?.email

    init {
        // Hydrate session from DataStore on first creation
        viewModelScope.launch {
            authRepository.initSession()
            sessionReady = true
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = UiState.Loading
            val result = authRepository.login(email, password)
            _loginState.value = result.fold(
                onSuccess = { UiState.Success(it.email ?: "Unknown") },
                onFailure = { UiState.Error(it.message ?: "Login failed") }
            )
        }
    }

    fun register(email: String, password: String) {
        viewModelScope.launch {
            _registerState.value = UiState.Loading
            val result = authRepository.register(email, password)
            _registerState.value = result.fold(
                onSuccess = { UiState.Success(it.email ?: "Unknown") },
                onFailure = { UiState.Error(it.message ?: "Registration failed") }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _loginState.value = UiState.Idle
            _registerState.value = UiState.Idle
        }
    }

    fun resetLoginState() {
        _loginState.value = UiState.Idle
    }

    fun resetRegisterState() {
        _registerState.value = UiState.Idle
    }
}
