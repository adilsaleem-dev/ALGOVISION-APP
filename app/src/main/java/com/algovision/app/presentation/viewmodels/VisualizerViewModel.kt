package com.algovision.app.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.algovision.app.domain.engine.AlgorithmRunner
import com.algovision.app.domain.model.ExecutionResult
import com.algovision.app.domain.model.ExecutionStep
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VisualizerUiState(
    val algorithmId: String = "",
    val title: String = "",
    val cppCode: List<String> = emptyList(),
    val steps: List<ExecutionStep> = emptyList(),
    val currentIndex: Int = 0,
    val isPlaying: Boolean = false,
    val speedMultiplier: Float = 1.0f
) {
    val currentStep: ExecutionStep?
        get() = steps.getOrNull(currentIndex)

    val totalSteps: Int
        get() = steps.size

    val canStepBack: Boolean
        get() = currentIndex > 0

    val canStepForward: Boolean
        get() = currentIndex < steps.lastIndex

    val progress: Float
        get() = if (steps.size <= 1) 1f else currentIndex.toFloat() / (steps.size - 1).toFloat()
}

class VisualizerViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(VisualizerUiState())
    val uiState: StateFlow<VisualizerUiState> = _uiState.asStateFlow()

    private var playbackJob: Job? = null

    fun loadAlgorithm(algorithmId: String, initialSpeed: Float = 1.0f) {
        if (_uiState.value.algorithmId == algorithmId && _uiState.value.steps.isNotEmpty()) return
        val result = AlgorithmRunner.runDefault(algorithmId)
        loadExecutionResult(result, initialSpeed)
    }

    fun loadExecutionResult(result: ExecutionResult, initialSpeed: Float = _uiState.value.speedMultiplier) {
        pause()
        _uiState.value = VisualizerUiState(
            algorithmId = result.algorithmId,
            title = result.title,
            cppCode = result.cppCode,
            steps = result.steps,
            currentIndex = 0,
            isPlaying = false,
            speedMultiplier = initialSpeed
        )
    }

    fun togglePlayPause() {
        if (_uiState.value.isPlaying) {
            pause()
        } else {
            play()
        }
    }

    fun play() {
        val state = _uiState.value
        if (state.steps.isEmpty()) return
        if (state.currentIndex >= state.steps.lastIndex) {
            _uiState.update { it.copy(currentIndex = 0) }
        }
        playbackJob?.cancel()
        _uiState.update { it.copy(isPlaying = true) }
        playbackJob = viewModelScope.launch {
            while (true) {
                val curr = _uiState.value
                if (!curr.isPlaying || curr.currentIndex >= curr.steps.lastIndex) {
                    _uiState.update { it.copy(isPlaying = false) }
                    break
                }
                val delayMs = (950L / curr.speedMultiplier).toLong().coerceIn(220L, 2200L)
                delay(delayMs)
                _uiState.update { latest ->
                    if (!latest.isPlaying || latest.currentIndex >= latest.steps.lastIndex) {
                        latest.copy(isPlaying = false)
                    } else {
                        latest.copy(currentIndex = latest.currentIndex + 1)
                    }
                }
            }
        }
    }

    fun pause() {
        playbackJob?.cancel()
        playbackJob = null
        _uiState.update { it.copy(isPlaying = false) }
    }

    fun nextStep() {
        pause()
        _uiState.update { state ->
            if (state.currentIndex < state.steps.lastIndex) {
                state.copy(currentIndex = state.currentIndex + 1)
            } else {
                state
            }
        }
    }

    fun previousStep() {
        pause()
        _uiState.update { state ->
            if (state.currentIndex > 0) {
                state.copy(currentIndex = state.currentIndex - 1)
            } else {
                state
            }
        }
    }

    fun reset() {
        pause()
        _uiState.update { it.copy(currentIndex = 0) }
    }

    fun setSpeed(speed: Float) {
        _uiState.update { it.copy(speedMultiplier = speed) }
    }

    override fun onCleared() {
        super.onCleared()
        playbackJob?.cancel()
    }
}
