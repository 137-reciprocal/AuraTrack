package com.auratrack.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.auratrack.domain.repository.PatternAnalysisRepository
import com.auratrack.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * ViewModel for Dashboard screen.
 */
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val patternAnalysisRepository: PatternAnalysisRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            // Load user preferences to check baseline status
            val userPrefs = userPreferencesRepository.getUserPreferences().first()
            val baselineEstablished = userPrefs.baselineEstablished
            val daysUntilBaseline = if (!baselineEstablished && userPrefs.firstDataDate != null) {
                val daysSinceFirst = ChronoUnit.DAYS.between(userPrefs.firstDataDate, LocalDate.now())
                (14 - daysSinceFirst).coerceAtLeast(0).toInt()
            } else {
                0
            }

            // Load latest insight
            val latestInsight = patternAnalysisRepository.getLatestInsight()

            // Load last 7 days of engineered features
            patternAnalysisRepository.getEngineeredFeatures(7)
                .collect { features ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        baselineEstablished = baselineEstablished,
                        daysUntilBaseline = daysUntilBaseline,
                        latestInsight = latestInsight?.insightText,
                        last7DaysSteps = features.mapNotNull { it.dailySteps },
                        last7DaysActivityVariability = features.mapNotNull { it.activityVariability7d },
                        last7DaysCircadianShift = features.mapNotNull { it.circadianPhaseShift },
                        last7DaysSleepDuration = features.mapNotNull { it.sleepDurationHours },
                        last7DaysAsrmScore = features.mapNotNull { it.asrmScore },
                        last7DaysHeartRate = features.mapNotNull { it.restingHr },
                        lastSleepDuration = features.firstOrNull()?.sleepDurationHours,
                        lastAsrmScore = features.firstOrNull()?.asrmScore
                    )
                }
        }
    }

    fun refresh() {
        loadDashboardData()
    }
}

data class DashboardUiState(
    val isLoading: Boolean = false,
    val baselineEstablished: Boolean = false,
    val daysUntilBaseline: Int = 14,
    val latestInsight: String? = null,
    val last7DaysSteps: List<Int> = emptyList(),
    val last7DaysActivityVariability: List<Float> = emptyList(),
    val last7DaysCircadianShift: List<Float> = emptyList(),
    val last7DaysSleepDuration: List<Float> = emptyList(),
    val last7DaysAsrmScore: List<Int> = emptyList(),
    val last7DaysHeartRate: List<Int> = emptyList(),
    val lastSleepDuration: Float? = null,
    val lastAsrmScore: Int? = null
)
