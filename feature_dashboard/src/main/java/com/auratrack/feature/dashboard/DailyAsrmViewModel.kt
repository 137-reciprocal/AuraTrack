package com.auratrack.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.auratrack.domain.model.AsrmEntry
import com.auratrack.domain.repository.PatternAnalysisRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/**
 * ViewModel for ASRM survey screen.
 */
@HiltViewModel
class DailyAsrmViewModel @Inject constructor(
    private val patternAnalysisRepository: PatternAnalysisRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AsrmUiState())
    val uiState: StateFlow<AsrmUiState> = _uiState.asStateFlow()

    fun updateMoodScore(score: Int) {
        _uiState.value = _uiState.value.copy(moodScore = score)
    }

    fun updateSelfConfidenceScore(score: Int) {
        _uiState.value = _uiState.value.copy(selfConfidenceScore = score)
    }

    fun updateSleepScore(score: Int) {
        _uiState.value = _uiState.value.copy(sleepScore = score)
    }

    fun updateSpeechScore(score: Int) {
        _uiState.value = _uiState.value.copy(speechScore = score)
    }

    fun updateActivityScore(score: Int) {
        _uiState.value = _uiState.value.copy(activityScore = score)
    }

    fun saveEntry() {
        val state = _uiState.value
        if (!state.canSave) return

        viewModelScope.launch {
            val entry = AsrmEntry(
                date = LocalDate.now(),
                moodScore = state.moodScore!!,
                selfConfidenceScore = state.selfConfidenceScore!!,
                sleepScore = state.sleepScore!!,
                speechScore = state.speechScore!!,
                activityScore = state.activityScore!!
            )

            patternAnalysisRepository.saveAsrmEntry(entry)
        }
    }
}

data class AsrmUiState(
    val moodScore: Int? = null,
    val selfConfidenceScore: Int? = null,
    val sleepScore: Int? = null,
    val speechScore: Int? = null,
    val activityScore: Int? = null
) {
    val canSave: Boolean
        get() = moodScore != null &&
                selfConfidenceScore != null &&
                sleepScore != null &&
                speechScore != null &&
                activityScore != null
}
