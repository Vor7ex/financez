package com.personal.financez.core.utils

import java.math.BigInteger
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private val HUNDRED_CENTS = BigInteger.valueOf(100L)

/**
 * Formatea un valor monetario almacenado en centavos (`Long`) a una representación legible
 * con signo, símbolo propio de la divisa y separadores de miles/decimales (sin sufijo ISO).
 */
fun Long.formatMoney(
    currencyCode: String = "COP",
    showDecimalsAlways: Boolean = false,
    symbol: String? = null
): String {
    return BigInteger.valueOf(this).formatMoney(
        currencyCode = currencyCode,
        showDecimalsAlways = showDecimalsAlways,
        symbol = symbol
    )
}

/**
 * Formatea un valor monetario almacenado en centavos (`BigInteger`) con precisión arbitraria,
 * signo, símbolo propio de la divisa y separadores de miles/decimales (sin sufijo ISO).
 */
fun BigInteger.formatMoney(
    currencyCode: String = "COP",
    showDecimalsAlways: Boolean = false,
    symbol: String? = null
): String {
    val isNegative = signum() < 0
    val absValue = abs()
    val divRem = absValue.divideAndRemainder(HUNDRED_CENTS)
    val integerPart = divRem[0]
    val decimalPart = divRem[1].toInt()

    val symbols = DecimalFormatSymbols(Locale("es", "CO")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    val formatter = DecimalFormat("#,##0", symbols)
    val formattedInteger = formatter.format(integerPart)

    val sign = if (isNegative) "-" else ""
    val resolvedSymbol = (symbol ?: CurrencyLoader.getSymbolForCurrency(currencyCode)).trim()
    val formattedAmount = if (showDecimalsAlways || decimalPart > 0) {
        val formattedDecimals = decimalPart.toString().padStart(2, '0')
        "$formattedInteger,$formattedDecimals"
    } else {
        formattedInteger
    }

    return if (resolvedSymbol.isNotEmpty()) {
        "$sign$resolvedSymbol $formattedAmount"
    } else {
        "$sign$formattedAmount"
    }
}
