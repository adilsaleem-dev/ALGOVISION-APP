package com.algovision.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.algovision.app.data.dao.AlgorithmActivityDao
import com.algovision.app.data.dao.QuizResultDao
import com.algovision.app.data.dao.UserPreferencesDao
import com.algovision.app.data.entities.AlgorithmActivityEntity
import com.algovision.app.data.entities.QuizResultEntity
import com.algovision.app.data.entities.UserPreferencesEntity

@Database(
    entities = [
        AlgorithmActivityEntity::class,
        QuizResultEntity::class,
        UserPreferencesEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AlgoVisionDatabase : RoomDatabase() {
    abstract fun algorithmActivityDao(): AlgorithmActivityDao
    abstract fun quizResultDao(): QuizResultDao
    abstract fun userPreferencesDao(): UserPreferencesDao

    companion object {
        @Volatile
        private var INSTANCE: AlgoVisionDatabase? = null

        fun getInstance(context: Context): AlgoVisionDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AlgoVisionDatabase::class.java,
                    "algovision.db"
                ).build().also { INSTANCE = it }
            }
    }
}
