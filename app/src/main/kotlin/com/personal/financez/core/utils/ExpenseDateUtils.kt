package com.personal.financez.core.utils

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

/**
 * Utilidades puras y deterministas para manejo de fechas de gastos sin desfase horario.
 */
object ExpenseDateUtils {

    private val SPANISH_MONTH_ABBREVIATIONS = listOf(
        "ene", "feb", "mar", "abr", "may", "jun",
        "jul", "ago", "sep", "oct", "nov", "dic"
    )

    fun LocalDate.toUtcMidnightMillis(): Long {
        return atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }

    fun utcMillisToLocalDate(utcMillis: Long): LocalDate {
        return Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()
    }

    fun isValidExpenseDate(selectedDate: LocalDate, today: LocalDate): Boolean {
        return !selectedDate.isAfter(today)
    }

    fun resolveExpenseTimestamp(
        selectedDate: LocalDate,
        today: LocalDate,
        nowMillis: Long,
        zoneId: ZoneId
    ): Long {
        return if (selectedDate == today) {
            nowMillis
        } else {
            selectedDate.atTime(12, 0).atZone(zoneId).toInstant().toEpochMilli()
        }
    }

    fun formatExpenseDateLabel(selectedDate: LocalDate, today: LocalDate): String {
        val monthAbbr = SPANISH_MONTH_ABBREVIATIONS[selectedDate.monthValue - 1]
        val dateText = "${selectedDate.dayOfMonth} $monthAbbr ${selectedDate.year}"
        return when (selectedDate) {
            today -> "Hoy, $dateText"
            today.minusDays(1) -> "Ayer, $dateText"
            else -> dateText
        }
    }
}
