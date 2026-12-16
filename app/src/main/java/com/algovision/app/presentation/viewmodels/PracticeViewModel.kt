package com.algovision.app.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.algovision.app.data.local.PracticeMode
import com.algovision.app.data.local.PracticeQuestion
import com.algovision.app.data.local.PracticeQuestionBank
import com.algovision.app.data.repository.LearningRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PracticeUiState(
    val selectedMode: PracticeMode? = null,
    val questions: List<PracticeQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val isSubmitted: Boolean = false,
    val score: Int = 0,
    val isFinished: Boolean = false
) {
    val currentQuestion: PracticeQuestion?
        get() = questions.getOrNull(currentIndex)
}

class PracticeViewModel(
    private val repository: LearningRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PracticeUiState())
    val uiState: StateFlow<PracticeUiState> = _uiState.asStateFlow()

    fun startMode(mode: PracticeMode) {
        val qs = PracticeQuestionBank.questionsFor(mode)
        _uiState.value = PracticeUiState(
            selectedMode = mode,
            questions = qs,
            currentIndex = 0,
            selectedOption = null,
            isSubmitted = false,
            score = 0,
            isFinished = false
        )
    }

    fun selectOption(index: Int) {
        if (_uiState.value.isSubmitted) return
        _uiState.update { it.copy(selectedOption = index) }
    }

    fun submitAnswer() {
        val state = _uiState.value
        val q = state.currentQuestion ?: return
        val chosen = state.selectedOption ?: return
        if (state.isSubmitted) return
        val newScore = if (chosen == q.correctIndex) state.score + 1 else state.score
        _uiState.update { it.copy(isSubmitted = true, score = newScore) }
    }

    fun nextQuestion() {
        val state = _uiState.value
        if (state.currentIndex < state.questions.lastIndex) {
            _uiState.update {
                it.copy(
                    currentIndex = it.currentIndex + 1,
                    selectedOption = null,
                    isSubmitted = false
                )
            }
        } else {
            val mode = state.selectedMode ?: return
            _uiState.update { it.copy(isFinished = true) }
            viewModelScope.launch {
                repository.saveQuizResult(
                    mode = mode.title,
                    category = mode.name,
                    score = state.score,
                    totalQuestions = state.questions.size
                )
            }
        }
    }

    fun exitMode() {
        _uiState.value = PracticeUiState()
    }
}
