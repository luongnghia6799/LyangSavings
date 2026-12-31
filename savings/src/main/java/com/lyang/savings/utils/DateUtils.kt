package com.lyang.savings.utils

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit

object DateUtils {
    private fun zone(): ZoneId = ZoneId.systemDefault()

    fun toLocalDate(millis: Long): LocalDate {
        return Instant.ofEpochMilli(millis).atZone(zone()).toLocalDate()
    }

    fun startOfDayMillis(date: LocalDate): Long {
        return date.atStartOfDay(zone()).toInstant().toEpochMilli()
    }

    fun startOfDayMillis(millis: Long): Long {
        return startOfDayMillis(toLocalDate(millis))
    }

    /**
     * Material3 DatePicker returns UTC midnight millis for the picked calendar date.
     * Convert via ZoneOffset.UTC to LocalDate first, then to local start-of-day millis.
     */
    fun fromUtcPickerMillis(utcMillis: Long): Long {
        val pickedDate = Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()
        return startOfDayMillis(pickedDate)
    }

    fun todayStartMillis(): Long = startOfDayMillis(LocalDate.now(zone()))

    fun addMonthsStartOfDay(depositMillis: Long, months: Int): Long {
        val depositDate = toLocalDate(depositMillis)
        return startOfDayMillis(depositDate.plusMonths(months.toLong()))
    }

    /**
     * Calendar days remaining from today until maturity date (ignores time-of-day).
     * Tomorrow = 1 day, Today = 0 days, Past = negative.
     */
    fun remainingDaysUntil(maturityMillis: Long): Long {
        val today = LocalDate.now(zone())
        val maturity = toLocalDate(maturityMillis)
        return ChronoUnit.DAYS.between(today, maturity)
    }

    fun isMatured(maturityMillis: Long): Boolean {
        return remainingDaysUntil(maturityMillis) <= 0L
    }

    fun calculateDayProgress(depositMillis: Long, maturityMillis: Long): Float {
        val deposit = toLocalDate(depositMillis)
        val maturity = toLocalDate(maturityMillis)
        val today = LocalDate.now(zone())
        val totalDays = ChronoUnit.DAYS.between(deposit, maturity).coerceAtLeast(1L)
        val elapsedDays = ChronoUnit.DAYS.between(deposit, today).coerceIn(0L, totalDays)
        return (elapsedDays.toFloat() / totalDays.toFloat()).coerceIn(0f, 1f)
    }
}
