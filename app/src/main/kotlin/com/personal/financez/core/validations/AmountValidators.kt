package com.personal.financez.core.validations

data class AmountValidationResult(
    val isValid: Boolean,
    val cents: Long? = null,
    val errorMessage: String? = null
)

object AmountValidators {

    fun validateAndParseToCents(
        input: String,
        allowNegative: Boolean = false,
        fieldName: String = "El monto"
    ): AmountValidationResult {
        val clean = input.trim().replace("$", "").replace(" ", "")
        if (clean.isEmpty()) {
            return AmountValidationResult(isValid = true, cents = 0L)
        }

        val isNegative = clean.startsWith("-")
        if (isNegative && !allowNegative) {
            return AmountValidationResult(isValid = false, errorMessage = "$fieldName no puede ser negativo")
        }

        val unsigned = if (isNegative) clean.substring(1) else clean
        val normalized = unsigned.replace(",", ".")
        val parts = normalized.split(".")

        if (parts.size > 2) {
            return AmountValidationResult(isValid = false, errorMessage = "$fieldName tiene un formato inválido")
        }

        val integerStr = parts[0].ifEmpty { "0" }
        if (!integerStr.all { it.isDigit() }) {
            return AmountValidationResult(isValid = false, errorMessage = "$fieldName debe contener solo números")
        }

        val decimalStr = if (parts.size == 2) parts[1] else ""
        if (!decimalStr.all { it.isDigit() }) {
            return AmountValidationResult(isValid = false, errorMessage = "$fieldName debe contener solo números")
        }
        if (decimalStr.length > 2) {
            return AmountValidationResult(isValid = false, errorMessage = "$fieldName no puede tener más de 2 decimales")
        }

        val integerVal = integerStr.toLongOrNull()
        if (integerVal == null || integerVal > Long.MAX_VALUE / 100 - 100) {
            return AmountValidationResult(isValid = false, errorMessage = "$fieldName excede el límite permitido")
        }

        val decimalVal = decimalStr.padEnd(2, '0').toLongOrNull() ?: 0L
        val totalCents = integerVal * 100L + decimalVal
        val finalCents = if (isNegative) -totalCents else totalCents

        return AmountValidationResult(isValid = true, cents = finalCents)
    }
}
