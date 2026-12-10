package com.personal.financez.core.utils

import com.personal.financez.core.utils.ExpenseDateUtils.toUtcMidnightMillis
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class ExpenseDateUtilsTest {

    @Test
    fun utc_midnight_roundtrip_preserves_date_without_timezone_shift() {
        val date = LocalDate.of(2026, 12, 10)
        val utcMillis = date.toUtcMidnightMillis()
        assertEquals(date, ExpenseDateUtils.utcMillisToLocalDate(utcMillis))
    }

    @Test
    fun isValidExpenseDate_allows_today_and_past_and_blocks_future() {
        val today = LocalDate.of(2026, 12, 10)
        assertTrue(ExpenseDateUtils.isValidExpenseDate(today, today))
        assertTrue(ExpenseDateUtils.isValidExpenseDate(today.minusDays(1), today))
        assertFalse(ExpenseDateUtils.isValidExpenseDate(today.plusDays(1), today))
    }

    @Test
    fun resolveExpenseTimestamp_uses_nowMillis_for_today_and_noon_for_past_dates() {
        val today = LocalDate.of(2026, 12, 10)
        val bogotaZone = ZoneId.of("America/Bogota")
        val nowMillis = 1_796_940_000_123L

        assertEquals(
            nowMillis,
            ExpenseDateUtils.resolveExpenseTimestamp(today, today, nowMillis, bogotaZone)
        )

        val yesterday = today.minusDays(1)
        val expectedPastMillis = yesterday.atTime(12, 0).atZone(bogotaZone).toInstant().toEpochMilli()
        assertEquals(
            expectedPastMillis,
            ExpenseDateUtils.resolveExpenseTimestamp(yesterday, today, nowMillis, bogotaZone)
        )
    }

    @Test
    fun formatExpenseDateLabel_formats_today_yesterday_and_all_spanish_months() {
        val today = LocalDate.of(2026, 12, 10)
        assertEquals("Hoy, 10 dic 2026", ExpenseDateUtils.formatExpenseDateLabel(today, today))
        assertEquals("Ayer, 9 dic 2026", ExpenseDateUtils.formatExpenseDateLabel(today.minusDays(1), today))
        assertEquals("5 ene 2026", ExpenseDateUtils.formatExpenseDateLabel(LocalDate.of(2026, 1, 5), today))

        val expectedMonths = listOf(
            "ene", "feb", "mar", "abr", "may", "jun",
            "jul", "ago", "sep", "oct", "nov", "dic"
        )
        expectedMonths.forEachIndexed { index, abbr ->
            val date = LocalDate.of(2025, index + 1, 15)
            assertEquals("15 $abbr 2025", ExpenseDateUtils.formatExpenseDateLabel(date, today))
        }
    }
}
