package com.personal.financez.ui.dashboard

import com.personal.financez.core.utils.MovementDirectionFilter
import com.personal.financez.core.utils.MovementPeriodFilter
import com.personal.financez.core.utils.formatSharePercent
import com.personal.financez.data.local.AccountEntity
import com.personal.financez.data.local.AccountMovementEntity
import com.personal.financez.data.local.AccountMovementType
import com.personal.financez.data.local.AccountType
import com.personal.financez.data.local.FinancialInstitutionEntity
import com.personal.financez.data.repository.AccountRepository
import com.personal.financez.data.repository.MovementRepository
import com.personal.financez.ui.onboarding.FakeUserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.math.BigInteger
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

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
    fun initial_dashboard_state_shows_empty_welcome_when_no_accounts_exist() = runTest {
        val fakeAccountRepo = FakeAccountRepository(initialAccounts = emptyList())
        val fakePrefsRepo = FakeUserPreferencesRepository(initialCurrency = "COP")

        val viewModel = DashboardViewModel(
            accountRepository = fakeAccountRepo,
            preferencesRepository = fakePrefsRepo,
            movementRepository = FakeDashboardMovementRepository()
        )

        val state = viewModel.uiState.value
        assertTrue("Con 0 cuentas debe mostrar el estado Empty", state is DashboardUiState.Empty)
        assertEquals("COP", (state as DashboardUiState.Empty).baseCurrency)
    }

    @Test
    fun dashboard_state_exposes_accounts_and_net_worth_when_accounts_exist() = runTest {
        val initialAccounts = listOf(
            AccountEntity(id = "1", name = "Bancolombia", type = AccountType.CUENTA_BANCARIA, institutionId = "bancolombia", balance = 2_000_000_00L),
            AccountEntity(id = "2", name = "Efectivo", type = AccountType.EFECTIVO, balance = 500_000_00L)
        )
        val fakeAccountRepo = FakeAccountRepository(initialAccounts = initialAccounts)
        val fakePrefsRepo = FakeUserPreferencesRepository(initialCurrency = "COP")

        val viewModel = DashboardViewModel(
            accountRepository = fakeAccountRepo,
            preferencesRepository = fakePrefsRepo,
            movementRepository = FakeDashboardMovementRepository()
        )

        val state = viewModel.uiState.value
        assertTrue("Cuando hay cuentas debe mostrar Success", state is DashboardUiState.Success)
        val successState = state as DashboardUiState.Success
        assertEquals(2, successState.accounts.size)
        assertEquals(2_500_000_00L, successState.consolidatedNetWorth)
        assertEquals("COP", successState.baseCurrency)
    }

    @Test
    fun switching_dashboard_tab_toggles_between_net_worth_and_accounts() = runTest {
        val initialAccounts = listOf(
            AccountEntity(id = "1", name = "Bancolombia", type = AccountType.CUENTA_BANCARIA, institutionId = "bancolombia", balance = 2_000_000_00L)
        )
        val fakeAccountRepo = FakeAccountRepository(initialAccounts = initialAccounts)
        val fakePrefsRepo = FakeUserPreferencesRepository(initialCurrency = "COP")

        val viewModel = DashboardViewModel(
            accountRepository = fakeAccountRepo,
            preferencesRepository = fakePrefsRepo,
            movementRepository = FakeDashboardMovementRepository()
        )

        val initialState = viewModel.uiState.value as DashboardUiState.Success
        assertEquals(DashboardTab.PATRIMONIO, initialState.selectedTab)

        viewModel.selectTab(DashboardTab.CUENTAS)
        val accountsTabState = viewModel.uiState.value as DashboardUiState.Success
        assertEquals(DashboardTab.CUENTAS, accountsTabState.selectedTab)

        viewModel.selectTab(DashboardTab.PATRIMONIO)
        val netWorthTabState = viewModel.uiState.value as DashboardUiState.Success
        assertEquals(DashboardTab.PATRIMONIO, netWorthTabState.selectedTab)
    }

    @Test
    fun consolidated_net_worth_filters_by_base_currency_and_supports_zero_balance_and_duplicate_names() = runTest {
        val initialAccounts = listOf(
            AccountEntity(id = "1", name = "Ahorros", type = AccountType.CUENTA_BANCARIA, balance = 0L, currency = "COP"),
            AccountEntity(id = "2", name = "Ahorros", type = AccountType.EFECTIVO, balance = 100_000_00L, currency = "COP"),
            AccountEntity(id = "3", name = "Extranjera", type = AccountType.CUENTA_BANCARIA, balance = 500_00L, currency = "USD")
        )
        val fakeAccountRepo = FakeAccountRepository(initialAccounts = initialAccounts)
        val fakePrefsRepo = FakeUserPreferencesRepository(initialCurrency = "COP")

        val viewModel = DashboardViewModel(fakeAccountRepo, FakeDashboardMovementRepository(), fakePrefsRepo)

        val state = viewModel.uiState.value as DashboardUiState.Success
        assertEquals(3, state.accounts.size)
        assertEquals(100_000_00L, state.consolidatedNetWorth)
        assertEquals("COP", state.baseCurrency)
    }

    @Test
    fun empty_state_preserves_selected_tab_and_transitions_to_success_on_zero_balance_account() = runTest {
        val fakeAccountRepo = FakeAccountRepository(initialAccounts = emptyList())
        val fakePrefsRepo = FakeUserPreferencesRepository(initialCurrency = "COP")

        val viewModel = DashboardViewModel(fakeAccountRepo, FakeDashboardMovementRepository(), fakePrefsRepo)
        viewModel.selectTab(DashboardTab.CUENTAS)

        val emptyState = viewModel.uiState.value as DashboardUiState.Empty
        assertEquals(DashboardTab.CUENTAS, emptyState.selectedTab)

        fakeAccountRepo.createAccount(
            AccountEntity(id = "1", name = "Billetera", type = AccountType.EFECTIVO, balance = 0L, currency = "COP")
        )

        val successState = viewModel.uiState.value as DashboardUiState.Success
        assertEquals(DashboardTab.CUENTAS, successState.selectedTab)
        assertEquals(0L, successState.consolidatedNetWorth)
        assertEquals(0.0, successState.summary.bankSharePercent, 0.001)
        assertEquals(0.0, successState.summary.cashSharePercent, 0.001)
    }

    @Test
    fun patrimony_summary_computes_composition_and_descending_distribution_for_base_currency() = runTest {
        val initialAccounts = listOf(
            AccountEntity(id = "1", name = "Alcancía", type = AccountType.EFECTIVO, balance = 150_000_00L, currency = "COP"),
            AccountEntity(id = "2", name = "Ahorros Bancolombia", type = AccountType.CUENTA_BANCARIA, balance = 4_850_000_00L, currency = "COP"),
            AccountEntity(id = "3", name = "Billetera", type = AccountType.EFECTIVO, balance = 380_000_00L, currency = "COP"),
            AccountEntity(id = "4", name = "Cuenta Nu", type = AccountType.CUENTA_BANCARIA, balance = 1_920_000_00L, currency = "COP"),
            AccountEntity(id = "5", name = "Cuenta USD", type = AccountType.CUENTA_BANCARIA, balance = 500_00L, currency = "USD")
        )
        val fakeAccountRepo = FakeAccountRepository(initialAccounts = initialAccounts)
        val fakePrefsRepo = FakeUserPreferencesRepository(initialCurrency = "COP")

        val viewModel = DashboardViewModel(fakeAccountRepo, FakeDashboardMovementRepository(), fakePrefsRepo)
        val summary = (viewModel.uiState.value as DashboardUiState.Success).summary

        assertEquals(BigInteger.valueOf(7_300_000_00L), summary.totalBalance)
        assertEquals(4, summary.accountCount)
        assertEquals(BigInteger.valueOf(6_770_000_00L), summary.bankBalance)
        assertEquals(BigInteger.valueOf(530_000_00L), summary.cashBalance)
        assertEquals(92.739, summary.bankSharePercent, 0.01)
        assertEquals(7.260, summary.cashSharePercent, 0.01)
        assertEquals(
            listOf("Ahorros Bancolombia", "Cuenta Nu", "Billetera", "Alcancía"),
            summary.distribution.map { it.account.name }
        )
    }

    @Test
    fun patrimony_summary_handles_single_type_hundred_percent_share() = runTest {
        val initialAccounts = listOf(
            AccountEntity(id = "1", name = "Efectivo", type = AccountType.EFECTIVO, balance = 200_000_00L, currency = "COP")
        )
        val viewModel = DashboardViewModel(
            accountRepository = FakeAccountRepository(initialAccounts),
            preferencesRepository = FakeUserPreferencesRepository(initialCurrency = "COP"),
            movementRepository = FakeDashboardMovementRepository()
        )

        val summary = (viewModel.uiState.value as DashboardUiState.Success).summary
        assertEquals(BigInteger.ZERO, summary.bankBalance)
        assertEquals(BigInteger.valueOf(200_000_00L), summary.cashBalance)
        assertEquals(0.0, summary.bankSharePercent, 0.001)
        assertEquals(100.0, summary.cashSharePercent, 0.001)
    }

    @Test
    fun patrimony_summary_handles_large_15_plus_digit_accounts_exceeding_long_max_without_overflow() = runTest {
        val twoAccounts = listOf(
            AccountEntity(id = "1", name = "Banco", type = AccountType.CUENTA_BANCARIA, balance = 50_000_000_000_000_000_00L, currency = "COP"),
            AccountEntity(id = "2", name = "Caja", type = AccountType.EFECTIVO, balance = 50_000_000_000_000_000_00L, currency = "COP")
        )
        val viewModelTwo = DashboardViewModel(
            accountRepository = FakeAccountRepository(twoAccounts),
            preferencesRepository = FakeUserPreferencesRepository(initialCurrency = "COP"),
            movementRepository = FakeDashboardMovementRepository()
        )
        val summaryTwo = (viewModelTwo.uiState.value as DashboardUiState.Success).summary
        assertEquals(BigInteger("10000000000000000000"), summaryTwo.totalBalance)
        assertTrue(summaryTwo.hasPositiveBalance)
        assertEquals("50,0%", summaryTwo.bankSharePercent.formatSharePercent())
        assertEquals("50,0%", summaryTwo.cashSharePercent.formatSharePercent())

        val threeAccounts = listOf(
            AccountEntity(id = "1", name = "C1", type = AccountType.CUENTA_BANCARIA, balance = 70_000_000_000_000_000_00L, currency = "COP"),
            AccountEntity(id = "2", name = "C2", type = AccountType.CUENTA_BANCARIA, balance = 70_000_000_000_000_000_00L, currency = "COP"),
            AccountEntity(id = "3", name = "C3", type = AccountType.EFECTIVO, balance = 70_000_000_000_000_000_00L, currency = "COP")
        )
        val viewModelThree = DashboardViewModel(
            accountRepository = FakeAccountRepository(threeAccounts),
            preferencesRepository = FakeUserPreferencesRepository(initialCurrency = "COP"),
            movementRepository = FakeDashboardMovementRepository()
        )
        val summaryThree = (viewModelThree.uiState.value as DashboardUiState.Success).summary
        assertEquals(BigInteger("21000000000000000000"), summaryThree.totalBalance)
        summaryThree.distribution.forEach { item ->
            assertEquals("33,3%", item.sharePercent.formatSharePercent())
        }
    }

    @Test
    fun patrimony_summary_preserves_truthful_shares_for_extreme_large_and_small_accounts() = runTest {
        val accounts = listOf(
            AccountEntity(id = "1", name = "Tesoro", type = AccountType.CUENTA_BANCARIA, balance = 90_000_000_000_000_000_00L, currency = "COP"),
            AccountEntity(id = "2", name = "Billetera", type = AccountType.EFECTIVO, balance = 500_000_00L, currency = "COP")
        )
        val viewModel = DashboardViewModel(
            accountRepository = FakeAccountRepository(accounts),
            preferencesRepository = FakeUserPreferencesRepository(initialCurrency = "COP"),
            movementRepository = FakeDashboardMovementRepository()
        )
        val summary = (viewModel.uiState.value as DashboardUiState.Success).summary
        assertEquals(">99,9%", summary.bankSharePercent.formatSharePercent())
        assertEquals("<0,1%", summary.cashSharePercent.formatSharePercent())
        assertEquals(">99,9%", summary.distribution[0].sharePercent.formatSharePercent())
        assertEquals("<0,1%", summary.distribution[1].sharePercent.formatSharePercent())
    }

    @Test
    fun patrimony_summary_handles_negative_and_mixed_balances_without_invalid_percentages() = runTest {
        val mixedAccounts = listOf(
            AccountEntity(id = "1", name = "Ahorros", type = AccountType.CUENTA_BANCARIA, balance = 60_000_00L, currency = "COP"),
            AccountEntity(id = "2", name = "Corriente", type = AccountType.CUENTA_BANCARIA, balance = 40_000_00L, currency = "COP"),
            AccountEntity(id = "3", name = "Efectivo", type = AccountType.EFECTIVO, balance = -150_000_00L, currency = "COP")
        )
        val mixedVm = DashboardViewModel(
            accountRepository = FakeAccountRepository(mixedAccounts),
            preferencesRepository = FakeUserPreferencesRepository(initialCurrency = "COP"),
            movementRepository = FakeDashboardMovementRepository()
        )
        val mixedSummary = (mixedVm.uiState.value as DashboardUiState.Success).summary
        assertEquals(BigInteger.valueOf(-50_000_00L), mixedSummary.totalBalance)
        assertTrue(!mixedSummary.hasPositiveBalance)
        assertTrue(mixedSummary.hasPositiveComposition)
        assertTrue(mixedSummary.hasPositiveAccounts)
        assertEquals(100.0, mixedSummary.bankSharePercent, 0.001)
        assertEquals(0.0, mixedSummary.cashSharePercent, 0.001)
        assertEquals(60.0, mixedSummary.distribution[0].sharePercent, 0.001)
        assertEquals(40.0, mixedSummary.distribution[1].sharePercent, 0.001)
        assertEquals(0.0, mixedSummary.distribution[2].sharePercent, 0.001)

        val allNegativeAccounts = listOf(
            AccountEntity(id = "1", name = "Ahorros", type = AccountType.CUENTA_BANCARIA, balance = -30_000_00L, currency = "COP"),
            AccountEntity(id = "2", name = "Efectivo", type = AccountType.EFECTIVO, balance = -20_000_00L, currency = "COP")
        )
        val allNegVm = DashboardViewModel(
            accountRepository = FakeAccountRepository(allNegativeAccounts),
            preferencesRepository = FakeUserPreferencesRepository(initialCurrency = "COP"),
            movementRepository = FakeDashboardMovementRepository()
        )
        val allNegSummary = (allNegVm.uiState.value as DashboardUiState.Success).summary
        assertEquals(BigInteger.valueOf(-50_000_00L), allNegSummary.totalBalance)
        assertTrue(!allNegSummary.hasPositiveComposition)
        assertTrue(!allNegSummary.hasPositiveAccounts)
        assertEquals(0.0, allNegSummary.bankSharePercent, 0.001)
        assertEquals(0.0, allNegSummary.cashSharePercent, 0.001)
        allNegSummary.distribution.forEach { assertEquals(0.0, it.sharePercent, 0.001) }
    }

    @Test
    fun patrimony_summary_recalculates_shares_when_income_recovers_negative_and_zero_accounts() = runTest {
        val initialAccounts = listOf(
            AccountEntity(id = "1", name = "Ahorros", type = AccountType.CUENTA_BANCARIA, balance = -30_000_00L, currency = "COP"),
            AccountEntity(id = "2", name = "Efectivo", type = AccountType.EFECTIVO, balance = 0L, currency = "COP")
        )
        val fakeAccountRepo = FakeAccountRepository(initialAccounts)
        val viewModel = DashboardViewModel(
            accountRepository = fakeAccountRepo,
            preferencesRepository = FakeUserPreferencesRepository(initialCurrency = "COP"),
            movementRepository = FakeDashboardMovementRepository()
        )

        // Recuperación parcial (-30k -> -20k): sigue 0% sin barras positivas
        fakeAccountRepo.updateAccountBalance("1", -20_000_00L)
        var summary = (viewModel.uiState.value as DashboardUiState.Success).summary
        assertEquals(BigInteger.valueOf(-20_000_00L), summary.totalBalance)
        assertEquals(BigInteger.valueOf(-20_000_00L), summary.bankBalance)
        assertEquals(BigInteger.ZERO, summary.cashBalance)
        assertTrue(!summary.hasPositiveAccounts)
        assertEquals(0.0, summary.distribution[0].sharePercent, 0.001)

        // Paso a cero (-20k -> 0): sigue 0%
        fakeAccountRepo.updateAccountBalance("1", 0L)
        summary = (viewModel.uiState.value as DashboardUiState.Success).summary
        assertEquals(BigInteger.ZERO, summary.totalBalance)
        assertEquals(BigInteger.ZERO, summary.bankBalance)
        assertEquals(BigInteger.ZERO, summary.cashBalance)
        assertTrue(!summary.hasPositiveAccounts)

        // Paso a positivo (0 -> 50k): 100% bancaria
        fakeAccountRepo.updateAccountBalance("1", 50_000_00L)
        summary = (viewModel.uiState.value as DashboardUiState.Success).summary
        assertEquals(BigInteger.valueOf(50_000_00L), summary.totalBalance)
        assertEquals(BigInteger.valueOf(50_000_00L), summary.bankBalance)
        assertEquals(BigInteger.ZERO, summary.cashBalance)
        assertTrue(summary.hasPositiveBalance)
        assertTrue(summary.hasPositiveComposition)
        assertTrue(summary.hasPositiveAccounts)
        assertEquals(100.0, summary.bankSharePercent, 0.001)
        assertEquals(0.0, summary.cashSharePercent, 0.001)

        // Ingreso en efectivo (0 -> 50k): 50% / 50%
        fakeAccountRepo.updateAccountBalance("2", 50_000_00L)
        summary = (viewModel.uiState.value as DashboardUiState.Success).summary
        assertEquals(BigInteger.valueOf(100_000_00L), summary.totalBalance)
        assertEquals(BigInteger.valueOf(50_000_00L), summary.bankBalance)
        assertEquals(BigInteger.valueOf(50_000_00L), summary.cashBalance)
        assertEquals(50.0, summary.bankSharePercent, 0.001)
        assertEquals(50.0, summary.cashSharePercent, 0.001)
        assertEquals(100.0, summary.distribution.sumOf { it.sharePercent }, 0.001)

        // Incremento sobre cuenta ya positiva (50k -> 150k): 75% bancaria / 25% efectivo
        fakeAccountRepo.updateAccountBalance("1", 150_000_00L)
        summary = (viewModel.uiState.value as DashboardUiState.Success).summary
        assertEquals(BigInteger.valueOf(200_000_00L), summary.totalBalance)
        assertEquals(BigInteger.valueOf(150_000_00L), summary.bankBalance)
        assertEquals(BigInteger.valueOf(50_000_00L), summary.cashBalance)
        assertEquals(75.0, summary.bankSharePercent, 0.001)
        assertEquals(25.0, summary.cashSharePercent, 0.001)
        assertEquals(100.0, summary.distribution.sumOf { it.sharePercent }, 0.001)

        // Saldos mixtos: cuenta bancaria negativa (-30k) + efectivo positivo (100k) -> ingreso recupera bancaria a +20k
        val mixedRepo = FakeAccountRepository(
            listOf(
                AccountEntity(id = "1", name = "Ahorros", type = AccountType.CUENTA_BANCARIA, balance = -30_000_00L, currency = "COP"),
                AccountEntity(id = "2", name = "Efectivo", type = AccountType.EFECTIVO, balance = 100_000_00L, currency = "COP")
            )
        )
        val mixedVm = DashboardViewModel(
            accountRepository = mixedRepo,
            preferencesRepository = FakeUserPreferencesRepository(initialCurrency = "COP"),
            movementRepository = FakeDashboardMovementRepository()
        )
        mixedRepo.updateAccountBalance("1", 20_000_00L)
        val mixedSummary = (mixedVm.uiState.value as DashboardUiState.Success).summary
        assertEquals(BigInteger.valueOf(120_000_00L), mixedSummary.totalBalance)
        assertEquals(BigInteger.valueOf(20_000_00L), mixedSummary.bankBalance)
        assertEquals(BigInteger.valueOf(100_000_00L), mixedSummary.cashBalance)
        assertEquals(16.666, mixedSummary.bankSharePercent, 0.01)
        assertEquals(83.333, mixedSummary.cashSharePercent, 0.01)
        assertEquals(100.0, mixedSummary.distribution.sumOf { it.sharePercent }, 0.001)
        assertTrue(mixedSummary.distribution.all { it.sharePercent >= 0.0 })
    }
}

open class FakeAccountRepository(
    initialAccounts: List<AccountEntity> = emptyList()
) : AccountRepository {
    private val accountsFlow = MutableStateFlow(initialAccounts)
    private val institutionsFlow = MutableStateFlow<List<FinancialInstitutionEntity>>(emptyList())

    override fun observeInstitutions(): Flow<List<FinancialInstitutionEntity>> = institutionsFlow

    override suspend fun seedInstitutionsIfEmpty() {}

    override fun observeAccounts(): Flow<List<AccountEntity>> = accountsFlow

    override fun observeConsolidatedNetWorth(currency: String): Flow<Long> {
        return accountsFlow.map { accounts ->
            accounts
                .filter { it.currency.equals(currency, ignoreCase = true) }
                .fold(BigInteger.ZERO) { acc, account -> acc.add(BigInteger.valueOf(account.balance)) }
                .coerceIn(BigInteger.valueOf(Long.MIN_VALUE), BigInteger.valueOf(Long.MAX_VALUE))
                .toLong()
        }
    }

    override suspend fun getAccountById(id: String): AccountEntity? {
        return accountsFlow.value.find { it.id == id }
    }

    override suspend fun createAccount(account: AccountEntity) {
        accountsFlow.value = accountsFlow.value + account
    }

    fun updateAccountBalance(id: String, newBalance: Long) {
        accountsFlow.value = accountsFlow.value.map { account ->
            if (account.id == id) account.copy(balance = newBalance) else account
        }
    }
}

class FakeDashboardMovementRepository(
    initialMovements: List<AccountMovementEntity> = emptyList()
) : MovementRepository {
    private val movementsFlow = MutableStateFlow(initialMovements)

    override suspend fun registerExpense(
        accountId: String,
        amountCents: Long,
        concept: String,
        timestamp: Long,
        note: String?
    ): AccountMovementEntity {
        val item = AccountMovementEntity(
            type = AccountMovementType.GASTO,
            amount = amountCents,
            originAccountId = accountId,
            timestamp = timestamp,
            concept = concept,
            note = note
        )
        movementsFlow.value = listOf(item) + movementsFlow.value
        return item
    }

    override suspend fun registerIncome(
        accountId: String,
        amountCents: Long,
        concept: String,
        timestamp: Long,
        note: String?
    ): AccountMovementEntity {
        val item = AccountMovementEntity(
            type = AccountMovementType.INGRESO,
            amount = amountCents,
            originAccountId = accountId,
            timestamp = timestamp,
            concept = concept,
            note = note
        )
        movementsFlow.value = listOf(item) + movementsFlow.value
        return item
    }

    override fun observeMovementsBetween(
        startTime: Long,
        endTime: Long
    ): Flow<List<AccountMovementEntity>> {
        return movementsFlow.map { list ->
            list.filter { it.timestamp in startTime..endTime }
                .sortedWith(compareByDescending<AccountMovementEntity> { it.timestamp }.thenByDescending { it.id })
        }
    }

    override fun observeTotalMovementCount(): Flow<Int> = movementsFlow.map { it.size }
}

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardMovementsViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val zoneId: ZoneId = ZoneId.of("America/Bogota")
    private val today: LocalDate = LocalDate.of(2026, 12, 11)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun millisAt(date: LocalDate): Long {
        return date.atTime(12, 0).atZone(zoneId).toInstant().toEpochMilli()
    }

    @Test
    fun movements_tab_defaults_to_current_month_and_calculates_summary_and_grouped_items() = runTest {
        val account = AccountEntity(id = "acc-1", name = "Bancolombia", type = AccountType.CUENTA_BANCARIA, balance = 100_000L)
        val movements = listOf(
            AccountMovementEntity(
                id = "m1",
                type = AccountMovementType.INGRESO,
                amount = 80_000L,
                originAccountId = "acc-1",
                timestamp = millisAt(today),
                concept = "Nómina"
            ),
            AccountMovementEntity(
                id = "m2",
                type = AccountMovementType.GASTO,
                amount = 30_000L,
                originAccountId = "acc-1",
                timestamp = millisAt(today.minusDays(1)),
                concept = "Mercado",
                note = "Frutas"
            )
        )

        val viewModel = DashboardViewModel(
            accountRepository = FakeAccountRepository(listOf(account)),
            movementRepository = FakeDashboardMovementRepository(movements),
            preferencesRepository = FakeUserPreferencesRepository("COP"),
            todayProvider = { today },
            zoneIdProvider = { zoneId }
        )

        val state = viewModel.uiState.value as DashboardUiState.Success
        assertEquals("Diciembre 2026", state.currentMonthLabel)
        assertEquals(BigInteger.valueOf(80_000L), state.currentMonthSummary.totalIncome)
        assertEquals(BigInteger.valueOf(30_000L), state.currentMonthSummary.totalExpense)
        assertEquals(BigInteger.valueOf(50_000L), state.currentMonthSummary.netBalance)
        assertEquals(2, state.movementsState.groupedMovements.size)
        assertEquals("Hoy", state.movementsState.groupedMovements[0].label)
        assertEquals("Ayer", state.movementsState.groupedMovements[1].label)
    }

    @Test
    fun toggleDirectionFilter_isolates_income_or_expense_and_restores_all() = runTest {
        val account = AccountEntity(id = "acc-1", name = "Efectivo", type = AccountType.EFECTIVO, balance = 50_000L)
        val movements = listOf(
            AccountMovementEntity(id = "m1", type = AccountMovementType.INGRESO, amount = 40_000L, originAccountId = "acc-1", timestamp = millisAt(today), concept = "Venta"),
            AccountMovementEntity(id = "m2", type = AccountMovementType.GASTO, amount = 10_000L, originAccountId = "acc-1", timestamp = millisAt(today), concept = "Café")
        )

        val viewModel = DashboardViewModel(
            accountRepository = FakeAccountRepository(listOf(account)),
            movementRepository = FakeDashboardMovementRepository(movements),
            preferencesRepository = FakeUserPreferencesRepository("COP"),
            todayProvider = { today },
            zoneIdProvider = { zoneId }
        )

        viewModel.toggleDirectionFilter(MovementDirectionFilter.EXPENSE)
        var state = viewModel.uiState.value as DashboardUiState.Success
        assertEquals(MovementDirectionFilter.EXPENSE, state.movementsState.directionFilter)
        assertEquals(1, state.movementsState.groupedMovements.first().items.size)
        assertEquals("m2", state.movementsState.groupedMovements.first().items.first().id)

        viewModel.toggleDirectionFilter(MovementDirectionFilter.EXPENSE)
        state = viewModel.uiState.value as DashboardUiState.Success
        assertEquals(MovementDirectionFilter.ALL, state.movementsState.directionFilter)
        assertEquals(2, state.movementsState.groupedMovements.first().items.size)
    }

    @Test
    fun month_navigation_moves_backward_and_blocks_future_months() = runTest {
        val account = AccountEntity(id = "acc-1", name = "Efectivo", type = AccountType.EFECTIVO, balance = 50_000L)
        val viewModel = DashboardViewModel(
            accountRepository = FakeAccountRepository(listOf(account)),
            movementRepository = FakeDashboardMovementRepository(),
            preferencesRepository = FakeUserPreferencesRepository("COP"),
            todayProvider = { today },
            zoneIdProvider = { zoneId }
        )

        viewModel.selectNextMonth()
        var state = viewModel.uiState.value as DashboardUiState.Success
        assertEquals(MovementPeriodFilter.Month(YearMonth.of(2026, 12)), state.movementsState.periodFilter)

        viewModel.selectPreviousMonth()
        state = viewModel.uiState.value as DashboardUiState.Success
        assertEquals(MovementPeriodFilter.Month(YearMonth.of(2026, 11)), state.movementsState.periodFilter)
        assertTrue(state.movementsState.canNavigateNextMonth)
    }

    @Test
    fun applyPeriodFilter_and_resetToCurrentMonth_filter_by_specific_date_and_range() = runTest {
        val account = AccountEntity(id = "acc-1", name = "Efectivo", type = AccountType.EFECTIVO, balance = 50_000L)
        val movements = listOf(
            AccountMovementEntity(id = "m1", type = AccountMovementType.GASTO, amount = 10_000L, originAccountId = "acc-1", timestamp = millisAt(today), concept = "Hoy"),
            AccountMovementEntity(id = "m2", type = AccountMovementType.GASTO, amount = 20_000L, originAccountId = "acc-1", timestamp = millisAt(today.minusDays(3)), concept = "Hace 3 días")
        )
        val viewModel = DashboardViewModel(
            accountRepository = FakeAccountRepository(listOf(account)),
            movementRepository = FakeDashboardMovementRepository(movements),
            preferencesRepository = FakeUserPreferencesRepository("COP"),
            todayProvider = { today },
            zoneIdProvider = { zoneId }
        )

        viewModel.applyPeriodFilter(MovementPeriodFilter.SpecificDate(today.minusDays(3)))
        var state = viewModel.uiState.value as DashboardUiState.Success
        assertEquals(1, state.movementsState.groupedMovements.size)
        assertEquals("m2", state.movementsState.groupedMovements.first().items.first().id)

        viewModel.resetToCurrentMonth()
        state = viewModel.uiState.value as DashboardUiState.Success
        assertTrue(state.movementsState.isCurrentMonth)
        assertEquals(2, state.movementsState.groupedMovements.size)
    }
}
