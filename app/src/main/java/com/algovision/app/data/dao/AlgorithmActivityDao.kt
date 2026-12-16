package com.algovision.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.algovision.app.data.entities.AlgorithmActivityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AlgorithmActivityDao {
    @Query("SELECT * FROM algorithm_activity ORDER BY lastAccessedAt DESC")
    fun observeAll(): Flow<List<AlgorithmActivityEntity>>

    @Query("SELECT * FROM algorithm_activity ORDER BY lastAccessedAt DESC LIMIT :limit")
    fun observeRecent(limit: Int = 6): Flow<List<AlgorithmActivityEntity>>

    @Query("SELECT * FROM algorithm_activity WHERE isBookmarked = 1 ORDER BY lastAccessedAt DESC")
    fun observeBookmarked(): Flow<List<AlgorithmActivityEntity>>

    @Query("SELECT * FROM algorithm_activity WHERE isCompleted = 1 ORDER BY lastAccessedAt DESC")
    fun observeCompleted(): Flow<List<AlgorithmActivityEntity>>

    @Query("SELECT * FROM algorithm_activity WHERE algorithmId = :id LIMIT 1")
    suspend fun getById(id: String): AlgorithmActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AlgorithmActivityEntity)

    @Query("DELETE FROM algorithm_activity")
    suspend fun clearAll()
}
