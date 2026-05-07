package com.zayansd.payra.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zayansd.payra.data.session.SessionManager
import com.zayansd.payra.domain.auth.usecase.SignOutUseCase
import com.zayansd.payra.domain.profile.usecase.ObserveProfileUseCase
import com.zayansd.payra.domain.profile.usecase.SetBiometricEnabledUseCase
import com.zayansd.payra.domain.profile.usecase.SetEmailReportsEnabledUseCase
import com.zayansd.payra.domain.profile.usecase.SetPushNotificationsEnabledUseCase
import com.zayansd.payra.domain.profile.usecase.SetTwoFactorEnabledUseCase
import com.zayansd.payra.domain.security.repository.SecurityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(
    observeProfileUseCase: ObserveProfileUseCase,
    private val setBiometricEnabledUseCase: SetBiometricEnabledUseCase,
    private val setTwoFactorEnabledUseCase: SetTwoFactorEnabledUseCase,
    private val setPushNotificationsEnabledUseCase: SetPushNotificationsEnabledUseCase,
    private val setEmailReportsEnabledUseCase: SetEmailReportsEnabledUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val sessionManager: SessionManager,
    private val securityRepository: SecurityRepository
) : ViewModel() {
    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observeProfileUseCase().collect { profile ->
                _state.update { it.copy(isLoading = false, profile = profile, errorMessage = null) }
            }
        }
    }

    fun onBiometricChanged(enabled: Boolean) {
        viewModelScope.launch {
            setBiometricEnabledUseCase(enabled)
            securityRepository.setBiometricEnabled(enabled)
        }
    }

    fun onTwoFactorChanged(enabled: Boolean) {
        viewModelScope.launch { setTwoFactorEnabledUseCase(enabled) }
    }

    fun onPushNotificationsChanged(enabled: Boolean) {
        viewModelScope.launch { setPushNotificationsEnabledUseCase(enabled) }
    }

    fun onEmailReportsChanged(enabled: Boolean) {
        viewModelScope.launch { setEmailReportsEnabledUseCase(enabled) }
    }

    fun logout() {
        viewModelScope.launch {
            _state.update { it.copy(isLoggingOut = true) }
            runCatching {
                signOutUseCase()
                sessionManager.setLoggedIn(false)
            }.onSuccess {
                _state.update { it.copy(isLoggingOut = false, isLoggedOut = true) }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        isLoggingOut = false,
                        errorMessage = error.message ?: "Logout failed."
                    )
                }
            }
        }
    }
}
