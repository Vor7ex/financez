package com.personal.financez.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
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
import com.personal.financez.data.repository.DefaultAccountRepository
import com.personal.financez.AppContainer
import com.personal.financez.ui.dashboard.components.AccountCard
import com.personal.financez.ui.dashboard.components.AccountDistributionSection
import com.personal.financez.ui.dashboard.components.DashboardTopBar
import com.personal.financez.ui.dashboard.components.EmptyNetWorthMessage
import com.personal.financez.ui.dashboard.components.NetWorthHeroCard
import com.personal.financez.ui.dashboard.components.NewAccountPlaceholderCard
import com.personal.financez.ui.dashboard.components.PatrimonyCompositionCard
import com.personal.financez.ui.dashboard.components.QuickActionFabMenu
import com.personal.financez.ui.dashboard.components.QuickActionItem
import com.personal.financez.ui.navigation.FeatureNavGraph
import com.personal.financez.ui.navigation.NavRoutes
import kotlinx.coroutines.launch
import java.math.BigInteger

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

            val dashboardViewModel: DashboardViewModel = viewModel {
                DashboardViewModel(
                    accountRepository = accountRepository,
                    preferencesRepository = appContainer.preferencesRepository
                )
            }

            val dashboardState by dashboardViewModel.uiState.collectAsStateWithLifecycle()

            DashboardScreenHost(
                state = dashboardState,
                onSelectTab = { dashboardViewModel.selectTab(it) },
                onAddAccount = {
                    navController.navigate(NavRoutes.CREATE_ACCOUNT)
                },
                onRegisterExpense = {
                    navController.navigate(NavRoutes.REGISTER_EXPENSE)
                }
            )
        }
    }
}

@Composable
private fun DashboardScreenHost(
    state: DashboardUiState,
    onSelectTab: (DashboardTab) -> Unit,
    onAddAccount: () -> Unit,
    onRegisterExpense: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFabMenuExpanded by remember { mutableStateOf(false) }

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

            val pagerState = rememberPagerState(
                initialPage = if (initialTab == DashboardTab.PATRIMONIO) 0 else 1
            ) { 2 }
            val coroutineScope = rememberCoroutineScope()

            LaunchedEffect(pagerState) {
                snapshotFlow { pagerState.currentPage }.collect { page ->
                    val tab = if (page == 0) DashboardTab.PATRIMONIO else DashboardTab.CUENTAS
                    onSelectTab(tab)
                }
            }

            val currentTab = if (pagerState.currentPage == 0) DashboardTab.PATRIMONIO else DashboardTab.CUENTAS
            val bottomScrollPadding = if (state is DashboardUiState.Success) 96.dp else 24.dp

            LaunchedEffect(currentTab) {
                isFabMenuExpanded = false
            }

            Box(modifier = modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                DashboardTopBar(
                    selectedTab = currentTab,
                    pagerState = pagerState,
                    onTabSelected = { tab ->
                        val targetPage = if (tab == DashboardTab.PATRIMONIO) 0 else 1
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(targetPage)
                        }
                        onSelectTab(tab)
                    },
                    onSettingsClick = {
                        // Navegación hacia Ajustes en historia posterior
                    },
                    settingsEnabled = false
                )

                Spacer(modifier = Modifier.height(24.dp))

                HorizontalPager(
                    state = pagerState,
                    pageSpacing = 16.dp,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    when (page) {
                        0 -> {
                            // Ventana 1: Patrimonio
                            val accountCount = if (state is DashboardUiState.Success) state.summary.accountCount else 0
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .navigationBarsPadding()
                                    .padding(bottom = bottomScrollPadding)
                            ) {
                                NetWorthHeroCard(
                                    consolidatedNetWorth = netWorth,
                                    baseCurrency = baseCurrency,
                                    accountCount = accountCount,
                                    isEmptyState = state is DashboardUiState.Empty
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                when (state) {
                                    is DashboardUiState.Empty -> {
                                        EmptyNetWorthMessage(
                                            onAddAccount = onAddAccount
                                        )
                                    }

                                    is DashboardUiState.Success -> {
                                        PatrimonyCompositionCard(
                                            summary = state.summary,
                                            baseCurrency = baseCurrency
                                        )

                                        Spacer(modifier = Modifier.height(24.dp))

                                        AccountDistributionSection(
                                            items = state.summary.distribution,
                                            hasBalance = state.summary.hasPositiveAccounts,
                                            onViewAllAccounts = {
                                                coroutineScope.launch {
                                                    pagerState.animateScrollToPage(1)
                                                }
                                            }
                                        )
                                    }

                                    else -> Unit
                                }
                            }
                        }

                        1 -> {
                            // Ventana 2: Cuentas (en cuadrícula)
                            val accounts = if (state is DashboardUiState.Success) state.accounts else emptyList()

                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .navigationBarsPadding(),
                                contentPadding = PaddingValues(bottom = bottomScrollPadding),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                item {
                                    NewAccountPlaceholderCard(
                                        onClick = onAddAccount
                                    )
                                }

                                items(accounts.size) { index ->
                                    AccountCard(account = accounts[index])
                                }
                            }
                        }
                    }
                }
                }

                if (state is DashboardUiState.Success) {
                    QuickActionFabMenu(
                        expanded = isFabMenuExpanded,
                        onToggle = { isFabMenuExpanded = !isFabMenuExpanded },
                        onDismiss = { isFabMenuExpanded = false },
                        actions = listOf(
                            QuickActionItem(
                                label = "Registrar gasto",
                                onClick = onRegisterExpense
                            )
                        )
                    )
                }
            }
        }
    }
}
