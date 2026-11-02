package com.personal.financez.core.validations

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AmountValidationTest {

    @Test
    fun amount_validation_parses_valid_amounts_to_cents_correctly() {
        val emptyResult = AmountValidators.validateAndParseToCents("")
        assertTrue(emptyResult.isValid)
        assertEquals(0L, emptyResult.cents)

        val integerResult = AmountValidators.validateAndParseToCents("150000")
        assertTrue(integerResult.isValid)
        assertEquals(15000000L, integerResult.cents)

        val dotDecimalResult = AmountValidators.validateAndParseToCents("1250.50")
        assertTrue(dotDecimalResult.isValid)
        assertEquals(125050L, dotDecimalResult.cents)

        val commaDecimalResult = AmountValidators.validateAndParseToCents("99,9")
        assertTrue(commaDecimalResult.isValid)
        assertEquals(9990L, commaDecimalResult.cents)

        val formattedResult = AmountValidators.validateAndParseToCents("$ 10.50")
        assertTrue(formattedResult.isValid)
        assertEquals(1050L, formattedResult.cents)
    }

    @Test
    fun amount_validation_rejects_negative_invalid_format_or_overflow_amounts() {
        val negativeResult = AmountValidators.validateAndParseToCents("-500", allowNegative = false, fieldName = "El saldo")
        org.junit.Assert.assertFalse(negativeResult.isValid)
        assertEquals("El saldo no puede ser negativo", negativeResult.errorMessage)

        val invalidCharsResult = AmountValidators.validateAndParseToCents("12a50", fieldName = "El saldo")
        org.junit.Assert.assertFalse(invalidCharsResult.isValid)
        assertEquals("El saldo debe contener solo números", invalidCharsResult.errorMessage)

        val multipleDotsResult = AmountValidators.validateAndParseToCents("12.50.00", fieldName = "El saldo")
        org.junit.Assert.assertFalse(multipleDotsResult.isValid)
        assertEquals("El saldo tiene un formato inválido", multipleDotsResult.errorMessage)

        val tooManyDecimalsResult = AmountValidators.validateAndParseToCents("10.555", fieldName = "El saldo")
        org.junit.Assert.assertFalse(tooManyDecimalsResult.isValid)
        assertEquals("El saldo no puede tener más de 2 decimales", tooManyDecimalsResult.errorMessage)

        val overflowResult = AmountValidators.validateAndParseToCents("999999999999999999999999", fieldName = "El saldo")
        org.junit.Assert.assertFalse(overflowResult.isValid)
        assertEquals("El saldo excede el límite permitido", overflowResult.errorMessage)
    }
}
