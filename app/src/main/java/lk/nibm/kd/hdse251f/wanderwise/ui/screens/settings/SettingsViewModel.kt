package lk.nibm.kd.hdse251f.wanderwise.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import lk.nibm.kd.hdse251f.wanderwise.data.local.UserProfile
import lk.nibm.kd.hdse251f.wanderwise.data.local.UserProfileDao
import lk.nibm.kd.hdse251f.wanderwise.data.repository.AuthRepository
import lk.nibm.kd.hdse251f.wanderwise.util.SettingsDataStore
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
    private val authRepository: AuthRepository,
    private val userProfileDao: UserProfileDao
) : ViewModel() {

    val isDarkTheme: StateFlow<Boolean> = settingsDataStore.isDarkTheme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    private val _editName = MutableStateFlow("")
    val editName: StateFlow<String> = _editName.asStateFlow()

    private val _editPhone = MutableStateFlow("")
    val editPhone: StateFlow<String> = _editPhone.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            val email = authRepository.currentUser?.email ?: return@launch
            val user = userProfileDao.getByEmail(email)
            _profile.value = user
            _editName.value = user?.name ?: ""
            _editPhone.value = user?.phone ?: ""
        }
    }

    fun updateEditName(v: String) { _editName.value = v }
    fun updateEditPhone(v: String) { _editPhone.value = v }

    fun saveProfile() {
        viewModelScope.launch {
            val current = _profile.value ?: return@launch
            val updated = current.copy(
                name = _editName.value.trim().ifBlank { current.name },
                phone = _editPhone.value.trim().ifBlank { null }
            )
            userProfileDao.updateProfile(updated)
            _profile.value = updated
            _toastMessage.value = "Profile updated ✅"
        }
    }

    fun updateProfileImage(uri: String) {
        viewModelScope.launch {
            val current = _profile.value ?: return@launch
            val updated = current.copy(profileImageUri = uri)
            userProfileDao.updateProfile(updated)
            _profile.value = updated
        }
    }

    fun toggleTheme() {
        viewModelScope.launch {
            settingsDataStore.setDarkTheme(!isDarkTheme.value)
        }
    }

    fun clearToast() { _toastMessage.value = null }

    fun getCurrentEmail(): String = authRepository.currentUser?.email ?: "Not logged in"
}
