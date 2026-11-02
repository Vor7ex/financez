package com.personal.financez.core.validations

data class PercentageValidationResult(
    val isValid: Boolean,
    val rate: Double? = null,
    val errorMessage: String? = null
)

object PercentageValidators {

    fun validateAndParse(
        input: String,
        min: Double = 0.0,
        max: Double = 100.0,
        fieldName: String = "El porcentaje"
    ): PercentageValidationResult {
        val clean = input.trim().replace("%", "").replace(" ", "").replace(",", ".")
        if (clean.isEmpty()) {
            return PercentageValidationResult(isValid = true, rate = null)
        }

        val parsed = clean.toDoubleOrNull()
            ?: return PercentageValidationResult(
                isValid = false,
                errorMessage = "$fieldName tiene un formato numérico inválido"
            )

        if (parsed < min) {
            return PercentageValidationResult(
                isValid = false,
                errorMessage = "$fieldName no puede ser negativo"
            )
        }

        if (parsed > max) {
            return PercentageValidationResult(
                isValid = false,
                errorMessage = "$fieldName no puede superar el ${max.toInt()}%"
            )
        }

        return PercentageValidationResult(isValid = true, rate = parsed)
    }
}
