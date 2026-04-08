package com.example.tasks.utils

import org.junit.Test
import org.junit.Assert.*
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

class DateUtilsTest {

    private val systemZone = ZoneId.systemDefault()

    @Test
    fun timestampToLocalDateTime_ShouldReturnCorrectDateTime() {

        val expectedDateTime = LocalDateTime.of(2026, 4, 8, 12, 6, 40)
        val timeStamp = expectedDateTime.atZone(systemZone).toEpochSecond()

        val actualDateTime = DateUtils.timestampToLocalDateTime(timeStamp)

        assertEquals(expectedDateTime, actualDateTime)
    }

    @Test
    fun getStartOfDay_ShouldReturnSameStamp_IfZeroTime() {

        val expectedDateTime = LocalDateTime.of(2026, 4, 8, 0, 0, 0)
        val timestamp = expectedDateTime.atZone(systemZone).toEpochSecond()

        val result = DateUtils.getStartOfDay(timestamp)

        assertEquals(timestamp, result)
    }

    @Test
    fun formatTime_ShouldReturnCorrectTime() {

        val dateTime = LocalDateTime.of(2026, 4, 8, 12, 6, 40)
        val timestamp = dateTime.atZone(systemZone).toEpochSecond()

        val result = DateUtils.formatTime(timestamp)

        assertEquals("12:06", result)
    }

    @Test
    fun formatDate_ShouldReturnCorrectDate() {

        val dateTime = LocalDateTime.of(2026, 4, 8, 12, 6, 40)
        val timestamp = dateTime.atZone(systemZone).toEpochSecond()

        val result = DateUtils.formatDate(timestamp)

        assertEquals("08.04.2026", result)
    }

    @Test
    fun getStartOfDay_ShouldReturnStartOfDay_ForAnyTimestamp() {

        val midDay = LocalDateTime.of(2026, 4, 8, 14, 30, 15)
        val midDayTimestamp = midDay.atZone(systemZone).toEpochSecond()

        val startOfDay = DateUtils.getStartOfDay(midDayTimestamp)

        val expectedStart = LocalDateTime.of(2026, 4, 8, 0, 0, 0)
        val expectedTimestamp = expectedStart.atZone(systemZone).toEpochSecond()

        assertEquals(expectedTimestamp, startOfDay)
    }

    @Test
    fun getEndOfDay_ShouldReturnEndOfDay_ForAnyTimestamp() {

        val midDay = LocalDateTime.of(2026, 4, 8, 14, 30, 15)
        val midDayTimestamp = midDay.atZone(systemZone).toEpochSecond()

        val endOfDay = DateUtils.getEndOfDay(midDayTimestamp)

        val expectedEnd = LocalDateTime.of(2026, 4, 8, 23, 59, 59)
        val expectedTimestamp = expectedEnd.atZone(systemZone).toEpochSecond()

        assertEquals(expectedTimestamp, endOfDay)
    }
}