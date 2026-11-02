package com.personal.financez.core.validations

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TextValidationTest {

    @Test
    fun text_not_blank_validation_fails_when_blank_and_succeeds_when_valid() {
        val emptyResult = TextValidators.notBlank("", fieldName = "El nombre")
        assertFalse(emptyResult.isValid)
        assertEquals("El nombre es obligatorio", emptyResult.errorMessage)

        val whitespaceResult = TextValidators.notBlank("   \t  ", fieldName = "El nombre")
        assertFalse(whitespaceResult.isValid)
        assertEquals("El nombre es obligatorio", whitespaceResult.errorMessage)

        val validResult = TextValidators.notBlank("Mi Cuenta de Ahorros", fieldName = "El nombre")
        assertTrue(validResult.isValid)
        assertNull(validResult.errorMessage)
    }

    @Test
    fun text_max_length_validation_fails_when_exceeded() {
        val longText = "a".repeat(51)
        val exceededResult = TextValidators.maxLength(longText, maxLength = 50, fieldName = "El nombre")
        assertFalse(exceededResult.isValid)
        assertEquals("El nombre no puede superar los 50 caracteres", exceededResult.errorMessage)

        val boundaryText = "a".repeat(50)
        val validResult = TextValidators.maxLength(boundaryText, maxLength = 50, fieldName = "El nombre")
        assertTrue(validResult.isValid)
        assertNull(validResult.errorMessage)
    }
}
