package com.algovision.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_preferences")
data class UserPreferencesEntity(
    @PrimaryKey val id: Int = 1,
    val defaultSpeedMultiplier: Float = 1.0f,
    val showSimulatedMemory: Boolean = true,
    val showLineNumbers: Boolean = true
)
