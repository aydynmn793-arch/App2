package com.studytracker.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.studytracker.app.data.entity.StudyEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {

    @Query("SELECT * FROM study_entries WHERE date = :date")
    fun getEntriesForDate(date: String): Flow<List<StudyEntry>>

    @Query("SELECT * FROM study_entries WHERE date = :date")
    suspend fun getEntriesForDateOnce(date: String): List<StudyEntry>

    @Query("SELECT DISTINCT date FROM study_entries ORDER BY date DESC")
    fun getAllDates(): Flow<List<String>>

    @Query("SELECT * FROM study_entries WHERE date = :date AND course = :course AND stage = :stage LIMIT 1")
    suspend fun getEntry(date: String, course: String, stage: String): StudyEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: StudyEntry): Long

    @Update
    suspend fun update(entry: StudyEntry)

    @Query("DELETE FROM study_entries WHERE date = :date")
    suspend fun deleteDate(date: String)

    @Query("SELECT COUNT(*) FROM study_entries WHERE date = :date AND completed = 1")
    suspend fun countCompleted(date: String): Int

    @Query("SELECT COUNT(*) FROM study_entries WHERE date = :date")
    suspend fun countTotal(date: String): Int
}
