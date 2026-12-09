package com.personal.financez.core.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Locale

class CurrencyCatalogTest {

    private val extendedCatalog = CurrencyLoader.defaultCurrencies + listOf(
        Currency("JPY", "Yen japonés", "🇯🇵"),
        Currency("GBP", "Libra esterlina", "🇬🇧"),
        Currency("BRL", "Real brasileño", "🇧🇷")
    )

    @Test
    fun resolveInitialCurrency_returns_matching_currency_for_valid_locale() {
        val resultUs = CurrencyLoader.resolveInitialCurrency(Locale.US, extendedCatalog)
        val resultJapan = CurrencyLoader.resolveInitialCurrency(Locale.JAPAN, extendedCatalog)
        val resultCo = CurrencyLoader.resolveInitialCurrency(Locale("es", "CO"), extendedCatalog)

        assertEquals("USD", resultUs.code)
        assertEquals("JPY", resultJapan.code)
        assertEquals("COP", resultCo.code)
    }

    @Test
    fun resolveInitialCurrency_falls_back_to_COP_for_locale_without_country_or_unknown() {
        val resultRoot = CurrencyLoader.resolveInitialCurrency(Locale.ROOT, extendedCatalog)
        val resultUnknown = CurrencyLoader.resolveInitialCurrency(Locale("es", "ZZ"), extendedCatalog)

        assertEquals("COP", resultRoot.code)
        assertEquals("COP", resultUnknown.code)
    }

    @Test
    fun resolveInitialCurrency_falls_back_to_COP_when_locale_currency_is_absent_or_catalog_empty() {
        val limitedCatalog = listOf(
            Currency("COP", "Peso colombiano", "🇨🇴"),
            Currency("USD", "Dólar estadounidense", "🇺🇸")
        )
        val resultAbsent = CurrencyLoader.resolveInitialCurrency(Locale.JAPAN, limitedCatalog)
        val resultEmpty = CurrencyLoader.resolveInitialCurrency(Locale.JAPAN, emptyList())

        assertEquals("COP", resultAbsent.code)
        assertEquals("COP", resultEmpty.code)
    }

    @Test
    fun filterAndOrderCurrencies_places_selected_currency_first_and_sorts_rest_alphabetically() {
        val ordered = CurrencyLoader.filterAndOrderCurrencies(
            currencies = extendedCatalog,
            query = "",
            selectedCode = "JPY"
        )

        assertEquals("JPY", ordered.first().code)
        val remainingNames = ordered.drop(1).map { it.name.unaccent().lowercase() }
        assertEquals(remainingNames.sorted(), remainingNames)
    }

    @Test
    fun filterAndOrderCurrencies_ignores_accents_case_and_surrounding_spaces() {
        val filtered = CurrencyLoader.filterAndOrderCurrencies(
            currencies = extendedCatalog,
            query = "  dolar  ",
            selectedCode = "COP"
        )

        assertEquals(listOf("USD"), filtered.map { it.code })
    }

    @Test
    fun filterAndOrderCurrencies_does_not_force_selected_currency_when_filter_excludes_it() {
        val filtered = CurrencyLoader.filterAndOrderCurrencies(
            currencies = extendedCatalog,
            query = "libra",
            selectedCode = "COP"
        )

        assertEquals(listOf("GBP"), filtered.map { it.code })
    }

    @Test
    fun filterAndOrderCurrencies_returns_empty_list_when_no_matches() {
        val filtered = CurrencyLoader.filterAndOrderCurrencies(
            currencies = extendedCatalog,
            query = "zzzz",
            selectedCode = "COP"
        )

        assertTrue(filtered.isEmpty())
    }

    @Test
    fun parseCurrenciesJson_loads_all_50_currencies_with_non_empty_symbols() {
        val assetFile = listOf(
            File("src/main/assets/currencies.json"),
            File("app/src/main/assets/currencies.json")
        ).first { it.exists() }

        val parsed = CurrencyLoader.parseCurrenciesJson(assetFile.readText())

        assertEquals(50, parsed.size)
        assertTrue(parsed.all { it.code.isNotBlank() && it.name.isNotBlank() && it.flagEmoji.isNotBlank() && it.symbol.isNotBlank() })

        val byCode = parsed.associateBy { it.code }
        assertEquals("$", byCode.getValue("COP").symbol)
        assertEquals("€", byCode.getValue("EUR").symbol)
        assertEquals("£", byCode.getValue("GBP").symbol)
        assertEquals("¥", byCode.getValue("JPY").symbol)
        assertEquals("S/", byCode.getValue("PEN").symbol)
    }
}
