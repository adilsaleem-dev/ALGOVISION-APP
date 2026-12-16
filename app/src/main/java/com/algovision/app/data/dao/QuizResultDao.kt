package com.algovision.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.algovision.app.data.entities.QuizResultEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizResultDao {
    @Query("SELECT * FROM quiz_results ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<QuizResultEntity>>

    @Insert
    suspend fun insert(result: QuizResultEntity)

    @Query("DELETE FROM quiz_results")
    suspend fun clearAll()
}
