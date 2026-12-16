package com.algovision.app.data.repository

import com.algovision.app.data.dao.AlgorithmActivityDao
import com.algovision.app.data.dao.QuizResultDao
import com.algovision.app.data.dao.UserPreferencesDao
import com.algovision.app.data.entities.AlgorithmActivityEntity
import com.algovision.app.data.entities.QuizResultEntity
import com.algovision.app.data.entities.UserPreferencesEntity
import com.algovision.app.domain.model.AlgorithmDefinition
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface LearningRepository {
    fun observeAllActivity(): Flow<List<AlgorithmActivityEntity>>
    fun observeRecent(limit: Int = 6): Flow<List<AlgorithmActivityEntity>>
    fun observeBookmarked(): Flow<List<AlgorithmActivityEntity>>
    fun observeCompleted(): Flow<List<AlgorithmActivityEntity>>
    fun observeQuizResults(): Flow<List<QuizResultEntity>>
    fun observePreferences(): Flow<UserPreferencesEntity>

    suspend fun recordAlgorithmOpened(definition: AlgorithmDefinition)
    suspend fun toggleBookmark(definition: AlgorithmDefinition)
    suspend fun toggleCompleted(definition: AlgorithmDefinition)
    suspend fun saveQuizResult(mode: String, category: String, score: Int, totalQuestions: Int)
    suspend fun updatePreferences(prefs: UserPreferencesEntity)
    suspend fun resetAllProgress()
}

class RoomLearningRepository(
    private val activityDao: AlgorithmActivityDao,
    private val quizDao: QuizResultDao,
    private val prefsDao: UserPreferencesDao
) : LearningRepository {

    override fun observeAllActivity(): Flow<List<AlgorithmActivityEntity>> = activityDao.observeAll()
    override fun observeRecent(limit: Int): Flow<List<AlgorithmActivityEntity>> = activityDao.observeRecent(limit)
    override fun observeBookmarked(): Flow<List<AlgorithmActivityEntity>> = activityDao.observeBookmarked()
    override fun observeCompleted(): Flow<List<AlgorithmActivityEntity>> = activityDao.observeCompleted()
    override fun observeQuizResults(): Flow<List<QuizResultEntity>> = quizDao.observeAll()

    override fun observePreferences(): Flow<UserPreferencesEntity> =
        prefsDao.observePreferences().map { it ?: UserPreferencesEntity() }

    override suspend fun recordAlgorithmOpened(definition: AlgorithmDefinition) {
        val existing = activityDao.getById(definition.id)
        val now = System.currentTimeMillis()
        activityDao.upsert(
            AlgorithmActivityEntity(
                algorithmId = definition.id,
                title = definition.title,
                categoryId = definition.category.id,
                lastAccessedAt = now,
                isBookmarked = existing?.isBookmarked ?: false,
                isCompleted = existing?.isCompleted ?: false,
                viewCount = (existing?.viewCount ?: 0) + 1
            )
        )
    }

    override suspend fun toggleBookmark(definition: AlgorithmDefinition) {
        val existing = activityDao.getById(definition.id)
        val now = System.currentTimeMillis()
        activityDao.upsert(
            AlgorithmActivityEntity(
                algorithmId = definition.id,
                title = definition.title,
                categoryId = definition.category.id,
                lastAccessedAt = existing?.lastAccessedAt ?: now,
                isBookmarked = !(existing?.isBookmarked ?: false),
                isCompleted = existing?.isCompleted ?: false,
                viewCount = existing?.viewCount ?: 1
            )
        )
    }

    override suspend fun toggleCompleted(definition: AlgorithmDefinition) {
        val existing = activityDao.getById(definition.id)
        val now = System.currentTimeMillis()
        activityDao.upsert(
            AlgorithmActivityEntity(
                algorithmId = definition.id,
                title = definition.title,
                categoryId = definition.category.id,
                lastAccessedAt = existing?.lastAccessedAt ?: now,
                isBookmarked = existing?.isBookmarked ?: false,
                isCompleted = !(existing?.isCompleted ?: false),
                viewCount = existing?.viewCount ?: 1
            )
        )
    }

    override suspend fun saveQuizResult(mode: String, category: String, score: Int, totalQuestions: Int) {
        quizDao.insert(
            QuizResultEntity(
                mode = mode,
                category = category,
                score = score,
                totalQuestions = totalQuestions,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    override suspend fun updatePreferences(prefs: UserPreferencesEntity) {
        prefsDao.upsert(prefs)
    }

    override suspend fun resetAllProgress() {
        activityDao.clearAll()
        quizDao.clearAll()
    }
}
