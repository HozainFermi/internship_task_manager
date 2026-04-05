package com.example.tasks.data.remote

import com.google.gson.annotations.SerializedName

data class TaskJson(
    @SerializedName("id") val id: Long,
    @SerializedName("date_start") val dateStart: Long,
    @SerializedName("date_finish") val dateFinish: Long,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String
)