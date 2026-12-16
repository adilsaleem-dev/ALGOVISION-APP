package com.algovision.app.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.algovision.app.data.entities.AlgorithmActivityEntity
import com.algovision.app.data.entities.QuizResultEntity
import com.algovision.app.data.local.AlgorithmCatalog
import com.algovision.app.data.local.DailyChallenge
import com.algovision.app.data.local.DailyChallengeProvider
import com.algovision.app.data.repository.LearningRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val continueLearning: AlgorithmActivityEntity? = null,
    val recentlyViewed: List<AlgorithmActivityEntity> = emptyList(),
    val completedCount: Int = 0,
    val totalTopicsCount: Int = AlgorithmCatalog.allAlgorithms.size,
    val bookmarkedCount: Int = 0,
    val quizCount: Int = 0,
    val averageQuizPercent: Int? = null,
    val dailyChallenge: DailyChallenge = DailyChallengeProvider.todayChallenge()
)

class HomeViewModel(repository: LearningRepository) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeRecent(limit = 5),
        repository.observeCompleted(),
        repository.observeBookmarked(),
        repository.observeQuizResults()
    ) { recent, completed, bookmarked, quizzes: List<QuizResultEntity> ->
        val totalQ = quizzes.sumOf { it.totalQuestions }
        val totalScore = quizzes.sumOf { it.score }
        val avgPct = if (totalQ > 0) ((totalScore * 100.0) / totalQ).toInt() else null

        HomeUiState(
            continueLearning = recent.firstOrNull(),
            recentlyViewed = recent,
            completedCount = completed.size,
            totalTopicsCount = AlgorithmCatalog.allAlgorithms.size,
            bookmarkedCount = bookmarked.size,
            quizCount = quizzes.size,
            averageQuizPercent = avgPct,
            dailyChallenge = DailyChallengeProvider.todayChallenge()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )
}
