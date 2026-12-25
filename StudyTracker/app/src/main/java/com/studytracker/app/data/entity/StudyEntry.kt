package com.studytracker.app.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "study_entries",
    indices = [Index(value = ["date", "course", "stage"], unique = true)]
)
data class StudyEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,          // yyyy-MM-dd
    val course: String,        // thermo | balance | chem
    val stage: String,         // trailer | main | recap | shortstory
    val completed: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
