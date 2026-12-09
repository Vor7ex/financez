package com.personal.financez.ui.onboarding

import com.personal.financez.core.utils.Currency
import com.personal.financez.core.utils.CurrencyLoader
import com.personal.financez.data.repository.UserPreferencesRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val jpy = Currency("JPY", "Yen japonés", "🇯🇵")
    private val extendedCatalog = CurrencyLoader.defaultCurrencies + jpy

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initial_state_is_loading_before_preferences_emit_and_transitions_directly_to_completed() = runTest {
        val sharedFlow = MutableSharedFlow<String?>(replay = 0)
        val repo = object : UserPreferencesRepository {
            override val baseCurrency: Flow<String?> = sharedFlow
            override suspend fun setBaseCurrency(currencyCode: String) = Unit
        }
        val viewModel = OnboardingViewModel(preferencesRepository = repo)

        assertTrue("El estado inicial debe ser Loading", viewModel.uiState.value is OnboardingUiState.Loading)

        sharedFlow.emit("COP")
        assertTrue("Debe pasar directo a Completed si ya hay moneda", viewModel.uiState.value is OnboardingUiState.Completed)
    }

    @Test
    fun initial_state_preselects_currency_from_locale_or_falls_back_to_cop() = runTest {
        val usRepo = FakeUserPreferencesRepository(initialCurrency = null)
        val usViewModel = OnboardingViewModel(
            preferencesRepository = usRepo,
            catalog = extendedCatalog,
            defaultLocaleProvider = { Locale.US }
        )

        val usState = usViewModel.uiState.value as OnboardingUiState.SelectCurrency
        assertEquals("USD", usState.selectedCurrency.code)

        val rootRepo = FakeUserPreferencesRepository(initialCurrency = null)
        val rootViewModel = OnboardingViewModel(
            preferencesRepository = rootRepo,
            catalog = extendedCatalog,
            defaultLocaleProvider = { Locale.ROOT }
        )

        val rootState = rootViewModel.uiState.value as OnboardingUiState.SelectCurrency
        assertEquals("COP", rootState.selectedCurrency.code)
    }

    @Test
    fun external_currency_from_locale_or_catalog_persists_as_sixth_quick_option_in_session() = runTest {
        val repo = FakeUserPreferencesRepository(initialCurrency = null)
        val viewModel = OnboardingViewModel(
            preferencesRepository = repo,
            catalog = extendedCatalog,
            defaultLocaleProvider = { Locale("es", "CO") }
        )

        viewModel.selectCurrency(jpy)
        var state = viewModel.uiState.value as OnboardingUiState.SelectCurrency
        assertEquals("JPY", state.selectedCurrency.code)
        assertEquals(6, state.quickSelectionCurrencies.size)
        assertTrue(state.quickSelectionCurrencies.any { it.code == "JPY" })

        val usd = CurrencyLoader.defaultCurrencies.first { it.code == "USD" }
        viewModel.selectCurrency(usd)
        state = viewModel.uiState.value as OnboardingUiState.SelectCurrency
        assertEquals("USD", state.selectedCurrency.code)
        assertEquals(6, state.quickSelectionCurrencies.size)
        assertTrue("La 6.ª moneda debe conservarse durante la sesión", state.quickSelectionCurrencies.any { it.code == "JPY" })
    }

    @Test
    fun confirming_currency_persists_base_currency_and_marks_onboarding_completed() = runTest {
        val fakeRepo = FakeUserPreferencesRepository(initialCurrency = null)
        val viewModel = OnboardingViewModel(preferencesRepository = fakeRepo)

        val usd = CurrencyLoader.defaultCurrencies.first { it.code == "USD" }
        viewModel.selectCurrency(usd)
        viewModel.confirmSelection()

        val currentCurrency = fakeRepo.baseCurrency.first()
        assertEquals("USD", currentCurrency)
        assertTrue("El estado debe indicar que se completó el onboarding", viewModel.uiState.value is OnboardingUiState.Completed)
    }

    @Test
    fun double_confirm_only_persists_once_while_submitting() = runTest {
        val gate = CompletableDeferred<Unit>()
        val fakeRepo = FakeUserPreferencesRepository(initialCurrency = null, persistGate = gate)
        val viewModel = OnboardingViewModel(preferencesRepository = fakeRepo)

        viewModel.confirmSelection()
        val submittingState = viewModel.uiState.value as OnboardingUiState.SelectCurrency
        assertTrue(submittingState.isSubmitting)

        viewModel.confirmSelection()
        assertEquals(1, fakeRepo.setCallsCount)

        gate.complete(Unit)
        assertTrue(viewModel.uiState.value is OnboardingUiState.Completed)
    }

    @Test
    fun failed_persistence_reenables_button_shows_error_and_allows_retry() = runTest {
        val fakeRepo = FakeUserPreferencesRepository(initialCurrency = null, shouldFailOnce = true)
        val viewModel = OnboardingViewModel(preferencesRepository = fakeRepo)

        val usd = CurrencyLoader.defaultCurrencies.first { it.code == "USD" }
        viewModel.selectCurrency(usd)
        viewModel.confirmSelection()

        val errorState = viewModel.uiState.value as OnboardingUiState.SelectCurrency
        assertFalse(errorState.isSubmitting)
        assertEquals(OnboardingViewModel.SAVE_ERROR_MESSAGE, errorState.errorMessage)
        assertEquals("USD", errorState.selectedCurrency.code)

        viewModel.selectCurrency(CurrencyLoader.defaultCurrencies.first { it.code == "COP" })
        val clearedErrorState = viewModel.uiState.value as OnboardingUiState.SelectCurrency
        assertNull(clearedErrorState.errorMessage)

        viewModel.confirmSelection()
        assertTrue(viewModel.uiState.value is OnboardingUiState.Completed)
        assertEquals("COP", fakeRepo.baseCurrency.first())
    }
}

class FakeUserPreferencesRepository(
    initialCurrency: String? = null,
    private val persistGate: CompletableDeferred<Unit>? = null,
    private var shouldFailOnce: Boolean = false
) : UserPreferencesRepository {
    private val currencyFlow = MutableStateFlow(initialCurrency)
    var setCallsCount: Int = 0
        private set

    override val baseCurrency: Flow<String?> = currencyFlow

    override suspend fun setBaseCurrency(currencyCode: String) {
        setCallsCount++
        persistGate?.await()
        if (shouldFailOnce) {
            shouldFailOnce = false
            throw IOException("Simulated disk error")
        }
        currencyFlow.value = currencyCode
    }
}
