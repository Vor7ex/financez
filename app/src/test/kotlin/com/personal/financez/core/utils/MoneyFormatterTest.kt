package com.personal.financez.core.utils

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigInteger

class MoneyFormatterTest {

    @Test
    fun formats_cop_amounts_with_thousands_separator_and_no_unnecessary_decimals() {
        assertEquals("$ 1.500.000", 150_000_000L.formatMoney("COP"))
        assertEquals("$ 0", 0L.formatMoney("COP"))
        assertEquals("-$ 25.000", (-25_000_00L).formatMoney("COP"))
        assertEquals("$ 1.250.000,00", 125_000_000L.formatMoney("COP", showDecimalsAlways = true))
    }

    @Test
    fun formats_foreign_currencies_with_decimals_when_cents_present() {
        assertEquals("$ 5.000,50", 500_050L.formatMoney("USD"))
        assertEquals("$ 100", 100_00L.formatMoney("USD"))
    }

    @Test
    fun formats_currencies_using_their_own_symbol_without_iso_suffix() {
        assertEquals("€ 1.250.000,00", 125_000_000L.formatMoney("EUR", showDecimalsAlways = true))
        assertEquals("-€ 25.000", (-25_000_00L).formatMoney("EUR"))
        assertEquals("£ 1.250.000,00", 125_000_000L.formatMoney("GBP", showDecimalsAlways = true))
        assertEquals("¥ 500", 500_00L.formatMoney("JPY"))
        assertEquals("S/ 120,50", 120_50L.formatMoney("PEN"))
        assertEquals("Fr. 100,00", 100_00L.formatMoney("CHF", showDecimalsAlways = true, symbol = "Fr."))
        assertEquals("NT$ 1.250.000,00", 125_000_000L.formatMoney("TWD", showDecimalsAlways = true, symbol = "NT$"))
        assertEquals("E£ 1.250.000,00", 125_000_000L.formatMoney("EGP", showDecimalsAlways = true, symbol = "E£"))
        assertEquals("AED 1.250.000,00", 125_000_000L.formatMoney("AED", showDecimalsAlways = true, symbol = "AED"))
        assertEquals("-AED 25.000", (-25_000_00L).formatMoney("AED", symbol = "AED"))
        assertEquals("1.250.000,00", 125_000_000L.formatMoney("XXX", showDecimalsAlways = true, symbol = ""))
    }

    @Test
    fun formats_big_integer_amounts_above_long_max_and_long_min_without_overflow() {
        assertEquals("$ 100.000.000.000.000.000", BigInteger("10000000000000000000").formatMoney("COP"))
        assertEquals("$ 12.345.678.901.234.567.890,50", BigInteger("1234567890123456789050").formatMoney("COP"))
        assertEquals("-$ 92.233.720.368.547.758,08", Long.MIN_VALUE.formatMoney("COP"))
    }
}
