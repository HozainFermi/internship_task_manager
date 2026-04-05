package com.example.tasks.utils

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object DateUtils {

    fun timestampToLocalDateTime(timestamp:Long): LocalDateTime {
        return Instant.ofEpochSecond(timestamp)
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime()
    }

    fun getStartOfDay(timestamp: Long):Long{
        val localDateTime = timestampToLocalDateTime(timestamp)
        val startOfDay = localDateTime.withHour(0).withMinute(0).withSecond(0)
        return startOfDay.atZone(ZoneId.systemDefault()).toEpochSecond()
    }

    fun getEndOfDay(timestamp:Long):Long{
        val localDateTime = timestampToLocalDateTime(timestamp)
        val endOfDay = localDateTime.withHour(23).withMinute(59).withSecond(59)
        return endOfDay.atZone(ZoneId.systemDefault()).toEpochSecond()
    }

    fun formatTime(timestamp: Long): String {
        val time = timestampToLocalDateTime(timestamp)
        return time.format(DateTimeFormatter.ofPattern("HH:mm"))
    }

    fun formatDate(timestamp: Long): String {
        val date = timestampToLocalDateTime(timestamp)
        return date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
    }

    fun localDateToTimestamp(date: LocalDate): Long {
        return date.atStartOfDay(ZoneId.systemDefault()).toEpochSecond()
    }

    fun timestampToLocalDate(timestamp: Long): LocalDate {
        return Instant.ofEpochSecond(timestamp)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
    }

    fun formatDateTime(timestamp: Long): String {
        return "${formatDate(timestamp)} ${formatTime(timestamp)}"
    }

}