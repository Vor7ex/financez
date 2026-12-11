package com.personal.financez.core.utils

import com.personal.financez.data.local.AccountEntity
import com.personal.financez.data.local.AccountMovementEntity
import com.personal.financez.data.local.AccountMovementType
import com.personal.financez.data.local.AccountType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigInteger
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class MovementPeriodUtilsTest {

    private val zoneId: ZoneId = ZoneId.of("America/Bogota")
    private val today: LocalDate = LocalDate.of(2026, 12, 11)

    @Test
    fun resolveBounds_forMonth_coversInclusiveLocalMonth() {
        val bounds = MovementPeriodUtils.resolveBounds(
            filter = MovementPeriodFilter.Month(YearMonth.of(2026, 12)),
            today = today,
            zoneId = zoneId
        )

        val expectedStart = LocalDate.of(2026, 12, 1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        val expectedEnd = LocalDate.of(2027, 1, 1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1L

        assertEquals(expectedStart, bounds.startMillis)
        assertEquals(expectedEnd, bounds.endMillis)
    }

    @Test
    fun resolveBounds_forLast7Days_coversTodayAnd6PreviousDays() {
        val bounds = MovementPeriodUtils.resolveBounds(
            filter = MovementPeriodFilter.Last7Days,
            today = today,
            zoneId = zoneId
        )

        val expectedStart = LocalDate.of(2026, 12, 5).atStartOfDay(zoneId).toInstant().toEpochMilli()
        val expectedEnd = LocalDate.of(2026, 12, 12).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1L

        assertEquals(expectedStart, bounds.startMillis)
        assertEquals(expectedEnd, bounds.endMillis)
    }

    @Test
    fun canNavigateNextMonth_blocksCurrentAndFutureMonths() {
        assertFalse(MovementPeriodUtils.canNavigateNextMonth(YearMonth.of(2026, 12), today))
        assertTrue(MovementPeriodUtils.canNavigateNextMonth(YearMonth.of(2026, 11), today))
    }

    @Test
    fun validateCustomRange_detectsMissingFutureAndInvertedDates() {
        assertEquals(
            "Selecciona la fecha de inicio y fin",
            MovementPeriodUtils.validateCustomRange(null, today, today)
        )
        assertEquals(
            "No puedes seleccionar fechas futuras",
            MovementPeriodUtils.validateCustomRange(today, today.plusDays(1), today)
        )
        assertEquals(
            "La fecha inicial no puede ser posterior a la final",
            MovementPeriodUtils.validateCustomRange(today, today.minusDays(1), today)
        )
        assertNull(MovementPeriodUtils.validateCustomRange(today.minusDays(3), today, today))
        assertNull(MovementPeriodUtils.validateCustomRange(today, today, today))
    }

    @Test
    fun calculatePeriodSummary_computesExactTotalsAndNegativeBalance() {
        val movements = listOf(
            AccountMovementEntity(
                id = "1",
                type = AccountMovementType.INGRESO,
                amount = 150_000L,
                originAccountId = "acc-1",
                timestamp = 1_000L,
                concept = "Nómina"
            ),
            AccountMovementEntity(
                id = "2",
                type = AccountMovementType.GASTO,
                amount = 200_000L,
                originAccountId = "acc-1",
                timestamp = 2_000L,
                concept = "Arriendo"
            )
        )

        val summary = MovementPeriodUtils.calculatePeriodSummary(movements)
        assertEquals(BigInteger.valueOf(150_000L), summary.totalIncome)
        assertEquals(BigInteger.valueOf(200_000L), summary.totalExpense)
        assertEquals(BigInteger.valueOf(-50_000L), summary.netBalance)
    }

    @Test
    fun buildGroupedMovements_groupsDescendingByDayAndFiltersByDirection() {
        val account = AccountEntity(
            id = "acc-1",
            name = "Bancolombia",
            type = AccountType.CUENTA_BANCARIA,
            balance = 100_000L,
            currency = "COP"
        )
        val todayNoon = today.atTime(12, 0).atZone(zoneId).toInstant().toEpochMilli()
        val yesterdayNoon = today.minusDays(1).atTime(12, 0).atZone(zoneId).toInstant().toEpochMilli()
        val olderNoon = LocalDate.of(2025, 11, 5).atTime(12, 0).atZone(zoneId).toInstant().toEpochMilli()

        val movements = listOf(
            AccountMovementEntity(
                id = "m1",
                type = AccountMovementType.GASTO,
                amount = 10_000L,
                originAccountId = "acc-1",
                timestamp = yesterdayNoon,
                concept = "Café",
                note = "Con amigos"
            ),
            AccountMovementEntity(
                id = "m2",
                type = AccountMovementType.INGRESO,
                amount = 50_000L,
                originAccountId = "acc-1",
                timestamp = todayNoon,
                concept = "Reembolso"
            ),
            AccountMovementEntity(
                id = "m3",
                type = AccountMovementType.GASTO,
                amount = 20_000L,
                originAccountId = "acc-1",
                timestamp = olderNoon,
                concept = "Libro"
            )
        )

        val allGroups = MovementPeriodUtils.buildGroupedMovements(
            movements = movements,
            accountsById = mapOf("acc-1" to account),
            baseCurrency = "COP",
            directionFilter = MovementDirectionFilter.ALL,
            today = today,
            zoneId = zoneId
        )

        assertEquals(3, allGroups.size)
        assertEquals("Hoy", allGroups[0].label)
        assertEquals("Ayer", allGroups[1].label)
        assertEquals("5 nov 2025", allGroups[2].label)
        assertTrue(allGroups[1].items.first().hasNote)
        assertFalse(allGroups[0].items.first().hasNote)

        val incomeOnly = MovementPeriodUtils.buildGroupedMovements(
            movements = movements,
            accountsById = mapOf("acc-1" to account),
            baseCurrency = "COP",
            directionFilter = MovementDirectionFilter.INCOME,
            today = today,
            zoneId = zoneId
        )

        assertEquals(1, incomeOnly.size)
        assertEquals("m2", incomeOnly.first().items.first().id)
    }
}
