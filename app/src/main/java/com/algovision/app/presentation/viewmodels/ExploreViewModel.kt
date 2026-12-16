package com.algovision.app.presentation.viewmodels

import androidx.lifecycle.ViewModel
import com.algovision.app.data.local.AlgorithmCatalog
import com.algovision.app.domain.model.AlgorithmCategory
import com.algovision.app.domain.model.AlgorithmDefinition
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ExploreUiState(
    val query: String = "",
    val selectedCategory: AlgorithmCategory? = null,
    val algorithms: List<AlgorithmDefinition> = AlgorithmCatalog.allAlgorithms
)

class ExploreViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    fun updateQuery(query: String) {
        _uiState.update { state ->
            state.copy(
                query = query,
                algorithms = filter(query, state.selectedCategory)
            )
        }
    }

    fun selectCategory(category: AlgorithmCategory?) {
        _uiState.update { state ->
            state.copy(
                selectedCategory = category,
                algorithms = filter(state.query, category)
            )
        }
    }

    private fun filter(query: String, category: AlgorithmCategory?): List<AlgorithmDefinition> {
        val q = query.trim().lowercase()
        return AlgorithmCatalog.allAlgorithms.filter { algo ->
            val matchesCategory = category == null || algo.category == category
            val matchesQuery = q.isEmpty() ||
                algo.title.lowercase().contains(q) ||
                algo.shortSummary.lowercase().contains(q) ||
                algo.category.title.lowercase().contains(q)
            matchesCategory && matchesQuery
        }
    }
}
