package com.personal.financez.core.validations

sealed interface ValidationResult {
    data object Valid : ValidationResult
    data class Invalid(val message: String) : ValidationResult

    val isValid: Boolean get() = this is Valid
    val errorMessage: String? get() = (this as? Invalid)?.message
}

object TextValidators {

    fun notBlank(value: String, fieldName: String): ValidationResult {
        return if (value.isBlank()) {
            ValidationResult.Invalid("$fieldName es obligatorio")
        } else {
            ValidationResult.Valid
        }
    }

    fun maxLength(value: String, maxLength: Int, fieldName: String): ValidationResult {
        return if (value.length > maxLength) {
            ValidationResult.Invalid("$fieldName no puede superar los $maxLength caracteres")
        } else {
            ValidationResult.Valid
        }
    }
}
