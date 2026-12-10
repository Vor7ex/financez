package com.personal.financez.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.financez.core.utils.calculateSharePercent
import com.personal.financez.data.local.AccountEntity
import com.personal.financez.data.local.AccountType
import com.personal.financez.data.repository.AccountRepository
import com.personal.financez.data.repository.UserPreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.math.BigInteger

enum class DashboardTab {
    PATRIMONIO,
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
        val summary: PatrimonySummary
    ) : DashboardUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    private val accountRepository: AccountRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val selectedTabFlow = MutableStateFlow(DashboardTab.PATRIMONIO)

    val uiState: StateFlow<DashboardUiState> = preferencesRepository.baseCurrency
        .flatMapLatest { baseCurrency ->
            val currency = baseCurrency ?: "COP"
            combine(
                accountRepository.observeAccounts(),
                accountRepository.observeConsolidatedNetWorth(currency),
                selectedTabFlow
            ) { accounts, consolidatedNetWorth, selectedTab ->
                if (accounts.isEmpty()) {
                    DashboardUiState.Empty(
                        baseCurrency = currency,
                        selectedTab = selectedTab
                    )
                } else {
                    DashboardUiState.Success(
                        accounts = accounts,
                        consolidatedNetWorth = consolidatedNetWorth,
                        baseCurrency = currency,
                        selectedTab = selectedTab,
                        summary = buildPatrimonySummary(
                            accounts = accounts,
                            baseCurrency = currency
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
}
