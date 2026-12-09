package com.personal.financez.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.personal.financez.AppContainer
import com.personal.financez.core.utils.CurrencyLoader
import com.personal.financez.ui.navigation.FeatureNavGraph
import com.personal.financez.ui.navigation.NavRoutes

class OnboardingNavGraph : FeatureNavGraph {

    override fun registerGraph(
        navGraphBuilder: NavGraphBuilder,
        navController: NavHostController,
        appContainer: AppContainer
    ) {
        navGraphBuilder.composable(route = NavRoutes.ONBOARDING) {
            val catalog = remember(appContainer) {
                CurrencyLoader.loadAllCurrencies(appContainer.context)
            }
            val viewModel: OnboardingViewModel = viewModel {
                OnboardingViewModel(
                    preferencesRepository = appContainer.preferencesRepository,
                    catalog = catalog
                )
            }

            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            when (val state = uiState) {
                is OnboardingUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }

                is OnboardingUiState.SelectCurrency -> {
                    CurrencySelectionScreen(
                        state = state,
                        onSelectCurrency = viewModel::selectCurrency,
                        onConfirm = viewModel::confirmSelection
                    )
                }

                is OnboardingUiState.Completed -> {
                    LaunchedEffect(Unit) {
                        navController.navigate(NavRoutes.DASHBOARD) {
                            popUpTo(NavRoutes.ONBOARDING) { inclusive = true }
                        }
                    }
                }
            }
        }
    }
}
