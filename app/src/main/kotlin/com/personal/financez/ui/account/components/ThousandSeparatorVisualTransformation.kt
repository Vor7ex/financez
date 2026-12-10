package com.personal.financez.ui.account.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * VisualTransformation que formatea los millares con puntos en la UI en tiempo real
 * sin alterar el valor crudo en el ViewModel ni perder la posición correcta del cursor.
 */
class ThousandSeparatorVisualTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val originalText = text.text
        if (originalText.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val decimalSeparatorIndex = originalText.indexOfAny(charArrayOf('.', ','))
        val integerPart: String
        val decimalSuffix: String

        if (decimalSeparatorIndex != -1) {
            integerPart = originalText.substring(0, decimalSeparatorIndex)
            val decimals = originalText.substring(decimalSeparatorIndex + 1)
            decimalSuffix = ",$decimals" // Visualmente siempre se muestra coma para decimales
        } else {
            integerPart = originalText
            decimalSuffix = ""
        }

        // Formatear la parte entera con puntos de miles
        val formattedIntegerBuilder = StringBuilder()
        val intLen = integerPart.length

        // Mapeo de índices para el cursor
        // originalToTransformed: para cada índice en originalText, a qué índice corresponde en formattedText
        val originalToTransformed = IntArray(originalText.length + 1)
        var addedSeparators = 0

        for (i in 0 until intLen) {
            val distFromEnd = intLen - i
            if (i > 0 && distFromEnd % 3 == 0) {
                formattedIntegerBuilder.append('.')
                addedSeparators++
            }
            originalToTransformed[i] = i + addedSeparators
            formattedIntegerBuilder.append(integerPart[i])
        }
        originalToTransformed[intLen] = intLen + addedSeparators

        // Decimales
        for (i in (intLen + 1)..originalText.length) {
            originalToTransformed[i] = i + addedSeparators
        }

        val formattedText = formattedIntegerBuilder.toString() + decimalSuffix

        // transformedToOriginal: para cada índice en formattedText, a qué índice en originalText corresponde
        val transformedToOriginal = IntArray(formattedText.length + 1)
        val dotPositions = mutableSetOf<Int>()
        for (i in 0 until formattedIntegerBuilder.length) {
            if (formattedIntegerBuilder[i] == '.') {
                dotPositions.add(i)
            }
        }
        var origIndex = 0
        for (i in 0..formattedText.length) {
            transformedToOriginal[i] = origIndex
            if (i < formattedText.length && i !in dotPositions && origIndex < originalText.length) {
                origIndex++
            }
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return originalToTransformed[offset.coerceIn(0, originalText.length)]
            }

            override fun transformedToOriginal(offset: Int): Int {
                return transformedToOriginal[offset.coerceIn(0, formattedText.length)]
            }
        }

        return TransformedText(AnnotatedString(formattedText), offsetMapping)
    }
}
