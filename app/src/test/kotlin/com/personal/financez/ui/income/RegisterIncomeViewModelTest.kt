package com.personal.financez.ui.income

import com.personal.financez.core.utils.MovementDateUtils
import com.personal.financez.data.local.AccountEntity
import com.personal.financez.data.local.AccountMovementType
import com.personal.financez.data.local.AccountType
import com.personal.financez.data.repository.BalanceOverflowException
import com.personal.financez.ui.dashboard.FakeAccountRepository
import com.personal.financez.ui.expense.FakeMovementRepository
import com.personal.financez.ui.onboarding.FakeUserPreferencesRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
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
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterIncomeViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val fixedToday = LocalDate.of(2026, 12, 10)
    private val fixedZone = ZoneId.of("America/Bogota")
    private val fixedNowMillis = 1_796_940_000_000L

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun single_account_is_auto_selected_and_multiple_accounts_require_explicit_selection() = runTest {
        val singleVm = RegisterIncomeViewModel(
            accountRepository = FakeAccountRepository(
                listOf(AccountEntity(id = "a1", name = "Ahorros", type = AccountType.CUENTA_BANCARIA, balance = 100_000_00L))
            ),
            movementRepository = FakeMovementRepository(),
            preferencesRepository = FakeUserPreferencesRepository("COP"),
            todayProvider = { fixedToday },
            nowMillisProvider = { fixedNowMillis },
            zoneId = fixedZone
        )
        assertEquals("a1", singleVm.uiState.value.selectedAccountId)

        val multiVm = RegisterIncomeViewModel(
            accountRepository = FakeAccountRepository(
                listOf(
                    AccountEntity(id = "a1", name = "Ahorros", type = AccountType.CUENTA_BANCARIA, balance = 100_000_00L),
                    AccountEntity(id = "a2", name = "Efectivo", type = AccountType.EFECTIVO, balance = 50_000_00L)
                )
            ),
            movementRepository = FakeMovementRepository(),
            preferencesRepository = FakeUserPreferencesRepository("COP"),
            todayProvider = { fixedToday },
            nowMillisProvider = { fixedNowMillis },
            zoneId = fixedZone
        )
        assertNull(multiVm.uiState.value.selectedAccountId)
    }

    @Test
    fun submit_registers_income_with_today_or_past_date_recovers_negative_and_emits_dismiss() = runTest {
        val account = AccountEntity(id = "a1", name = "Billetera", type = AccountType.EFECTIVO, balance = -30_000_00L)
        val movementRepo = FakeMovementRepository()
        val vm = RegisterIncomeViewModel(
            accountRepository = FakeAccountRepository(listOf(account)),
            movementRepository = movementRepo,
            preferencesRepository = FakeUserPreferencesRepository("COP"),
            todayProvider = { fixedToday },
            nowMillisProvider = { fixedNowMillis },
            zoneId = fixedZone
        )

        var dismissed = false
        val job = launch(testDispatcher) {
            vm.dismissEvent.collect { dismissed = true }
        }

        vm.updateAmount("50000")
        vm.updateConcept("  Nómina  ")
        vm.updateDate(fixedToday.minusDays(1))
        vm.updateNote("   ")
        assertTrue(vm.uiState.value.canSubmit)

        val result = vm.submit()
        assertTrue(result)
        assertTrue(dismissed)
        assertEquals(1, movementRepo.recorded.size)
        val saved = movementRepo.recorded.first()
        assertEquals(AccountMovementType.INGRESO, saved.type)
        assertEquals("a1", saved.originAccountId)
        assertEquals(50_000_00L, saved.amount)
        assertEquals("Nómina", saved.concept)
        assertNull(saved.note)
        assertEquals(
            MovementDateUtils.resolveMovementTimestamp(fixedToday.minusDays(1), fixedToday, fixedNowMillis, fixedZone),
            saved.timestamp
        )
        job.cancel()
    }

    @Test
    fun submit_with_today_date_preserves_exact_nowMillis_timestamp() = runTest {
        val movementRepo = FakeMovementRepository()
        val vm = RegisterIncomeViewModel(
            accountRepository = FakeAccountRepository(
                listOf(AccountEntity(id = "a1", name = "Ahorros", type = AccountType.CUENTA_BANCARIA, balance = 100_000_00L))
            ),
            movementRepository = movementRepo,
            preferencesRepository = FakeUserPreferencesRepository("COP"),
            todayProvider = { fixedToday },
            nowMillisProvider = { fixedNowMillis },
            zoneId = fixedZone
        )

        vm.updateAmount("12000")
        vm.updateConcept("Reembolso")
        assertTrue(vm.submit())
        assertEquals(1, movementRepo.recorded.size)
        assertEquals(fixedNowMillis, movementRepo.recorded.first().timestamp)
    }

    @Test
    fun onBlur_validations_live_clearing_incomplete_submit_future_date_and_error_recovery() = runTest {
        val accounts = listOf(
            AccountEntity(id = "a1", name = "Ahorros", type = AccountType.CUENTA_BANCARIA, balance = 100_000_00L),
            AccountEntity(id = "a2", name = "Efectivo", type = AccountType.EFECTIVO, balance = 50_000_00L)
        )
        val movementRepo = FakeMovementRepository()
        val vm = RegisterIncomeViewModel(
            accountRepository = FakeAccountRepository(accounts),
            movementRepository = movementRepo,
            preferencesRepository = FakeUserPreferencesRepository("COP"),
            todayProvider = { fixedToday },
            nowMillisProvider = { fixedNowMillis },
            zoneId = fixedZone
        )

        // Sin errores prematuros al abrir
        assertNull(vm.uiState.value.accountError)
        assertNull(vm.uiState.value.amountError)
        assertNull(vm.uiState.value.conceptError)
        assertNull(vm.uiState.value.noteError)
        assertFalse(vm.uiState.value.canSubmit)

        // Intentar enviar incompleto revela todos los errores obligatorios sin guardar
        assertFalse(vm.submit())
        assertTrue(vm.uiState.value.accountTouched)
        assertTrue(vm.uiState.value.amountTouched)
        assertTrue(vm.uiState.value.conceptTouched)
        assertTrue(vm.uiState.value.noteTouched)
        assertEquals("Selecciona una cuenta", vm.uiState.value.accountError)
        assertEquals("El monto debe ser mayor a cero", vm.uiState.value.amountError)
        assertEquals("El concepto es obligatorio", vm.uiState.value.conceptError)
        assertTrue(movementRepo.recorded.isEmpty())

        vm.onAccountSelectorDismissed()
        assertEquals("Selecciona una cuenta", vm.uiState.value.accountError)
        vm.selectAccount("a2")
        assertNull(vm.uiState.value.accountError)

        // Sanitización en vivo
        vm.updateAmount("abc-12.345")
        assertEquals("12.34", vm.uiState.value.amountInput)
        vm.updateAmount("0")
        vm.onAmountFocusLost()
        assertEquals("El monto debe ser mayor a cero", vm.uiState.value.amountError)
        vm.updateAmount("15000")
        assertNull(vm.uiState.value.amountError)

        vm.updateConcept("   ")
        vm.onConceptFocusLost()
        assertEquals("El concepto es obligatorio", vm.uiState.value.conceptError)
        vm.updateConcept("a".repeat(81))
        assertEquals("El concepto no puede superar los 80 caracteres", vm.uiState.value.conceptError)
        vm.updateConcept("Venta")
        assertNull(vm.uiState.value.conceptError)

        vm.updateNote("n".repeat(201))
        vm.onNoteFocusLost()
        assertEquals("La nota no puede superar los 200 caracteres", vm.uiState.value.noteError)
        vm.updateNote("Nota válida")
        assertNull(vm.uiState.value.noteError)

        vm.updateDate(fixedToday.plusDays(1))
        assertEquals(fixedToday, vm.uiState.value.selectedDate)

        assertTrue(vm.uiState.value.canSubmit)

        movementRepo.errorToThrow = BalanceOverflowException("Overflow")
        assertFalse(vm.submit())
        assertEquals("El saldo resultante excede el límite máximo permitido.", vm.uiState.value.submitError)
        assertFalse(vm.uiState.value.isSubmitting)

        movementRepo.errorToThrow = IllegalStateException("Fallo DB")
        assertFalse(vm.submit())
        assertEquals("No se pudo guardar el ingreso. Intenta de nuevo.", vm.uiState.value.submitError)
        assertEquals("15000", vm.uiState.value.amountInput)
        assertEquals("Venta", vm.uiState.value.concept)
    }

    @Test
    fun submit_blocks_concurrent_double_submission_while_isSubmitting() = runTest {
        val gate = CompletableDeferred<Unit>()
        val movementRepo = FakeMovementRepository(onBeforeRegister = { gate.await() })
        val vm = RegisterIncomeViewModel(
            accountRepository = FakeAccountRepository(
                listOf(AccountEntity(id = "a1", name = "Ahorros", type = AccountType.CUENTA_BANCARIA, balance = 100_000_00L))
            ),
            movementRepository = movementRepo,
            preferencesRepository = FakeUserPreferencesRepository("COP"),
            todayProvider = { fixedToday },
            nowMillisProvider = { fixedNowMillis },
            zoneId = fixedZone
        )

        vm.updateAmount("10000")
        vm.updateConcept("Nómina")

        val first = async(testDispatcher) { vm.submit() }
        assertTrue(vm.uiState.value.isSubmitting)
        assertFalse(vm.uiState.value.canSubmit)

        val second = vm.submit()
        assertFalse(second)

        gate.complete(Unit)
        assertTrue(first.await())
        assertEquals(1, movementRepo.recorded.size)
        assertFalse(vm.uiState.value.isSubmitting)
    }
}
