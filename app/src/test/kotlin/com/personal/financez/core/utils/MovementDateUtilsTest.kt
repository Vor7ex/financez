package com.personal.financez.core.utils

import com.personal.financez.core.utils.MovementDateUtils.toUtcMidnightMillis
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class MovementDateUtilsTest {

    @Test
    fun utc_midnight_roundtrip_preserves_date_without_timezone_shift() {
        val date = LocalDate.of(2026, 12, 10)
        val utcMillis = date.toUtcMidnightMillis()
        assertEquals(date, MovementDateUtils.utcMillisToLocalDate(utcMillis))
    }

    @Test
    fun isValidMovementDate_allows_today_and_past_and_blocks_future() {
        val today = LocalDate.of(2026, 12, 10)
        assertTrue(MovementDateUtils.isValidMovementDate(today, today))
        assertTrue(MovementDateUtils.isValidMovementDate(today.minusDays(1), today))
        assertFalse(MovementDateUtils.isValidMovementDate(today.plusDays(1), today))
    }

    @Test
    fun resolveMovementTimestamp_uses_nowMillis_for_today_and_noon_for_past_dates() {
        val today = LocalDate.of(2026, 12, 10)
        val bogotaZone = ZoneId.of("America/Bogota")
        val nowMillis = 1_796_940_000_123L

        assertEquals(
            nowMillis,
            MovementDateUtils.resolveMovementTimestamp(today, today, nowMillis, bogotaZone)
        )

        val yesterday = today.minusDays(1)
        val expectedPastMillis = yesterday.atTime(12, 0).atZone(bogotaZone).toInstant().toEpochMilli()
        assertEquals(
            expectedPastMillis,
            MovementDateUtils.resolveMovementTimestamp(yesterday, today, nowMillis, bogotaZone)
        )
    }

    @Test
    fun formatMovementDateLabel_formats_today_yesterday_and_all_spanish_months() {
        val today = LocalDate.of(2026, 12, 10)
        assertEquals("Hoy, 10 dic 2026", MovementDateUtils.formatMovementDateLabel(today, today))
        assertEquals("Ayer, 9 dic 2026", MovementDateUtils.formatMovementDateLabel(today.minusDays(1), today))
        assertEquals("5 ene 2026", MovementDateUtils.formatMovementDateLabel(LocalDate.of(2026, 1, 5), today))

        val expectedMonths = listOf(
            "ene", "feb", "mar", "abr", "may", "jun",
            "jul", "ago", "sep", "oct", "nov", "dic"
        )
        expectedMonths.forEachIndexed { index, abbr ->
            val date = LocalDate.of(2025, index + 1, 15)
            assertEquals("15 $abbr 2025", MovementDateUtils.formatMovementDateLabel(date, today))
        }
    }
}
