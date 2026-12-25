package com.studytracker.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.studytracker.app.StudyTrackerApp
import com.studytracker.app.utils.DayProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StudyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as StudyTrackerApp).repository

    private val _todayProgress = MutableStateFlow<DayProgress?>(null)
    val todayProgress: StateFlow<DayProgress?> = _todayProgress.asStateFlow()

    private val _selectedDateProgress = MutableStateFlow<DayProgress?>(null)
    val selectedDateProgress: StateFlow<DayProgress?> = _selectedDateProgress.asStateFlow()

    private val _allDates = MutableStateFlow<List<String>>(emptyList())
    val allDates: StateFlow<List<String>> = _allDates.asStateFlow()

    private val _selectedDate = MutableStateFlow(repository.today())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    init {
        loadToday()
        observeDates()
    }

    fun loadToday() {
        viewModelScope.launch {
            val today = repository.today()
            _selectedDate.value = today
            repository.observeDayProgress(today).collect { progress ->
                _todayProgress.value = progress
                if (_selectedDate.value == today) {
                    _selectedDateProgress.value = progress
                }
            }
        }
    }

    private fun observeDates() {
        viewModelScope.launch {
            repository.getAllDates().collect { dates ->
                val today = repository.today()
                val list = if (today !in dates) listOf(today) + dates else dates
                _allDates.value = list.distinct().sortedDescending()
            }
        }
    }

    fun selectDate(date: String) {
        _selectedDate.value = date
        viewModelScope.launch {
            val progress = repository.getDayProgress(date)
            _selectedDateProgress.value = progress
        }
    }

    fun toggleStage(date: String, courseId: String, stageId: String) {
        viewModelScope.launch {
            repository.toggleStage(date, courseId, stageId)
            // Refresh selected
            val progress = repository.getDayProgress(date)
            _selectedDateProgress.value = progress
            if (date == repository.today()) {
                _todayProgress.value = progress
            }
        }
    }

    fun refresh() {
        loadToday()
        selectDate(_selectedDate.value)
    }
}
