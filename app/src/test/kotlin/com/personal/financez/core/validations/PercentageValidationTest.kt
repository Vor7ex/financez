package com.personal.financez.core.validations

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PercentageValidationTest {

    @Test
    fun percentage_validation_handles_optional_rates_and_validates_range() {
        val emptyResult = PercentageValidators.validateAndParse("")
        assertTrue(emptyResult.isValid)
        assertNull(emptyResult.rate)

        val whitespaceResult = PercentageValidators.validateAndParse("   ")
        assertTrue(whitespaceResult.isValid)
        assertNull(whitespaceResult.rate)

        val validIntegerResult = PercentageValidators.validateAndParse("12")
        assertTrue(validIntegerResult.isValid)
        assertEquals(12.0, validIntegerResult.rate ?: 0.0, 0.001)

        val validDecimalResult = PercentageValidators.validateAndParse("13.25%")
        assertTrue(validDecimalResult.isValid)
        assertEquals(13.25, validDecimalResult.rate ?: 0.0, 0.001)

        val validCommaResult = PercentageValidators.validateAndParse("9,5%")
        assertTrue(validCommaResult.isValid)
        assertEquals(9.5, validCommaResult.rate ?: 0.0, 0.001)

        val negativeResult = PercentageValidators.validateAndParse("-1.5")
        assertFalse(negativeResult.isValid)
        assertEquals("El porcentaje no puede ser negativo", negativeResult.errorMessage)

        val outOfBoundsResult = PercentageValidators.validateAndParse("100.5")
        assertFalse(outOfBoundsResult.isValid)
        assertEquals("El porcentaje no puede superar el 100%", outOfBoundsResult.errorMessage)

        val invalidTextResult = PercentageValidators.validateAndParse("doce%")
        assertFalse(invalidTextResult.isValid)
        assertEquals("El porcentaje tiene un formato numérico inválido", invalidTextResult.errorMessage)
    }
}
