package com.slcatwujian.lztools.tools.calculator.logic

import com.slcatwujian.lztools.tools.calculator.models.DateCalculationResult
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.time.DayOfWeek
import java.util.*

object DateCalculations {
    
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    
    fun calculateDateDifference(startDate: String, endDate: String): DateCalculationResult {
        try {
            val start = LocalDate.parse(startDate, dateFormatter)
            val end = LocalDate.parse(endDate, dateFormatter)
            
            val period = Period.between(start, end)
            val totalDays = ChronoUnit.DAYS.between(start, end)
            
            return DateCalculationResult(
                years = kotlin.math.abs(period.years),
                months = kotlin.math.abs(period.months),
                days = kotlin.math.abs(period.days),
                totalDays = kotlin.math.abs(totalDays)
            )
        } catch (e: Exception) {
            throw IllegalArgumentException("日期格式错误，请使用 yyyy-MM-dd 格式")
        }
    }
    
    fun addDaysToDate(dateString: String, days: Int): String {
        try {
            val date = LocalDate.parse(dateString, dateFormatter)
            val newDate = date.plusDays(days.toLong())
            return newDate.format(dateFormatter)
        } catch (e: Exception) {
            throw IllegalArgumentException("日期格式错误，请使用 yyyy-MM-dd 格式")
        }
    }
    
    fun addMonthsToDate(dateString: String, months: Int): String {
        try {
            val date = LocalDate.parse(dateString, dateFormatter)
            val newDate = date.plusMonths(months.toLong())
            return newDate.format(dateFormatter)
        } catch (e: Exception) {
            throw IllegalArgumentException("日期格式错误，请使用 yyyy-MM-dd 格式")
        }
    }
    
    fun addYearsToDate(dateString: String, years: Int): String {
        try {
            val date = LocalDate.parse(dateString, dateFormatter)
            val newDate = date.plusYears(years.toLong())
            return newDate.format(dateFormatter)
        } catch (e: Exception) {
            throw IllegalArgumentException("日期格式错误，请使用 yyyy-MM-dd 格式")
        }
    }
    
    fun getDayOfWeek(dateString: String): String {
        try {
            val date = LocalDate.parse(dateString, dateFormatter)
            return when (date.dayOfWeek) {
                DayOfWeek.MONDAY -> "星期一"
                DayOfWeek.TUESDAY -> "星期二"
                DayOfWeek.WEDNESDAY -> "星期三"
                DayOfWeek.THURSDAY -> "星期四"
                DayOfWeek.FRIDAY -> "星期五"
                DayOfWeek.SATURDAY -> "星期六"
                DayOfWeek.SUNDAY -> "星期日"
            }
        } catch (e: Exception) {
            throw IllegalArgumentException("日期格式错误，请使用 yyyy-MM-dd 格式")
        }
    }
    
    fun calculateWorkdays(startDate: String, endDate: String): Int {
        try {
            val start = LocalDate.parse(startDate, dateFormatter)
            val end = LocalDate.parse(endDate, dateFormatter)
            
            var workdays = 0
            var current = start
            
            while (!current.isAfter(end)) {
                if (current.dayOfWeek != DayOfWeek.SATURDAY && current.dayOfWeek != DayOfWeek.SUNDAY) {
                    workdays++
                }
                current = current.plusDays(1)
            }
            
            return workdays
        } catch (e: Exception) {
            throw IllegalArgumentException("日期格式错误，请使用 yyyy-MM-dd 格式")
        }
    }
    
    fun isLeapYear(year: Int): Boolean {
        return LocalDate.of(year, 1, 1).isLeapYear
    }
    
    fun getDaysInMonth(year: Int, month: Int): Int {
        return LocalDate.of(year, month, 1).lengthOfMonth()
    }
    
    fun getDaysInYear(year: Int): Int {
        return LocalDate.of(year, 1, 1).lengthOfYear()
    }
    
    fun getCurrentDate(): String {
        return LocalDate.now().format(dateFormatter)
    }
    
    fun formatDateWithWeekday(dateString: String): String {
        try {
            val date = LocalDate.parse(dateString, dateFormatter)
            val weekday = getDayOfWeek(dateString)
            return "$dateString ($weekday)"
        } catch (e: Exception) {
            return dateString
        }
    }
}