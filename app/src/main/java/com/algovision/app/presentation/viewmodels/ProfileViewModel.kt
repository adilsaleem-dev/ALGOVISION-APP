package com.algovision.app.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.algovision.app.data.entities.AlgorithmActivityEntity
import com.algovision.app.data.entities.QuizResultEntity
import com.algovision.app.data.entities.UserPreferencesEntity
import com.algovision.app.data.local.AlgorithmCatalog
import com.algovision.app.data.repository.LearningRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val completedTopics: List<AlgorithmActivityEntity> = emptyList(),
    val bookmarkedTopics: List<AlgorithmActivityEntity> = emptyList(),
    val quizHistory: List<QuizResultEntity> = emptyList(),
    val preferences: UserPreferencesEntity = UserPreferencesEntity(),
    val totalCatalogTopics: Int = AlgorithmCatalog.allAlgorithms.size
)

class ProfileViewModel(
    private val repository: LearningRepository
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        repository.observeCompleted(),
        repository.observeBookmarked(),
        repository.observeQuizResults(),
        repository.observePreferences()
    ) { completed, bookmarked, quizzes, prefs ->
        ProfileUiState(
            completedTopics = completed,
            bookmarkedTopics = bookmarked,
            quizHistory = quizzes,
            preferences = prefs,
            totalCatalogTopics = AlgorithmCatalog.allAlgorithms.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState()
    )

    fun setDefaultSpeed(speed: Float) {
        viewModelScope.launch {
            repository.updatePreferences(uiState.value.preferences.copy(defaultSpeedMultiplier = speed))
        }
    }

    fun setShowMemory(show: Boolean) {
        viewModelScope.launch {
            repository.updatePreferences(uiState.value.preferences.copy(showSimulatedMemory = show))
        }
    }

    fun setShowLineNumbers(show: Boolean) {
        viewModelScope.launch {
            repository.updatePreferences(uiState.value.preferences.copy(showLineNumbers = show))
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
        }
    }
}
