package com.algovision.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "algorithm_activity")
data class AlgorithmActivityEntity(
    @PrimaryKey val algorithmId: String,
    val title: String,
    val categoryId: String,
    val lastAccessedAt: Long,
    val isBookmarked: Boolean = false,
    val isCompleted: Boolean = false,
    val viewCount: Int = 1
)
