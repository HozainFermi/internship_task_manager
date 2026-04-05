package com.example.tasks.data.repository

import android.content.Context
import com.example.tasks.data.local.dao.TaskDao
import com.example.tasks.data.local.database.TaskDatabase
import com.example.tasks.data.local.entity.TaskEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.tasks.data.remote.TaskJsonParser
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val context: Context) {
    private val database: TaskDatabase = TaskDatabase.getInstance(context)
    private val taskDao : TaskDao = database.taskDao()

    suspend fun insertTask(task: TaskEntity) {
        withContext(Dispatchers.IO) {
            taskDao.insertTask(task)
        }
    }

    suspend fun updateTask(task: TaskEntity) {
        withContext(Dispatchers.IO) {
            taskDao.updateTask(task)
        }
    }

    suspend fun deleteTask(task: TaskEntity) {
        withContext(Dispatchers.IO) {
            taskDao.deleteTask(task)
        }
    }

    suspend fun getTaskById(taskId: Long): TaskEntity? {
        return withContext(Dispatchers.IO) {
            taskDao.getTaskById(taskId)
        }
    }


    suspend fun loadInitialData(){
        withContext(Dispatchers.IO){
            if(taskDao.getCount()==0){
                val tasks = TaskJsonParser.parserTasksFromAssets(context)
                taskDao.insertAll(tasks)
            }
        }
    }

    fun getAllTasks(): Flow<List<TaskEntity>> = taskDao.getAllTasks()

    suspend fun getTasksForDay(startOfDay: Long, endOfDay: Long): List<TaskEntity> {
        return withContext(Dispatchers.IO) {
            taskDao.getTasksForDay(startOfDay, endOfDay)
        }
    }

}