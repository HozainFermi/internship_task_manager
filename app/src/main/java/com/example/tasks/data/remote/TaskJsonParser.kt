package com.example.tasks.data.remote

import android.content.Context
import com.example.tasks.data.local.entity.TaskEntity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object TaskJsonParser {

    fun parserTasksFromAssets(context: Context): List<TaskEntity>{
        val jsonString = context.assets.open("tasks.json")
            .bufferedReader().use { it.readText() }

        val tasksJson = Gson().fromJson<List<TaskJson>>(
            jsonString,
            object : TypeToken<List<TaskJson>>(){}.type
        )

        return tasksJson.map { json ->
            TaskEntity(
                id = json.id,
                dateStart = json.dateStart,
                dateFinish = json.dateFinish,
                name = json.name,
                description = json.description,
            )
        }

    }
}