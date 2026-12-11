package com.personal.financez.core.utils

import com.personal.financez.data.local.AccountEntity
import com.personal.financez.data.local.AccountMovementEntity
import com.personal.financez.data.local.AccountMovementType
import java.math.BigInteger
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

sealed interface MovementPeriodFilter {
    data class Month(val yearMonth: YearMonth) : MovementPeriodFilter
    data object Today : MovementPeriodFilter
    data object Last7Days : MovementPeriodFilter
    data class SpecificDate(val date: LocalDate) : MovementPeriodFilter
    data class CustomRange(val startDate: LocalDate, val endDate: LocalDate) : MovementPeriodFilter
}

enum class MovementDirectionFilter {
    ALL,
    INCOME,
    EXPENSE
}

data class PeriodBounds(
    val startMillis: Long,
    val endMillis: Long
)

data class MovementPeriodSummary(
    val totalIncome: BigInteger = BigInteger.ZERO,
    val totalExpense: BigInteger = BigInteger.ZERO
) {
    val netBalance: BigInteger
        get() = totalIncome.subtract(totalExpense)
}

data class MovementListItem(
    val id: String,
    val type: AccountMovementType,
    val amountCents: Long,
    val accountId: String,
    val accountName: String,
    val currencyCode: String,
    val concept: String,
    val note: String?,
    val timestamp: Long,
    val localDate: LocalDate
) {
    val hasNote: Boolean
        get() = !note.isNullOrBlank()
}

data class MovementDayGroup(
    val date: LocalDate,
    val label: String,
    val items: List<MovementListItem>
)

/**
 * Utilidades puras y deterministas para períodos de consulta, límites inclusivos,
 * validación de rangos, resumen financiero y agrupación cronológica de movimientos.
 */
object MovementPeriodUtils {

    private val SPANISH_MONTH_NAMES = listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )

    private val SPANISH_MONTH_ABBREVIATIONS = listOf(
        "ene", "feb", "mar", "abr", "may", "jun",
        "jul", "ago", "sep", "oct", "nov", "dic"
    )

    fun resolveBounds(
        filter: MovementPeriodFilter,
        today: LocalDate,
        zoneId: ZoneId
    ): PeriodBounds {
        val (startDate, endDate) = when (filter) {
            is MovementPeriodFilter.Month -> {
                filter.yearMonth.atDay(1) to filter.yearMonth.atEndOfMonth()
            }
            MovementPeriodFilter.Today -> today to today
            MovementPeriodFilter.Last7Days -> today.minusDays(6) to today
            is MovementPeriodFilter.SpecificDate -> filter.date to filter.date
            is MovementPeriodFilter.CustomRange -> filter.startDate to filter.endDate
        }
        val startMillis = startDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val endMillis = endDate.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1L
        return PeriodBounds(startMillis = startMillis, endMillis = endMillis)
    }

    fun canNavigateNextMonth(yearMonth: YearMonth, today: LocalDate): Boolean {
        return yearMonth.isBefore(YearMonth.from(today))
    }

    fun validateCustomRange(
        startDate: LocalDate?,
        endDate: LocalDate?,
        today: LocalDate
    ): String? {
        if (startDate == null || endDate == null) {
            return "Selecciona la fecha de inicio y fin"
        }
        if (startDate.isAfter(today) || endDate.isAfter(today)) {
            return "No puedes seleccionar fechas futuras"
        }
        if (startDate.isAfter(endDate)) {
            return "La fecha inicial no puede ser posterior a la final"
        }
        return null
    }

    fun formatMonthLabel(yearMonth: YearMonth): String {
        val monthName = SPANISH_MONTH_NAMES[yearMonth.monthValue - 1]
        return "$monthName ${yearMonth.year}"
    }

    fun formatShortDate(date: LocalDate, includeYear: Boolean): String {
        val monthAbbr = SPANISH_MONTH_ABBREVIATIONS[date.monthValue - 1]
        return if (includeYear) {
            "${date.dayOfMonth} $monthAbbr ${date.year}"
        } else {
            "${date.dayOfMonth} $monthAbbr"
        }
    }

    fun formatPeriodLabel(filter: MovementPeriodFilter, today: LocalDate): String {
        return when (filter) {
            is MovementPeriodFilter.Month -> formatMonthLabel(filter.yearMonth)
            MovementPeriodFilter.Today -> "Hoy"
            MovementPeriodFilter.Last7Days -> "Últimos 7 días"
            is MovementPeriodFilter.SpecificDate -> {
                MovementDateUtils.formatMovementDateLabel(filter.date, today)
            }
            is MovementPeriodFilter.CustomRange -> {
                val includeYear = filter.startDate.year != today.year ||
                    filter.endDate.year != today.year ||
                    filter.startDate.year != filter.endDate.year
                if (filter.startDate == filter.endDate) {
                    formatShortDate(filter.startDate, includeYear = true)
                } else {
                    val startText = formatShortDate(filter.startDate, includeYear)
                    val endText = formatShortDate(filter.endDate, includeYear)
                    "$startText al $endText"
                }
            }
        }
    }

    fun formatDayGroupHeader(date: LocalDate, today: LocalDate): String {
        return when (date) {
            today -> "Hoy"
            today.minusDays(1) -> "Ayer"
            else -> formatShortDate(date, includeYear = date.year != today.year)
        }
    }

    fun calculatePeriodSummary(movements: List<AccountMovementEntity>): MovementPeriodSummary {
        var totalIncome = BigInteger.ZERO
        var totalExpense = BigInteger.ZERO

        for (movement in movements) {
            when (movement.type) {
                AccountMovementType.INGRESO -> {
                    totalIncome = totalIncome.add(BigInteger.valueOf(movement.amount))
                }
                AccountMovementType.GASTO -> {
                    totalExpense = totalExpense.add(BigInteger.valueOf(movement.amount))
                }
                AccountMovementType.TRANSFERENCIA -> Unit
            }
        }

        return MovementPeriodSummary(
            totalIncome = totalIncome,
            totalExpense = totalExpense
        )
    }

    fun buildGroupedMovements(
        movements: List<AccountMovementEntity>,
        accountsById: Map<String, AccountEntity>,
        baseCurrency: String,
        directionFilter: MovementDirectionFilter,
        today: LocalDate,
        zoneId: ZoneId
    ): List<MovementDayGroup> {
        val filtered = movements.filter { movement ->
            when (directionFilter) {
                MovementDirectionFilter.ALL -> {
                    movement.type == AccountMovementType.INGRESO ||
                        movement.type == AccountMovementType.GASTO
                }
                MovementDirectionFilter.INCOME -> movement.type == AccountMovementType.INGRESO
                MovementDirectionFilter.EXPENSE -> movement.type == AccountMovementType.GASTO
            }
        }

        val items = filtered
            .sortedWith(
                compareByDescending<AccountMovementEntity> { it.timestamp }
                    .thenByDescending { it.id }
            )
            .map { movement ->
                val account = accountsById[movement.originAccountId]
                val localDate = Instant.ofEpochMilli(movement.timestamp)
                    .atZone(zoneId)
                    .toLocalDate()
                MovementListItem(
                    id = movement.id,
                    type = movement.type,
                    amountCents = movement.amount,
                    accountId = movement.originAccountId,
                    accountName = account?.name ?: "Cuenta",
                    currencyCode = account?.currency ?: baseCurrency,
                    concept = movement.concept,
                    note = movement.note,
                    timestamp = movement.timestamp,
                    localDate = localDate
                )
            }

        return items
            .groupBy { it.localDate }
            .entries
            .sortedByDescending { it.key }
            .map { (date, dayItems) ->
                MovementDayGroup(
                    date = date,
                    label = formatDayGroupHeader(date, today),
                    items = dayItems
                )
            }
    }
}
