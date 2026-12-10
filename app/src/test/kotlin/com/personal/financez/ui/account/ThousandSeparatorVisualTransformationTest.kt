package com.personal.financez.ui.account

import androidx.compose.ui.text.AnnotatedString
import com.personal.financez.ui.account.components.ThousandSeparatorVisualTransformation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThousandSeparatorVisualTransformationTest {

    private val transformation = ThousandSeparatorVisualTransformation()

    @Test
    fun formats_integers_and_decimals_with_dots_and_comma() {
        assertEquals("", transformation.filter(AnnotatedString("")).text.text)
        assertEquals("0", transformation.filter(AnnotatedString("0")).text.text)
        assertEquals("500", transformation.filter(AnnotatedString("500")).text.text)
        assertEquals("1.000", transformation.filter(AnnotatedString("1000")).text.text)
        assertEquals("1.500.000", transformation.filter(AnnotatedString("1500000")).text.text)
        assertEquals("1.250,5", transformation.filter(AnnotatedString("1250.5")).text.text)
        assertEquals("1.250,50", transformation.filter(AnnotatedString("1250,50")).text.text)
        assertEquals(",5", transformation.filter(AnnotatedString(",5")).text.text)
    }

    @Test
    fun offset_mapping_is_valid_monotonic_and_reversible() {
        val samples = listOf("", "0", "1000", "1500000", "1250.50", ",5")
        for (raw in samples) {
            val result = transformation.filter(AnnotatedString(raw))
            val transformed = result.text.text
            val mapping = result.offsetMapping

            var prevTransformed = -1
            for (origOffset in 0..raw.length) {
                val tOffset = mapping.originalToTransformed(origOffset)
                assertTrue("originalToTransformed($origOffset) fuera de rango para '$raw'", tOffset in 0..transformed.length)
                assertTrue("originalToTransformed no es monótono para '$raw'", tOffset >= prevTransformed)
                prevTransformed = tOffset
                assertEquals(
                    "Roundtrip falló para '$raw' en offset $origOffset",
                    origOffset,
                    mapping.transformedToOriginal(tOffset)
                )
            }

            var prevOriginal = -1
            for (tOffset in 0..transformed.length) {
                val oOffset = mapping.transformedToOriginal(tOffset)
                assertTrue("transformedToOriginal($tOffset) fuera de rango para '$raw'", oOffset in 0..raw.length)
                assertTrue("transformedToOriginal no es monótono para '$raw'", oOffset >= prevOriginal)
                prevOriginal = oOffset
            }
        }

        // Verificar específicamente que tocar antes o después del punto en "1.000" mapea al índice 1 en "1000"
        val thousandMapping = transformation.filter(AnnotatedString("1000")).offsetMapping
        assertEquals(1, thousandMapping.transformedToOriginal(1))
        assertEquals(1, thousandMapping.transformedToOriginal(2))
    }
}
