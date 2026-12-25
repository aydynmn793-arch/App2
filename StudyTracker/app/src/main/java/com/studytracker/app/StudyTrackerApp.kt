package com.studytracker.app

import android.app.Application
import com.studytracker.app.data.repository.StudyRepository

class StudyTrackerApp : Application() {
    lateinit var repository: StudyRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = StudyRepository(this)
    }
}
