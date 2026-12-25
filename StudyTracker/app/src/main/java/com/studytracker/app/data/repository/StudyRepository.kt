package com.studytracker.app.data.repository

import android.content.Context
import com.studytracker.app.data.AppDatabase
import com.studytracker.app.data.entity.StudyEntry
import com.studytracker.app.utils.Course
import com.studytracker.app.utils.CourseProgress
import com.studytracker.app.utils.DayProgress
import com.studytracker.app.utils.Stage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class StudyRepository(context: Context) {

    private val dao = AppDatabase.getInstance(context).studyDao()
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun today(): String = LocalDate.now().format(dateFormatter)

    fun getEntriesForDate(date: String): Flow<List<StudyEntry>> = dao.getEntriesForDate(date)

    fun getAllDates(): Flow<List<String>> = dao.getAllDates()

    suspend fun getDayProgress(date: String): DayProgress {
        ensureEntriesExist(date)
        val entries = dao.getEntriesForDateOnce(date)
        val completedMap = entries
            .filter { it.completed }
            .groupBy { it.course }
            .mapValues { (_, list) -> list.map { it.stage }.toSet() }

        val courses = Course.all.map { course ->
            CourseProgress(
                course = course,
                completedStages = completedMap[course.id] ?: emptySet(),
                totalStages = course.stages.size
            )
        }
        return DayProgress(date = date, courses = courses)
    }

    fun observeDayProgress(date: String): Flow<DayProgress> {
        return dao.getEntriesForDate(date).map { entries ->
            val completedMap = entries
                .filter { it.completed }
                .groupBy { it.course }
                .mapValues { (_, list) -> list.map { it.stage }.toSet() }

            val courses = Course.all.map { course ->
                CourseProgress(
                    course = course,
                    completedStages = completedMap[course.id] ?: emptySet(),
                    totalStages = course.stages.size
                )
            }
            DayProgress(date = date, courses = courses)
        }
    }

    private suspend fun ensureEntriesExist(date: String) {
        val existing = dao.getEntriesForDateOnce(date)
        if (existing.isNotEmpty()) return

        Course.all.forEach { course ->
            course.stages.forEach { stage ->
                dao.insert(
                    StudyEntry(
                        date = date,
                        course = course.id,
                        stage = stage.id,
                        completed = false
                    )
                )
            }
        }
    }

    suspend fun toggleStage(date: String, courseId: String, stageId: String): Boolean {
        ensureEntriesExist(date)
        val entry = dao.getEntry(date, courseId, stageId)
            ?: return false

        val newValue = !entry.completed
        dao.update(
            entry.copy(
                completed = newValue,
                updatedAt = System.currentTimeMillis()
            )
        )
        return newValue
    }

    suspend fun setStage(date: String, courseId: String, stageId: String, completed: Boolean) {
        ensureEntriesExist(date)
        val entry = dao.getEntry(date, courseId, stageId)
        if (entry != null) {
            dao.update(
                entry.copy(
                    completed = completed,
                    updatedAt = System.currentTimeMillis()
                )
            )
        } else {
            dao.insert(
                StudyEntry(
                    date = date,
                    course = courseId,
                    stage = stageId,
                    completed = completed
                )
            )
        }
    }
}
