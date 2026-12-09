package com.personal.financez.core.utils

import android.content.Context
import org.json.JSONArray
import java.util.Locale

/**
 * Modelo inmutable para representar una divisa con su código, nombre, bandera emoji y símbolo monetario.
 */
data class Currency(
    val code: String,
    val name: String,
    val flagEmoji: String = getFlagForCurrency(code),
    val symbol: String = CurrencyLoader.getSymbolForCurrency(code)
) {
    /**
     * Valida si la divisa coincide con la búsqueda (por código o nombre, ignorando acentos y mayúsculas).
     */
    fun matchesQuery(query: String): Boolean {
        if (query.isBlank()) return true
        val normalizedQuery = query.trim().unaccent().lowercase()
        val normalizedCode = code.unaccent().lowercase()
        val normalizedName = name.unaccent().lowercase()
        return normalizedCode.contains(normalizedQuery) || normalizedName.contains(normalizedQuery)
    }
}

/**
 * Catálogo y cargador diferido de divisas desde assets/currencies.json.
 */
object CurrencyLoader {

    private var cachedCurrencies: List<Currency>? = null
    private var cachedSymbolsByCode: Map<String, String> = emptyMap()

    private val fallbackSymbolsByCode = mapOf(
        "COP" to "$",
        "USD" to "$",
        "EUR" to "€",
        "MXN" to "$",
        "ARS" to "$",
        "GBP" to "£",
        "JPY" to "¥",
        "CNY" to "¥",
        "BRL" to "R$",
        "PEN" to "S/",
        "CHF" to "Fr.",
        "KRW" to "₩",
        "INR" to "₹",
        "TRY" to "₺",
        "ILS" to "₪",
        "AED" to "AED",
        "SAR" to "SAR",
        "QAR" to "QAR"
    )

    /**
     * Monedas más utilizadas en la región para selección rápida inicial (COP de primera).
     */
    val defaultCurrencies = listOf(
        Currency("COP", "Peso colombiano", "🇨🇴", "$"),
        Currency("USD", "Dólar estadounidense", "🇺🇸", "$"),
        Currency("EUR", "Euro", "🇪🇺", "€"),
        Currency("MXN", "Peso mexicano", "🇲🇽", "$"),
        Currency("ARS", "Peso argentino", "🇦🇷", "$")
    )

    /**
     * Devuelve el símbolo monetario asociado a un código ISO, priorizando los símbolos
     * cargados desde assets/currencies.json y usando un mapa determinista como respaldo.
     */
    fun getSymbolForCurrency(code: String): String {
        val normalized = code.trim().uppercase()
        if (normalized.isEmpty()) return ""
        return cachedSymbolsByCode[normalized]
            ?: fallbackSymbolsByCode[normalized]
            ?: runCatching { java.util.Currency.getInstance(normalized).getSymbol(Locale.US) }.getOrNull().orEmpty()
    }

    /**
     * Parsea el JSON de divisas desde assets/currencies.json.
     */
    fun parseCurrenciesJson(jsonString: String): List<Currency> {
        val jsonArray = JSONArray(jsonString)
        val result = mutableListOf<Currency>()

        for (i in 0 until jsonArray.length()) {
            val item = jsonArray.getJSONObject(i)
            val code = item.getString("code")
            val name = item.getString("name")
            val flag = item.optString("flag").ifBlank { getFlagForCurrency(code) }
            val symbol = item.optString("symbol").ifBlank { getSymbolForCurrency(code) }
            result.add(Currency(code = code, name = name, flagEmoji = flag, symbol = symbol))
        }
        return result
    }

    /**
     * Carga diferida (lazy) del catálogo completo de 50 divisas solo cuando el usuario lo solicita.
     */
    fun loadAllCurrencies(context: Context): List<Currency> {
        cachedCurrencies?.let { return it }

        return try {
            val jsonString = context.assets.open("currencies.json")
                .bufferedReader()
                .use { it.readText() }

            val result = parseCurrenciesJson(jsonString)
            cachedCurrencies = result
            cachedSymbolsByCode = result.associate { it.code.uppercase() to it.symbol }
            result
        } catch (e: Exception) {
            defaultCurrencies
        }
    }

    /**
     * Resuelve la moneda inicial según la configuración regional del dispositivo,
     * usando COP (Peso colombiano) como fallback si no existe coincidencia en el catálogo.
     */
    fun resolveInitialCurrency(
        locale: Locale = Locale.getDefault(),
        catalog: List<Currency> = defaultCurrencies
    ): Currency {
        val effectiveCatalog = if (catalog.isNotEmpty()) catalog else defaultCurrencies
        val localeCode = runCatching { java.util.Currency.getInstance(locale).currencyCode }.getOrNull()
        val matched = localeCode?.let { code ->
            effectiveCatalog.firstOrNull { it.code.equals(code, ignoreCase = true) }
        }
        return matched
            ?: effectiveCatalog.firstOrNull { it.code.equals("COP", ignoreCase = true) }
            ?: defaultCurrencies.first()
    }

    /**
     * Filtra el catálogo por texto de búsqueda y ubica primero la moneda seleccionada,
     * ordenando el resto alfabéticamente por nombre normalizado.
     */
    fun filterAndOrderCurrencies(
        currencies: List<Currency>,
        query: String,
        selectedCode: String
    ): List<Currency> {
        val filtered = currencies.filter { it.matchesQuery(query) }
        val selected = filtered.firstOrNull { it.code.equals(selectedCode, ignoreCase = true) }
        val others = filtered
            .filterNot { selected != null && it.code.equals(selected.code, ignoreCase = true) }
            .sortedBy { it.name.unaccent().lowercase() }
        return if (selected != null) listOf(selected) + others else others
    }
}
