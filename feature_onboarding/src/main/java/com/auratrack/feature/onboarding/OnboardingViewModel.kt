package com.auratrack.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.auratrack.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for onboarding flow.
 */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun acknowledgeDisclaimer() {
        viewModelScope.launch {
            userPreferencesRepository.updateDisclaimerAcknowledged(true)
            _uiState.value = _uiState.value.copy(disclaimerAcknowledged = true)
        }
    }

    fun completeLogin() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loginCompleted = true)
        }
    }

    fun grantPermissions() {
        viewModelScope.launch {
            userPreferencesRepository.updateHealthConnectPermissions(true)
            userPreferencesRepository.updateOnboardingCompleted(true)
            _uiState.value = _uiState.value.copy(onboardingCompleted = true)
        }
    }
}

data class OnboardingUiState(
    val disclaimerAcknowledged: Boolean = false,
    val loginCompleted: Boolean = false,
    val onboardingCompleted: Boolean = false
)
