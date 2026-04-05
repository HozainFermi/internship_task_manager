package com.example.tasks.ui.taskedit

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasks.data.local.entity.TaskEntity
import com.example.tasks.data.repository.TaskRepository
import kotlinx.coroutines.launch

class TaskEditViewModel(
    private val repository: TaskRepository,
    private val taskId: Long?
) : ViewModel() {

    private val _task = MutableLiveData<TaskEntity?>()
    val task: LiveData<TaskEntity?> = _task

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        if (taskId != null && taskId != -1L) {
            loadTask()
        }
    }

    private fun loadTask() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val loadedTask = taskId?.let { repository.getTaskById(it) }
                _task.value = loadedTask
            } catch (e: Exception) {
                _error.value = "Ошибка загрузки задачи: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createTask(id: Long, dateStart: Long, dateFinish: Long, name: String, description: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val newTask = TaskEntity(
                    id = id,
                    dateStart = dateStart,
                    dateFinish = dateFinish,
                    name = name,
                    description = description
                )
                repository.insertTask(newTask)
                _task.value = newTask
            } catch (e: Exception) {
                _error.value = "Ошибка создания задачи: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateTask(id: Long, dateStart: Long, dateFinish: Long, name: String, description: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val updatedTask = TaskEntity(
                    id = id,
                    dateStart = dateStart,
                    dateFinish = dateFinish,
                    name = name,
                    description = description
                )
                repository.updateTask(updatedTask)
                _task.value = updatedTask
            } catch (e: Exception) {
                _error.value = "Ошибка обновления задачи: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val taskToDelete = repository.getTaskById(taskId)
                taskToDelete?.let {
                    repository.deleteTask(it)
                    _task.value = null
                }
            } catch (e: Exception) {
                _error.value = "Ошибка удаления задачи: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}

class TaskEditViewModelFactory(
    private val repository: TaskRepository,
    private val taskId: Long?
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskEditViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskEditViewModel(repository, taskId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}