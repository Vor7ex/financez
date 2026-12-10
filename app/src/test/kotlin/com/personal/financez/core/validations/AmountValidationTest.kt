package com.personal.financez.core.validations

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        assertFalse(negativeResult.isValid)
        assertEquals("El saldo no puede ser negativo", negativeResult.errorMessage)

        val invalidCharsResult = AmountValidators.validateAndParseToCents("12a50", fieldName = "El saldo")
        assertFalse(invalidCharsResult.isValid)
        assertEquals("El saldo debe contener solo números", invalidCharsResult.errorMessage)

        val multipleDotsResult = AmountValidators.validateAndParseToCents("12.50.00", fieldName = "El saldo")
        assertFalse(multipleDotsResult.isValid)
        assertEquals("El saldo tiene un formato inválido", multipleDotsResult.errorMessage)

        val tooManyDecimalsResult = AmountValidators.validateAndParseToCents("10.555", fieldName = "El saldo")
        assertFalse(tooManyDecimalsResult.isValid)
        assertEquals("El saldo no puede tener más de 2 decimales", tooManyDecimalsResult.errorMessage)

        val overflowResult = AmountValidators.validateAndParseToCents("999999999999999999999999", fieldName = "El saldo")
        assertFalse(overflowResult.isValid)
        assertEquals("El saldo excede el límite permitido", overflowResult.errorMessage)
    }

    @Test
    fun format_input_with_thousand_separators_formats_digits_and_preserves_decimals() {
        assertEquals("", AmountValidators.formatWithThousandSeparators(""))
        assertEquals("0", AmountValidators.formatWithThousandSeparators("0"))
        assertEquals("400", AmountValidators.formatWithThousandSeparators("400"))
        assertEquals("4.000", AmountValidators.formatWithThousandSeparators("4000"))
        assertEquals("40.000", AmountValidators.formatWithThousandSeparators("40000"))
        assertEquals("1.500.000", AmountValidators.formatWithThousandSeparators("1500000"))
        assertEquals("1.250,5", AmountValidators.formatWithThousandSeparators("1250,5"))
        assertEquals("1.250.50", AmountValidators.formatWithThousandSeparators("1250.50"))
    }

    @Test
    fun sanitize_amount_input_filters_invalid_chars_and_limits_decimals() {
        assertEquals("", AmountValidators.sanitizeAmountInput(""))
        assertEquals("150000", AmountValidators.sanitizeAmountInput("150000"))
        assertEquals("1250.50", AmountValidators.sanitizeAmountInput("1250.509"))
        assertEquals("1250,50", AmountValidators.sanitizeAmountInput("1250,501"))
        assertEquals("12.50", AmountValidators.sanitizeAmountInput("12.50.00"))
        assertEquals("1250,5", AmountValidators.sanitizeAmountInput("-12a50,5"))
        assertEquals(",5", AmountValidators.sanitizeAmountInput(",5"))
        assertEquals("99999999999999999999", AmountValidators.sanitizeAmountInput("99999999999999999999"))
    }

    @Test
    fun validatePositiveAmountToCents_rejects_empty_zero_negative_overflow_and_accepts_positive() {
        listOf("", "   ", "0", "0.00", "0,0", ".", ",").forEach { invalid ->
            val result = AmountValidators.validatePositiveAmountToCents(invalid, "El monto")
            assertFalse("'$invalid' debe ser rechazado", result.isValid)
            assertEquals("El monto debe ser mayor a cero", result.errorMessage)
        }

        val negative = AmountValidators.validatePositiveAmountToCents("-50", "El monto")
        assertFalse(negative.isValid)

        val overflow = AmountValidators.validatePositiveAmountToCents("999999999999999999999999", "El monto")
        assertFalse(overflow.isValid)
        assertEquals("El monto excede el límite permitido", overflow.errorMessage)

        assertEquals(1L, AmountValidators.validatePositiveAmountToCents("0.01").cents)
        assertEquals(50L, AmountValidators.validatePositiveAmountToCents(",5").cents)
        assertEquals(2_500_000L, AmountValidators.validatePositiveAmountToCents("25000").cents)
        assertEquals(150_050L, AmountValidators.validatePositiveAmountToCents("1500,50").cents)
    }
}
