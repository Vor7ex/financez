package com.personal.financez.core.validations

data class AmountValidationResult(
    val isValid: Boolean,
    val cents: Long? = null,
    val errorMessage: String? = null
)

object AmountValidators {

    /**
     * Filtra en vivo la entrada del usuario conservando únicamente dígitos ASCII ('0'..'9'),
     * el primer separador decimal ('.' o ',') y hasta 2 dígitos decimales.
     */
    fun sanitizeAmountInput(input: String): String {
        val builder = StringBuilder()
        var hasDecimalSeparator = false
        var decimalDigitsCount = 0

        for (char in input) {
            when {
                char in '0'..'9' -> {
                    if (hasDecimalSeparator) {
                        if (decimalDigitsCount < 2) {
                            builder.append(char)
                            decimalDigitsCount++
                        }
                    } else {
                        builder.append(char)
                    }
                }
                (char == '.' || char == ',') && !hasDecimalSeparator -> {
                    hasDecimalSeparator = true
                    builder.append(char)
                }
            }
        }
        return builder.toString()
    }

    /**
     * Valida y convierte la entrada cruda del usuario a centavos (Long).
     * El usuario ingresa dígitos puros y opcionalmente un único separador decimal ('.' o ',').
     */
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

    /**
     * Valida que la entrada represente un monto estrictamente mayor a cero (> 0)
     * dentro de los límites permitidos y la convierte a centavos (Long).
     */
    fun validatePositiveAmountToCents(
        input: String,
        fieldName: String = "El monto"
    ): AmountValidationResult {
        val clean = input.trim().replace("$", "").replace(" ", "")
        if (clean.isEmpty()) {
            return AmountValidationResult(isValid = false, errorMessage = "$fieldName debe ser mayor a cero")
        }

        val parsed = validateAndParseToCents(
            input = input,
            allowNegative = false,
            fieldName = fieldName
        )
        if (!parsed.isValid) return parsed

        if ((parsed.cents ?: 0L) <= 0L) {
            return AmountValidationResult(isValid = false, errorMessage = "$fieldName debe ser mayor a cero")
        }
        return parsed
    }

    /**
     * Formatea el texto crudo del usuario para visualización estética agregando separadores de miles ('.')
     * en la parte entera, preservando intacto el separador decimal y los decimales del usuario.
     */
    fun formatWithThousandSeparators(rawInput: String): String {
        val clean = rawInput.trim().replace("$", "").replace(" ", "")
        if (clean.isEmpty()) return ""

        val isNegative = clean.startsWith("-")
        val unsigned = if (isNegative) clean.substring(1) else clean

        val decimalSeparatorIndex = unsigned.indexOfAny(charArrayOf('.', ','))
        val integerPart: String
        val decimalSuffix: String

        if (decimalSeparatorIndex != -1) {
            integerPart = unsigned.substring(0, decimalSeparatorIndex)
            val sep = unsigned[decimalSeparatorIndex]
            val decimals = unsigned.substring(decimalSeparatorIndex + 1)
            decimalSuffix = "$sep$decimals"
        } else {
            integerPart = unsigned
            decimalSuffix = ""
        }

        val integerDigits = integerPart.filter { it.isDigit() }
        val formattedInteger = if (integerDigits.isNotEmpty()) {
            val reversed = integerDigits.reversed()
            val chunked = reversed.chunked(3).joinToString(".")
            chunked.reversed()
        } else {
            if (decimalSeparatorIndex != -1) "0" else ""
        }

        val sign = if (isNegative) "-" else ""
        return "$sign$formattedInteger$decimalSuffix"
    }
}
