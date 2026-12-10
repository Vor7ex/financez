package com.personal.financez.core.utils

import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext
import kotlin.math.roundToInt

private val HUNDRED = BigDecimal.valueOf(100L)
private const val STRICTLY_LESS_THAN_HUNDRED_PERCENT = 99.9999

/**
 * Calcula el porcentaje exacto de participación (`0.0..100.0`) usando aritmética decimal
 * de alta precisión para evitar desbordamientos o pérdida de cifras significativas en saldos grandes.
 */
fun calculateSharePercent(part: BigInteger, total: BigInteger): Double {
    if (total <= BigInteger.ZERO || part <= BigInteger.ZERO) return 0.0
    if (part >= total) return 100.0

    val exact = BigDecimal(part)
        .multiply(HUNDRED)
        .divide(BigDecimal(total), MathContext.DECIMAL128)
        .toDouble()

    if (!exact.isFinite() || exact <= 0.0) return Double.MIN_VALUE
    if (exact >= 100.0) return STRICTLY_LESS_THAN_HUNDRED_PERCENT
    return exact
}

/**
 * Formatea un porcentaje de participación (0.0..100.0) en formato español con coma decimal
 * cuando tiene parte decimal significativa, u omitiendo decimales en 0% y 100%.
 */
fun Double.formatSharePercent(): String {
    if (!isFinite() || this <= 0.0) return "0%"
    if (this >= 100.0) return "100%"

    val tenths = (this * 10.0).roundToInt()
    if (tenths <= 0) return "<0,1%"
    if (tenths >= 1000) return ">99,9%"

    return "${tenths / 10},${tenths % 10}%"
}
