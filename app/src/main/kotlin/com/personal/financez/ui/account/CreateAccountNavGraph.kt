package com.personal.financez.ui.account

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.personal.financez.data.repository.DefaultAccountRepository
import com.personal.financez.AppContainer
import com.personal.financez.ui.navigation.FeatureNavGraph
import com.personal.financez.ui.navigation.NavRoutes

class CreateAccountNavGraph : FeatureNavGraph {

    override fun registerGraph(
        navGraphBuilder: NavGraphBuilder,
        navController: NavHostController,
        appContainer: AppContainer
    ) {
        navGraphBuilder.composable(route = NavRoutes.CREATE_ACCOUNT) {
            val accountRepository = remember(appContainer) {
                DefaultAccountRepository(
                    institutionDao = appContainer.database.institutionDao(),
                    accountDao = appContainer.database.accountDao(),
                    context = appContainer.context
                )
            }

            val viewModel: CreateAccountViewModel = viewModel {
                CreateAccountViewModel(
                    accountRepository = accountRepository,
                    preferencesRepository = appContainer.preferencesRepository
                )
            }

            val state by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(viewModel) {
                viewModel.dismissEvent.collect {
                    navController.popBackStack()
                }
            }

            CreateAccountScreen(
                state = state,
                onNameChange = viewModel::updateName,
                onNameFocusLost = viewModel::onNameFocusLost,
                onTypeChange = viewModel::updateType,
                onBalanceChange = viewModel::updateBalance,
                onBalanceFocusLost = viewModel::onBalanceFocusLost,
                onConfirm = viewModel::onConfirmClick,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
