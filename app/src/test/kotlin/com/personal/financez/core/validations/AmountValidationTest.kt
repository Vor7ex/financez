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
}
