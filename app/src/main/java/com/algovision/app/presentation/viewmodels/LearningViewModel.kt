package com.algovision.app.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.algovision.app.data.local.AlgorithmCatalog
import com.algovision.app.data.repository.LearningRepository
import com.algovision.app.domain.model.AlgorithmDefinition
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class LearningUiState(
    val definition: AlgorithmDefinition? = null,
    val isBookmarked: Boolean = false,
    val isCompleted: Boolean = false,
    val relatedAlgorithms: List<AlgorithmDefinition> = emptyList()
)

class LearningViewModel(
    private val repository: LearningRepository
) : ViewModel() {

    private val currentAlgorithmId = MutableStateFlow<String?>(null)
    private val _uiState = MutableStateFlow(LearningUiState())
    val uiState: StateFlow<LearningUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                currentAlgorithmId,
                repository.observeAllActivity()
            ) { id, activities ->
                val def = id?.let { AlgorithmCatalog.byId(it) }
                val activity = activities.find { it.algorithmId == id }
                LearningUiState(
                    definition = def,
                    isBookmarked = activity?.isBookmarked ?: false,
                    isCompleted = activity?.isCompleted ?: false,
                    relatedAlgorithms = def?.relatedIds?.mapNotNull { AlgorithmCatalog.byId(it) } ?: emptyList()
                )
            }.collect { _uiState.value = it }
        }
    }

    fun loadAlgorithm(algorithmId: String) {
        if (currentAlgorithmId.value == algorithmId) return
        currentAlgorithmId.value = algorithmId
        val def = AlgorithmCatalog.byId(algorithmId) ?: return
        viewModelScope.launch {
            repository.recordAlgorithmOpened(def)
        }
    }

    fun toggleBookmark() {
        val def = _uiState.value.definition ?: return
        viewModelScope.launch { repository.toggleBookmark(def) }
    }

    fun toggleCompleted() {
        val def = _uiState.value.definition ?: return
        viewModelScope.launch { repository.toggleCompleted(def) }
    }
}
