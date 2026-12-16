package com.algovision.app

import android.app.Application
import com.algovision.app.data.local.AlgoVisionDatabase
import com.algovision.app.data.repository.LearningRepository
import com.algovision.app.data.repository.RoomLearningRepository

class AlgoVisionApplication : Application() {
    val database: AlgoVisionDatabase by lazy { AlgoVisionDatabase.getInstance(this) }
    val learningRepository: LearningRepository by lazy {
        RoomLearningRepository(
            activityDao = database.algorithmActivityDao(),
            quizDao = database.quizResultDao(),
            prefsDao = database.userPreferencesDao()
        )
    }
}
