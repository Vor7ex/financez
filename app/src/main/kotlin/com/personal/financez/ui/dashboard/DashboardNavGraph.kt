package com.personal.financez.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.personal.financez.core.utils.MovementDirectionFilter
import com.personal.financez.core.utils.MovementPeriodFilter
import com.personal.financez.data.repository.DefaultAccountRepository
import com.personal.financez.data.repository.DefaultMovementRepository
import com.personal.financez.AppContainer
import com.personal.financez.ui.components.FinanceZIcons
import com.personal.financez.ui.dashboard.components.AccountCard
import com.personal.financez.ui.dashboard.components.AccountDistributionSection
import com.personal.financez.ui.dashboard.components.DashboardQuickActionMenu
import com.personal.financez.ui.dashboard.components.DashboardTopBar
import com.personal.financez.ui.dashboard.components.EmptyNetWorthMessage
import com.personal.financez.ui.dashboard.components.MonthlyFlowSummaryCard
import com.personal.financez.ui.dashboard.components.MovementDetailSheet
import com.personal.financez.ui.dashboard.components.MovementFilterSheet
import com.personal.financez.ui.dashboard.components.MovementsTabContent
import com.personal.financez.ui.dashboard.components.NetWorthHeroCard
import com.personal.financez.ui.dashboard.components.NewAccountPlaceholderCard
import com.personal.financez.ui.dashboard.components.QuickActionItem
import com.personal.financez.ui.navigation.FeatureNavGraph
import com.personal.financez.ui.navigation.NavRoutes
import kotlinx.coroutines.launch
import java.math.BigInteger
import java.time.LocalDate

class DashboardNavGraph : FeatureNavGraph {

    override fun registerGraph(
        navGraphBuilder: NavGraphBuilder,
        navController: NavHostController,
        appContainer: AppContainer
    ) {
        navGraphBuilder.composable(route = NavRoutes.DASHBOARD) {
            val accountRepository = remember(appContainer) {
                DefaultAccountRepository(
                    institutionDao = appContainer.database.institutionDao(),
                    accountDao = appContainer.database.accountDao(),
                    context = appContainer.context
                )
            }
            val movementRepository = remember(appContainer) {
                DefaultMovementRepository(
                    accountDao = appContainer.database.accountDao(),
                    accountMovementDao = appContainer.database.accountMovementDao()
                )
            }

            val dashboardViewModel: DashboardViewModel = viewModel {
                DashboardViewModel(
                    accountRepository = accountRepository,
                    movementRepository = movementRepository,
                    preferencesRepository = appContainer.preferencesRepository
                )
            }

            val dashboardState by dashboardViewModel.uiState.collectAsStateWithLifecycle()

            DashboardScreenHost(
                state = dashboardState,
                onSelectTab = { dashboardViewModel.selectTab(it) },
                onPreviousMonth = { dashboardViewModel.selectPreviousMonth() },
                onNextMonth = { dashboardViewModel.selectNextMonth() },
                onApplyPeriodFilter = { dashboardViewModel.applyPeriodFilter(it) },
                onResetToCurrentMonth = { dashboardViewModel.resetToCurrentMonth() },
                onToggleDirectionFilter = { dashboardViewModel.toggleDirectionFilter(it) },
                onAddAccount = {
                    navController.navigate(NavRoutes.CREATE_ACCOUNT)
                },
                onRegisterExpense = {
                    navController.navigate(NavRoutes.REGISTER_EXPENSE)
                },
                onRegisterIncome = {
                    navController.navigate(NavRoutes.REGISTER_INCOME)
                }
            )
        }
    }
}

@Composable
private fun DashboardScreenHost(
    state: DashboardUiState,
    onSelectTab: (DashboardTab) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onApplyPeriodFilter: (MovementPeriodFilter) -> Unit,
    onResetToCurrentMonth: () -> Unit,
    onToggleDirectionFilter: (MovementDirectionFilter) -> Unit,
    onAddAccount: () -> Unit,
    onRegisterExpense: () -> Unit,
    onRegisterIncome: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFabMenuExpanded by rememberSaveable { mutableStateOf(false) }
    var isFilterSheetOpen by rememberSaveable { mutableStateOf(false) }
    var selectedMovementIdForDetail by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(state is DashboardUiState.Success) {
        if (state !is DashboardUiState.Success) {
            isFabMenuExpanded = false
        }
    }
    when (state) {
        is DashboardUiState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }

        is DashboardUiState.Empty, is DashboardUiState.Success -> {
            val initialTab = when (state) {
                is DashboardUiState.Success -> state.selectedTab
                is DashboardUiState.Empty -> state.selectedTab
                else -> DashboardTab.PATRIMONIO
            }
            val baseCurrency = if (state is DashboardUiState.Success) state.baseCurrency else (state as DashboardUiState.Empty).baseCurrency
            val netWorth = if (state is DashboardUiState.Success) state.summary.totalBalance else BigInteger.ZERO

            val tabs = remember { DashboardTab.entries }
            val pagerState = rememberPagerState(
                initialPage = tabs.indexOf(initialTab).coerceAtLeast(0)
            ) { tabs.size }
            val coroutineScope = rememberCoroutineScope()

            LaunchedEffect(pagerState) {
                snapshotFlow { pagerState.currentPage }.collect { page ->
                    val tab = tabs.getOrElse(page) { DashboardTab.PATRIMONIO }
                    onSelectTab(tab)
                }
            }

            val currentTab = tabs.getOrElse(pagerState.currentPage) { DashboardTab.PATRIMONIO }
            val bottomScrollPadding = if (state is DashboardUiState.Success) 112.dp else 24.dp

            var lastObservedTab by rememberSaveable { mutableStateOf(currentTab) }
            LaunchedEffect(currentTab) {
                if (currentTab != lastObservedTab) {
                    isFabMenuExpanded = false
                    lastObservedTab = currentTab
                }
            }

            Box(modifier = modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .statusBarsPadding()
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                        .padding(top = 14.dp)
                ) {
                    DashboardTopBar(
                        selectedTab = currentTab,
                        pagerState = pagerState,
                        onTabSelected = { tab ->
                            val targetPage = tabs.indexOf(tab).coerceAtLeast(0)
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(targetPage)
                            }
                            onSelectTab(tab)
                        },
                        onSettingsClick = {
                            // Navegación hacia Ajustes en historia posterior
                        },
                        settingsEnabled = false,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        when (tabs.getOrElse(page) { DashboardTab.PATRIMONIO }) {
                            DashboardTab.PATRIMONIO -> {
                                val accountCount = if (state is DashboardUiState.Success) state.summary.accountCount else 0
                                val summary = (state as? DashboardUiState.Success)?.summary
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                        .navigationBarsPadding()
                                        .padding(horizontal = 16.dp)
                                        .padding(bottom = bottomScrollPadding)
                                ) {
                                    NetWorthHeroCard(
                                        consolidatedNetWorth = netWorth,
                                        baseCurrency = baseCurrency,
                                        accountCount = accountCount,
                                        summary = summary,
                                        isEmptyState = state is DashboardUiState.Empty
                                    )

                                    Spacer(modifier = Modifier.height(18.dp))

                                    when (state) {
                                        is DashboardUiState.Empty -> {
                                            EmptyNetWorthMessage(
                                                onAddAccount = onAddAccount
                                            )
                                        }

                                        is DashboardUiState.Success -> {
                                            MonthlyFlowSummaryCard(
                                                monthLabel = state.currentMonthLabel,
                                                summary = state.currentMonthSummary,
                                                baseCurrency = baseCurrency,
                                                onClick = {
                                                    val movementsIndex = tabs.indexOf(DashboardTab.MOVIMIENTOS)
                                                    if (movementsIndex >= 0) {
                                                        coroutineScope.launch {
                                                            pagerState.animateScrollToPage(movementsIndex)
                                                        }
                                                    }
                                                }
                                            )

                                            Spacer(modifier = Modifier.height(18.dp))

                                            AccountDistributionSection(
                                                items = state.summary.distribution,
                                                hasBalance = state.summary.hasPositiveAccounts,
                                                onViewAllAccounts = {
                                                    val accountsIndex = tabs.indexOf(DashboardTab.CUENTAS)
                                                    if (accountsIndex >= 0) {
                                                        coroutineScope.launch {
                                                            pagerState.animateScrollToPage(accountsIndex)
                                                        }
                                                    }
                                                }
                                            )
                                        }

                                        else -> Unit
                                    }
                                }
                            }

                            DashboardTab.MOVIMIENTOS -> {
                                val movementsState = (state as? DashboardUiState.Success)?.movementsState
                                MovementsTabContent(
                                    hasAccounts = state is DashboardUiState.Success,
                                    baseCurrency = baseCurrency,
                                    state = movementsState,
                                    bottomScrollPadding = bottomScrollPadding,
                                    onAddAccount = onAddAccount,
                                    onPreviousMonth = onPreviousMonth,
                                    onNextMonth = onNextMonth,
                                    onOpenFilterSheet = { isFilterSheetOpen = true },
                                    onResetToCurrentMonth = onResetToCurrentMonth,
                                    onToggleDirectionFilter = onToggleDirectionFilter,
                                    onMovementClick = { selectedMovementIdForDetail = it.id },
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }

                            DashboardTab.CUENTAS -> {
                                val accounts = if (state is DashboardUiState.Success) state.accounts else emptyList()

                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .navigationBarsPadding(),
                                    contentPadding = PaddingValues(
                                        start = 16.dp,
                                        end = 16.dp,
                                        bottom = bottomScrollPadding
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    item(key = "new_account_cta") {
                                        NewAccountPlaceholderCard(
                                            onClick = onAddAccount
                                        )
                                    }

                                    items(accounts, key = { it.id }) { account ->
                                        AccountCard(account = account)
                                    }
                                }
                            }
                        }
                    }
                }

                if (state is DashboardUiState.Success) {
                    DashboardQuickActionMenu(
                        expanded = isFabMenuExpanded,
                        onToggle = { isFabMenuExpanded = !isFabMenuExpanded },
                        onDismiss = { isFabMenuExpanded = false },
                        actions = listOf(
                            QuickActionItem(
                                label = "Registrar ingreso",
                                icon = FinanceZIcons.Income,
                                accentColor = MaterialTheme.colorScheme.primary,
                                onClick = onRegisterIncome
                            ),
                            QuickActionItem(
                                label = "Registrar gasto",
                                icon = FinanceZIcons.Expense,
                                accentColor = MaterialTheme.colorScheme.tertiary,
                                onClick = onRegisterExpense
                            )
                        )
                    )
                }

                if (isFilterSheetOpen && state is DashboardUiState.Success) {
                    MovementFilterSheet(
                        currentFilter = state.movementsState.periodFilter,
                        today = LocalDate.now(),
                        onApplyFilter = onApplyPeriodFilter,
                        onDismiss = { isFilterSheetOpen = false }
                    )
                }

                val selectedMovementForDetail = remember(selectedMovementIdForDetail, state) {
                    val targetId = selectedMovementIdForDetail ?: return@remember null
                    val success = state as? DashboardUiState.Success ?: return@remember null
                    success.movementsState.groupedMovements
                        .asSequence()
                        .flatMap { it.items.asSequence() }
                        .firstOrNull { it.id == targetId }
                }

                selectedMovementForDetail?.let { movement ->
                    MovementDetailSheet(
                        movement = movement,
                        today = LocalDate.now(),
                        onDismiss = { selectedMovementIdForDetail = null }
                    )
                }
            }
        }
    }
}
