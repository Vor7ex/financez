package com.personal.financez.core.utils

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigInteger

class PercentageFormatterTest {

    @Test
    fun formats_share_percentages_consistently_in_spanish_locale() {
        assertEquals("0%", 0.0.formatSharePercent())
        assertEquals("0%", (-5.0).formatSharePercent())
        assertEquals("0%", Double.NaN.formatSharePercent())
        assertEquals("0%", Double.POSITIVE_INFINITY.formatSharePercent())
        assertEquals("0%", Double.NEGATIVE_INFINITY.formatSharePercent())
        assertEquals("<0,1%", 0.04.formatSharePercent())
        assertEquals("<0,1%", 1e-15.formatSharePercent())
        assertEquals("<0,1%", Double.MIN_VALUE.formatSharePercent())
        assertEquals("0,1%", 0.05.formatSharePercent())
        assertEquals("99,9%", 99.94.formatSharePercent())
        assertEquals(">99,9%", 99.95.formatSharePercent())
        assertEquals(">99,9%", 99.96.formatSharePercent())
        assertEquals(">99,9%", 99.9999.formatSharePercent())
        assertEquals("100%", 100.0.formatSharePercent())
        assertEquals("100%", 150.0.formatSharePercent())
        assertEquals("92,7%", 92.739.formatSharePercent())
        assertEquals("7,3%", 7.260.formatSharePercent())
        assertEquals("66,4%", 66.438.formatSharePercent())
        assertEquals("2,1%", 2.054.formatSharePercent())
    }

    @Test
    fun calculates_exact_share_percent_for_large_big_integer_totals() {
        val fiftyQuadrillion = BigInteger.valueOf(50_000_000_000_000_000_00L)
        val hundredQuadrillion = fiftyQuadrillion.multiply(BigInteger.valueOf(2L))
        assertEquals("50,0%", calculateSharePercent(fiftyQuadrillion, hundredQuadrillion).formatSharePercent())

        val seventyQuadrillion = BigInteger.valueOf(70_000_000_000_000_000_00L)
        val twoHundredTenQuadrillion = seventyQuadrillion.multiply(BigInteger.valueOf(3L))
        assertEquals("33,3%", calculateSharePercent(seventyQuadrillion, twoHundredTenQuadrillion).formatSharePercent())

        val ninetyQuadrillion = BigInteger.valueOf(90_000_000_000_000_000_00L)
        val smallCents = BigInteger.valueOf(100L)
        val extremeTotal = ninetyQuadrillion.add(smallCents)
        assertEquals(">99,9%", calculateSharePercent(ninetyQuadrillion, extremeTotal).formatSharePercent())
        assertEquals("<0,1%", calculateSharePercent(smallCents, extremeTotal).formatSharePercent())

        assertEquals("100%", calculateSharePercent(ninetyQuadrillion, ninetyQuadrillion).formatSharePercent())
        assertEquals("0%", calculateSharePercent(BigInteger.ZERO, ninetyQuadrillion).formatSharePercent())
    }
}
