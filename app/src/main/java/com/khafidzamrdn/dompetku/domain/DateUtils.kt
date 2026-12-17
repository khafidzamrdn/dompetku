package com.khafidzamrdn.dompetku.domain

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset

object DateUtils {
    private val MONTH_SHORT = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des",
    )
    private val DAY_SHORT = arrayOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    fun monthShort(month: Int): String = MONTH_SHORT[month - 1]

    fun dayShort(date: LocalDate): String = DAY_SHORT[date.dayOfWeek.value - 1]

    fun formatDate(date: LocalDate): String =
        "${date.dayOfMonth} ${MONTH_SHORT[date.monthValue - 1]} ${date.year}"

    fun formatDate(epochDay: Long): String = formatDate(LocalDate.ofEpochDay(epochDay))

    fun formatDateWithDay(epochDay: Long): String {
        val date = LocalDate.ofEpochDay(epochDay)
        return "${dayShort(date)}, ${formatDate(date)}"
    }

    fun formatMonthYear(yearMonth: YearMonth): String =
        "${MONTH_SHORT[yearMonth.monthValue - 1]} ${yearMonth.year}"

    fun toUtcMillis(date: LocalDate): Long =
        date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    fun fromUtcMillis(millis: Long): LocalDate =
        Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
}
