package com.personal.financez.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.financez.core.utils.MovementDayGroup
import com.personal.financez.core.utils.MovementDirectionFilter
import com.personal.financez.core.utils.MovementPeriodFilter
import com.personal.financez.core.utils.MovementPeriodSummary
import com.personal.financez.core.utils.MovementPeriodUtils
import com.personal.financez.core.utils.calculateSharePercent
import com.personal.financez.data.local.AccountEntity
import com.personal.financez.data.local.AccountType
import com.personal.financez.data.repository.AccountRepository
import com.personal.financez.data.repository.MovementRepository
import com.personal.financez.data.repository.UserPreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.math.BigInteger
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

enum class DashboardTab {
    PATRIMONIO,
    MOVIMIENTOS,
    CUENTAS
}

data class AccountDistributionItem(
    val account: AccountEntity,
    val sharePercent: Double
)

data class PatrimonySummary(
    val totalBalance: BigInteger,
    val accountCount: Int,
    val bankBalance: BigInteger,
    val cashBalance: BigInteger,
    val bankSharePercent: Double,
    val cashSharePercent: Double,
    val distribution: List<AccountDistributionItem>
) {
    val hasPositiveBalance: Boolean
        get() = totalBalance > BigInteger.ZERO

    val hasPositiveComposition: Boolean
        get() = bankBalance > BigInteger.ZERO || cashBalance > BigInteger.ZERO

    val hasPositiveAccounts: Boolean
        get() = distribution.any { it.account.balance > 0L }
}

data class MovementsTabState(
    val periodFilter: MovementPeriodFilter,
    val periodLabel: String,
    val isCurrentMonth: Boolean,
    val canNavigateNextMonth: Boolean,
    val directionFilter: MovementDirectionFilter,
    val summary: MovementPeriodSummary,
    val groupedMovements: List<MovementDayGroup>,
    val totalHistoricalMovements: Int,
    val hasMovementsInPeriod: Boolean
)

sealed interface DashboardUiState {
    data object Loading : DashboardUiState
    data class Empty(
        val baseCurrency: String = "COP",
        val selectedTab: DashboardTab = DashboardTab.PATRIMONIO
    ) : DashboardUiState
    data class Success(
        val accounts: List<AccountEntity>,
        val consolidatedNetWorth: Long,
        val baseCurrency: String = "COP",
        val selectedTab: DashboardTab = DashboardTab.PATRIMONIO,
        val summary: PatrimonySummary,
        val currentMonthSummary: MovementPeriodSummary = MovementPeriodSummary(),
        val currentMonthLabel: String = "",
        val movementsState: MovementsTabState
    ) : DashboardUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    private val accountRepository: AccountRepository,
    private val movementRepository: MovementRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val todayProvider: () -> LocalDate = { LocalDate.now() },
    private val zoneIdProvider: () -> ZoneId = { ZoneId.systemDefault() }
) : ViewModel() {

    private val selectedTabFlow = MutableStateFlow(DashboardTab.PATRIMONIO)
    private val periodFilterFlow = MutableStateFlow<MovementPeriodFilter>(
        MovementPeriodFilter.Month(YearMonth.from(todayProvider()))
    )
    private val directionFilterFlow = MutableStateFlow(MovementDirectionFilter.ALL)

    private val currentMonthMovementsFlow = run {
        val today = todayProvider()
        val zoneId = zoneIdProvider()
        val bounds = MovementPeriodUtils.resolveBounds(
            filter = MovementPeriodFilter.Month(YearMonth.from(today)),
            today = today,
            zoneId = zoneId
        )
        movementRepository.observeMovementsBetween(bounds.startMillis, bounds.endMillis)
    }

    private val periodMovementsFlow = periodFilterFlow.flatMapLatest { filter ->
        val today = todayProvider()
        val zoneId = zoneIdProvider()
        val bounds = MovementPeriodUtils.resolveBounds(filter, today, zoneId)
        movementRepository.observeMovementsBetween(bounds.startMillis, bounds.endMillis)
    }

    private val movementsBundleFlow = combine(
        periodFilterFlow,
        directionFilterFlow,
        periodMovementsFlow,
        currentMonthMovementsFlow,
        movementRepository.observeTotalMovementCount()
    ) { periodFilter, directionFilter, periodMovements, currentMonthMovements, totalCount ->
        MovementsBundle(
            periodFilter = periodFilter,
            directionFilter = directionFilter,
            periodMovements = periodMovements,
            currentMonthMovements = currentMonthMovements,
            totalCount = totalCount
        )
    }

    val uiState: StateFlow<DashboardUiState> = preferencesRepository.baseCurrency
        .flatMapLatest { baseCurrency ->
            val currency = baseCurrency ?: "COP"
            combine(
                accountRepository.observeAccounts(),
                accountRepository.observeConsolidatedNetWorth(currency),
                selectedTabFlow,
                movementsBundleFlow
            ) { accounts, consolidatedNetWorth, selectedTab, bundle ->
                if (accounts.isEmpty()) {
                    DashboardUiState.Empty(
                        baseCurrency = currency,
                        selectedTab = selectedTab
                    )
                } else {
                    val today = todayProvider()
                    val zoneId = zoneIdProvider()
                    val accountsById = accounts.associateBy { it.id }
                    val currentMonth = YearMonth.from(today)

                    val periodSummary = MovementPeriodUtils.calculatePeriodSummary(bundle.periodMovements)
                    val groupedMovements = MovementPeriodUtils.buildGroupedMovements(
                        movements = bundle.periodMovements,
                        accountsById = accountsById,
                        baseCurrency = currency,
                        directionFilter = bundle.directionFilter,
                        today = today,
                        zoneId = zoneId
                    )

                    val isCurrentMonth = bundle.periodFilter == MovementPeriodFilter.Month(currentMonth)
                    val canNavigateNext = (bundle.periodFilter as? MovementPeriodFilter.Month)?.let {
                        MovementPeriodUtils.canNavigateNextMonth(it.yearMonth, today)
                    } ?: false

                    DashboardUiState.Success(
                        accounts = accounts,
                        consolidatedNetWorth = consolidatedNetWorth,
                        baseCurrency = currency,
                        selectedTab = selectedTab,
                        summary = buildPatrimonySummary(
                            accounts = accounts,
                            baseCurrency = currency
                        ),
                        currentMonthSummary = MovementPeriodUtils.calculatePeriodSummary(
                            bundle.currentMonthMovements
                        ),
                        currentMonthLabel = MovementPeriodUtils.formatMonthLabel(currentMonth),
                        movementsState = MovementsTabState(
                            periodFilter = bundle.periodFilter,
                            periodLabel = MovementPeriodUtils.formatPeriodLabel(bundle.periodFilter, today),
                            isCurrentMonth = isCurrentMonth,
                            canNavigateNextMonth = canNavigateNext,
                            directionFilter = bundle.directionFilter,
                            summary = periodSummary,
                            groupedMovements = groupedMovements,
                            totalHistoricalMovements = bundle.totalCount,
                            hasMovementsInPeriod = bundle.periodMovements.isNotEmpty()
                        )
                    )
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = DashboardUiState.Loading
        )

    fun selectTab(tab: DashboardTab) {
        selectedTabFlow.value = tab
    }

    fun toggleDirectionFilter(target: MovementDirectionFilter) {
        directionFilterFlow.value = if (directionFilterFlow.value == target) {
            MovementDirectionFilter.ALL
        } else {
            target
        }
    }

    fun selectPreviousMonth() {
        val current = (periodFilterFlow.value as? MovementPeriodFilter.Month)?.yearMonth
            ?: YearMonth.from(todayProvider())
        periodFilterFlow.value = MovementPeriodFilter.Month(current.minusMonths(1))
    }

    fun selectNextMonth() {
        val today = todayProvider()
        val current = (periodFilterFlow.value as? MovementPeriodFilter.Month)?.yearMonth ?: return
        if (MovementPeriodUtils.canNavigateNextMonth(current, today)) {
            periodFilterFlow.value = MovementPeriodFilter.Month(current.plusMonths(1))
        }
    }

    fun applyPeriodFilter(filter: MovementPeriodFilter) {
        periodFilterFlow.value = filter
    }

    fun resetToCurrentMonth() {
        periodFilterFlow.value = MovementPeriodFilter.Month(YearMonth.from(todayProvider()))
    }

    private fun buildPatrimonySummary(
        accounts: List<AccountEntity>,
        baseCurrency: String
    ): PatrimonySummary {
        val baseAccounts = accounts.filter { it.currency.equals(baseCurrency, ignoreCase = true) }
        val totalBalance = baseAccounts.fold(BigInteger.ZERO) { acc, account ->
            acc.add(BigInteger.valueOf(account.balance))
        }
        val bankBalance = baseAccounts
            .filter { it.type == AccountType.CUENTA_BANCARIA }
            .fold(BigInteger.ZERO) { acc, account -> acc.add(BigInteger.valueOf(account.balance)) }
        val cashBalance = baseAccounts
            .filter { it.type == AccountType.EFECTIVO }
            .fold(BigInteger.ZERO) { acc, account -> acc.add(BigInteger.valueOf(account.balance)) }

        val positiveGroupTotal = bankBalance.coerceAtLeast(BigInteger.ZERO)
            .add(cashBalance.coerceAtLeast(BigInteger.ZERO))
        val bankShare = calculateSharePercent(bankBalance, positiveGroupTotal)
        val cashShare = calculateSharePercent(cashBalance, positiveGroupTotal)

        val positiveAccountsTotal = baseAccounts
            .filter { it.balance > 0L }
            .fold(BigInteger.ZERO) { acc, account -> acc.add(BigInteger.valueOf(account.balance)) }

        val distribution = baseAccounts
            .sortedWith(
                compareByDescending<AccountEntity> { it.balance }
                    .thenBy { it.name.lowercase() }
            )
            .map { account ->
                val share = calculateSharePercent(BigInteger.valueOf(account.balance), positiveAccountsTotal)
                AccountDistributionItem(account = account, sharePercent = share)
            }

        return PatrimonySummary(
            totalBalance = totalBalance,
            accountCount = baseAccounts.size,
            bankBalance = bankBalance,
            cashBalance = cashBalance,
            bankSharePercent = bankShare,
            cashSharePercent = cashShare,
            distribution = distribution
        )
    }

    private data class MovementsBundle(
        val periodFilter: MovementPeriodFilter,
        val directionFilter: MovementDirectionFilter,
        val periodMovements: List<com.personal.financez.data.local.AccountMovementEntity>,
        val currentMonthMovements: List<com.personal.financez.data.local.AccountMovementEntity>,
        val totalCount: Int
    )
}
