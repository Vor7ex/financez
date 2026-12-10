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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.personal.financez.ui.dashboard.components.DashboardTopBar
import com.personal.financez.ui.dashboard.components.EmptyNetWorthMessage
import com.personal.financez.ui.dashboard.components.NetWorthHeroCard
import com.personal.financez.ui.dashboard.components.NewAccountPlaceholderCard
import com.personal.financez.ui.navigation.FeatureNavGraph
import com.personal.financez.ui.navigation.NavRoutes
import kotlinx.coroutines.launch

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
    modifier: Modifier = Modifier
) {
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
            val netWorth = if (state is DashboardUiState.Success) state.consolidatedNetWorth else 0L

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

            Column(
                modifier = modifier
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
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    when (page) {
                        0 -> {
                            // Ventana 1: Patrimonio
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(end = 12.dp)
                            ) {
                                NetWorthHeroCard(
                                    consolidatedNetWorth = netWorth,
                                    baseCurrency = baseCurrency
                                )

                                if (state is DashboardUiState.Empty) {
                                    Spacer(modifier = Modifier.height(18.dp))

                                    EmptyNetWorthMessage(
                                        onNavigateToAccounts = {
                                            coroutineScope.launch {
                                                pagerState.animateScrollToPage(1)
                                            }
                                        }
                                    )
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
                                    .navigationBarsPadding()
                                    .padding(start = 12.dp),
                                contentPadding = PaddingValues(bottom = 24.dp),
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
        }
    }
}
