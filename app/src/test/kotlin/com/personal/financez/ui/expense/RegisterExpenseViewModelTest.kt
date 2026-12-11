package com.personal.financez.ui.expense

import com.personal.financez.core.utils.MovementDateUtils
import com.personal.financez.data.local.AccountEntity
import com.personal.financez.data.local.AccountMovementEntity
import com.personal.financez.data.local.AccountMovementType
import com.personal.financez.data.local.AccountType
import com.personal.financez.data.repository.BalanceOverflowException
import com.personal.financez.data.repository.MovementRepository
import com.personal.financez.ui.dashboard.FakeAccountRepository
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
class RegisterExpenseViewModelTest {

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
        val singleVm = RegisterExpenseViewModel(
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

        val multiVm = RegisterExpenseViewModel(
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
    fun submit_registers_expense_with_today_or_past_date_allows_negative_and_emits_dismiss() = runTest {
        val account = AccountEntity(id = "a1", name = "Billetera", type = AccountType.EFECTIVO, balance = 20_000_00L)
        val movementRepo = FakeMovementRepository()
        val vm = RegisterExpenseViewModel(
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
        vm.updateConcept("  Almuerzo  ")
        vm.updateDate(fixedToday.minusDays(1))
        vm.updateNote("   ")
        assertTrue(vm.uiState.value.canSubmit)

        val result = vm.submit()
        assertTrue(result)
        assertTrue(dismissed)
        assertEquals(1, movementRepo.recorded.size)
        val saved = movementRepo.recorded.first()
        assertEquals("a1", saved.originAccountId)
        assertEquals(50_000_00L, saved.amount)
        assertEquals("Almuerzo", saved.concept)
        assertNull(saved.note)
        assertEquals(
            MovementDateUtils.resolveMovementTimestamp(fixedToday.minusDays(1), fixedToday, fixedNowMillis, fixedZone),
            saved.timestamp
        )
        job.cancel()
    }

    @Test
    fun onBlur_validations_live_clearing_future_date_rejection_and_error_recovery() = runTest {
        val accounts = listOf(
            AccountEntity(id = "a1", name = "Ahorros", type = AccountType.CUENTA_BANCARIA, balance = 100_000_00L),
            AccountEntity(id = "a2", name = "Efectivo", type = AccountType.EFECTIVO, balance = 50_000_00L)
        )
        val movementRepo = FakeMovementRepository()
        val vm = RegisterExpenseViewModel(
            accountRepository = FakeAccountRepository(accounts),
            movementRepository = movementRepo,
            preferencesRepository = FakeUserPreferencesRepository("COP"),
            todayProvider = { fixedToday },
            nowMillisProvider = { fixedNowMillis },
            zoneId = fixedZone
        )

        assertNull(vm.uiState.value.accountError)
        assertNull(vm.uiState.value.amountError)
        assertNull(vm.uiState.value.conceptError)
        assertNull(vm.uiState.value.noteError)
        assertFalse(vm.uiState.value.canSubmit)

        vm.onAccountSelectorDismissed()
        assertEquals("Selecciona una cuenta", vm.uiState.value.accountError)
        vm.selectAccount("a2")
        assertNull(vm.uiState.value.accountError)

        vm.onAmountFocusLost()
        assertEquals("El monto debe ser mayor a cero", vm.uiState.value.amountError)
        vm.updateAmount("0")
        assertEquals("El monto debe ser mayor a cero", vm.uiState.value.amountError)
        vm.updateAmount("15000")
        assertNull(vm.uiState.value.amountError)

        vm.updateConcept("   ")
        vm.onConceptFocusLost()
        assertEquals("El concepto es obligatorio", vm.uiState.value.conceptError)
        vm.updateConcept("a".repeat(81))
        assertEquals("El concepto no puede superar los 80 caracteres", vm.uiState.value.conceptError)
        vm.updateConcept("Almuerzo")
        assertNull(vm.uiState.value.conceptError)

        vm.updateNote("n".repeat(201))
        assertEquals("La nota no puede superar los 200 caracteres", vm.uiState.value.noteError)
        vm.updateNote("Nota válida")
        assertNull(vm.uiState.value.noteError)

        vm.updateDate(fixedToday.plusDays(1))
        assertEquals(fixedToday, vm.uiState.value.selectedDate)

        assertTrue(vm.uiState.value.canSubmit)

        movementRepo.errorToThrow = BalanceOverflowException("Overflow")
        assertFalse(vm.submit())
        assertEquals("El saldo resultante excede el límite mínimo permitido.", vm.uiState.value.submitError)
        assertFalse(vm.uiState.value.isSubmitting)

        movementRepo.errorToThrow = IllegalStateException("Fallo DB")
        assertFalse(vm.submit())
        assertEquals("No se pudo guardar el gasto. Intenta de nuevo.", vm.uiState.value.submitError)
        assertEquals("15000", vm.uiState.value.amountInput)
        assertEquals("Almuerzo", vm.uiState.value.concept)
    }

    @Test
    fun submit_blocks_concurrent_double_submission_while_isSubmitting() = runTest {
        val gate = CompletableDeferred<Unit>()
        val movementRepo = FakeMovementRepository(onBeforeRegister = { gate.await() })
        val vm = RegisterExpenseViewModel(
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
        vm.updateConcept("Café")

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

    @Test
    fun onNoteFocusLost_validates_note_length_and_clears_when_corrected() = runTest {
        val vm = RegisterExpenseViewModel(
            accountRepository = FakeAccountRepository(
                listOf(AccountEntity(id = "a1", name = "Ahorros", type = AccountType.CUENTA_BANCARIA, balance = 100_000_00L))
            ),
            movementRepository = FakeMovementRepository(),
            preferencesRepository = FakeUserPreferencesRepository("COP"),
            todayProvider = { fixedToday },
            nowMillisProvider = { fixedNowMillis },
            zoneId = fixedZone
        )

        vm.updateNote("x".repeat(201))
        vm.onNoteFocusLost()
        assertTrue(vm.uiState.value.noteTouched)
        assertEquals("La nota no puede superar los 200 caracteres", vm.uiState.value.noteError)

        vm.updateNote("Detalle válido")
        assertNull(vm.uiState.value.noteError)

        vm.updateNote("")
        assertNull(vm.uiState.value.noteError)
    }

    @Test
    fun submit_with_today_date_preserves_exact_nowMillis_timestamp() = runTest {
        val movementRepo = FakeMovementRepository()
        val vm = RegisterExpenseViewModel(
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
        vm.updateConcept("Desayuno")
        assertTrue(vm.submit())
        assertEquals(1, movementRepo.recorded.size)
        assertEquals(fixedNowMillis, movementRepo.recorded.first().timestamp)
    }
}

class FakeMovementRepository(
    var errorToThrow: Exception? = null,
    var onBeforeRegister: (suspend () -> Unit)? = null
) : MovementRepository {
    val recorded = mutableListOf<AccountMovementEntity>()

    override fun observeMovementsBetween(
        startTime: Long,
        endTime: Long
    ): kotlinx.coroutines.flow.Flow<List<AccountMovementEntity>> =
        kotlinx.coroutines.flow.flowOf(recorded.filter { it.timestamp in startTime..endTime })

    override fun observeTotalMovementCount(): kotlinx.coroutines.flow.Flow<Int> =
        kotlinx.coroutines.flow.flowOf(recorded.size)

    override suspend fun registerExpense(
        accountId: String,
        amountCents: Long,
        concept: String,
        timestamp: Long,
        note: String?
    ): AccountMovementEntity {
        onBeforeRegister?.invoke()
        errorToThrow?.let { throw it }
        val entity = AccountMovementEntity(
            type = AccountMovementType.GASTO,
            amount = amountCents,
            originAccountId = accountId,
            timestamp = timestamp,
            concept = concept,
            note = note
        )
        recorded.add(entity)
        return entity
    }

    override suspend fun registerIncome(
        accountId: String,
        amountCents: Long,
        concept: String,
        timestamp: Long,
        note: String?
    ): AccountMovementEntity {
        onBeforeRegister?.invoke()
        errorToThrow?.let { throw it }
        val entity = AccountMovementEntity(
            type = AccountMovementType.INGRESO,
            amount = amountCents,
            originAccountId = accountId,
            timestamp = timestamp,
            concept = concept,
            note = note
        )
        recorded.add(entity)
        return entity
    }
}
