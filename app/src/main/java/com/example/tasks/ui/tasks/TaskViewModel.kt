package com.example.tasks.ui.tasks

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasks.data.local.entity.TaskEntity
import com.example.tasks.data.repository.TaskRepository
import com.example.tasks.utils.DateUtils.getEndOfDay
import com.example.tasks.utils.DateUtils.getStartOfDay
import kotlinx.coroutines.launch

class TasksViewModel(private val repository: TaskRepository) : ViewModel() {

    private val _tasksForSelectedDay = MutableLiveData<List<TaskEntity>>()
    val tasksForSelectedDay: LiveData<List<TaskEntity>> = _tasksForSelectedDay

    private val _selectedDateTimestamp = MutableLiveData<Long>()
    val selectedDateTimestamp: LiveData<Long> = _selectedDateTimestamp

    fun loadInitialData() {
        viewModelScope.launch {
            repository.loadInitialData()
        }
    }

    fun loadTasksForDay(timestamp: Long) {
        _selectedDateTimestamp.value = timestamp
        viewModelScope.launch {
            val startOfDay = getStartOfDay(timestamp)
            val endOfDay = getEndOfDay(timestamp)
            val tasks = repository.getTasksForDay(startOfDay, endOfDay)
            _tasksForSelectedDay.value = tasks.sortedBy { it.dateStart }
        }
    }

}

class TasksViewModelFactory(private val repository: TaskRepository) :
    androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TasksViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TasksViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}