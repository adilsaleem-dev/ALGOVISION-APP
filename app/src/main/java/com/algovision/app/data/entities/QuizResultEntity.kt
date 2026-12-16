package com.algovision.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mode: String,
    val category: String,
    val score: Int,
    val totalQuestions: Int,
    val timestamp: Long
)
