package com.personal.financez.ui.account

import com.personal.financez.data.local.AccountEntity
import com.personal.financez.data.local.AccountType
import com.personal.financez.ui.dashboard.FakeAccountRepository
import com.personal.financez.ui.onboarding.FakeUserPreferencesRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CreateAccountViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initial_state_inherits_base_currency_and_disables_submit_until_valid() = runTest {
        val fakeRepo = FakeAccountRepository()
        val fakePrefs = FakeUserPreferencesRepository(initialCurrency = "USD")
        val viewModel = CreateAccountViewModel(fakeRepo, fakePrefs)

        val state = viewModel.uiState.value
        assertEquals("USD", state.currency)
        assertFalse(state.canSubmit)
        assertNull(state.nameError)
        assertNull(state.balanceError)
    }

    @Test
    fun name_validation_triggers_on_focus_lost_and_clears_when_corrected() = runTest {
        val fakeRepo = FakeAccountRepository()
        val fakePrefs = FakeUserPreferencesRepository(initialCurrency = "COP")
        val viewModel = CreateAccountViewModel(fakeRepo, fakePrefs)

        viewModel.updateName("   ")
        assertNull("No debe mostrar error antes de perder el foco", viewModel.uiState.value.nameError)

        viewModel.onNameFocusLost()
        assertNotNull("Debe mostrar error al perder foco con nombre vacío", viewModel.uiState.value.nameError)
        assertFalse(viewModel.uiState.value.canSubmit)

        viewModel.updateName("Billetera")
        assertNull("Debe limpiar el error en vivo al corregir", viewModel.uiState.value.nameError)
        assertTrue(viewModel.uiState.value.canSubmit)
    }

    @Test
    fun update_balance_sanitizes_invalid_chars_in_live_input() = runTest {
        val fakeRepo = FakeAccountRepository()
        val fakePrefs = FakeUserPreferencesRepository(initialCurrency = "COP")
        val viewModel = CreateAccountViewModel(fakeRepo, fakePrefs)

        viewModel.updateBalance("-12a50.509")
        assertEquals("1250.50", viewModel.uiState.value.balanceInput)
        assertNull(viewModel.uiState.value.balanceError)
    }

    @Test
    fun submitting_bank_and_cash_accounts_with_empty_balance_or_duplicate_names_succeeds() = runTest {
        val fakeRepo = FakeAccountRepository()
        val fakePrefs = FakeUserPreferencesRepository(initialCurrency = "COP")
        val viewModel = CreateAccountViewModel(fakeRepo, fakePrefs)

        viewModel.updateName("Ahorros")
        viewModel.updateType(AccountType.CUENTA_BANCARIA)
        assertTrue(viewModel.submit())

        viewModel.updateName("Ahorros")
        viewModel.updateType(AccountType.EFECTIVO)
        viewModel.updateBalance("250000")
        assertTrue(viewModel.submit())

        val accounts = fakeRepo.observeAccounts().first()
        assertEquals(2, accounts.size)
        assertEquals(0L, accounts[0].balance)
        assertNull(accounts[0].institutionId)
        assertEquals("COP", accounts[0].currency)
        assertEquals(250_000_00L, accounts[1].balance)
    }

    @Test
    fun submitting_while_in_progress_ignores_duplicate_calls_and_emits_dismiss() = runTest {
        val gate = CompletableDeferred<Unit>()
        val blockingRepo = object : FakeAccountRepository() {
            var createCalls = 0
            override suspend fun createAccount(account: AccountEntity) {
                createCalls++
                gate.await()
                super.createAccount(account)
            }
        }
        val fakePrefs = FakeUserPreferencesRepository(initialCurrency = "COP")
        val viewModel = CreateAccountViewModel(blockingRepo, fakePrefs)

        viewModel.updateName("Mi Alcancía")
        var dismissCount = 0
        val dismissJob = launch(UnconfinedTestDispatcher()) {
            viewModel.dismissEvent.collect { dismissCount++ }
        }

        val firstCall = async { viewModel.submit() }
        val secondCall = async { viewModel.submit() }

        assertFalse("Segunda llamada debe ser ignorada mientras guarda", secondCall.await())
        gate.complete(Unit)
        assertTrue(firstCall.await())
        assertEquals(1, blockingRepo.createCalls)
        assertEquals(1, dismissCount)
        dismissJob.cancel()
    }

    @Test
    fun submit_failure_re_enables_button_and_exposes_error_preserving_inputs() = runTest {
        val failingRepo = object : FakeAccountRepository() {
            override suspend fun createAccount(account: AccountEntity) {
                throw RuntimeException("Fallo de almacenamiento")
            }
        }
        val fakePrefs = FakeUserPreferencesRepository(initialCurrency = "COP")
        val viewModel = CreateAccountViewModel(failingRepo, fakePrefs)

        viewModel.updateName("Efectivo")
        viewModel.updateBalance("50000")

        val result = viewModel.submit()

        assertFalse(result)
        val state = viewModel.uiState.value
        assertFalse(state.isSubmitting)
        assertNotNull(state.submitError)
        assertEquals("Efectivo", state.name)
        assertEquals("50000", state.balanceInput)
        assertTrue(state.canSubmit)
    }

    @Test
    fun name_exceeding_max_length_and_balance_overflow_disable_submit_with_errors() = runTest {
        val fakeRepo = FakeAccountRepository()
        val fakePrefs = FakeUserPreferencesRepository(initialCurrency = "COP")
        val viewModel = CreateAccountViewModel(fakeRepo, fakePrefs)

        viewModel.updateName("a".repeat(51))
        assertNotNull(viewModel.uiState.value.nameError)
        assertFalse(viewModel.uiState.value.canSubmit)

        viewModel.onNameFocusLost()
        assertNotNull(viewModel.uiState.value.nameError)

        viewModel.updateName("a".repeat(50))
        assertNull(viewModel.uiState.value.nameError)
        assertTrue(viewModel.uiState.value.canSubmit)

        viewModel.updateBalance("99999999999999999999")
        viewModel.onBalanceFocusLost()
        assertTrue(viewModel.uiState.value.balanceTouched)
        assertNotNull(viewModel.uiState.value.balanceError)
        assertFalse(viewModel.uiState.value.canSubmit)

        viewModel.updateBalance("100000")
        assertNull(viewModel.uiState.value.balanceError)
        assertTrue(viewModel.uiState.value.canSubmit)
    }
}
