package com.personal.financez.core.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CurrencyCatalogTest {

    private val extendedCatalog = CurrencyLoader.defaultCurrencies + listOf(
        Currency("JPY", "Yen japonés", "🇯🇵"),
        Currency("GBP", "Libra esterlina", "🇬🇧"),
        Currency("BRL", "Real brasileño", "🇧🇷")
    )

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
