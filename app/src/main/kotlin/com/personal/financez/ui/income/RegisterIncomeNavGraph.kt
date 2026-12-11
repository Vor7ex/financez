package com.personal.financez.ui.income

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.room.withTransaction
import com.personal.financez.AppContainer
import com.personal.financez.data.repository.DefaultAccountRepository
import com.personal.financez.data.repository.DefaultMovementRepository
import com.personal.financez.ui.navigation.FeatureNavGraph
import com.personal.financez.ui.navigation.NavRoutes

class RegisterIncomeNavGraph : FeatureNavGraph {

    override fun registerGraph(
        navGraphBuilder: NavGraphBuilder,
        navController: NavHostController,
        appContainer: AppContainer
    ) {
        navGraphBuilder.composable(route = NavRoutes.REGISTER_INCOME) {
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
                    accountMovementDao = appContainer.database.accountMovementDao(),
                    runInTransaction = { block ->
                        appContainer.database.withTransaction {
                            block()
                        }
                    }
                )
            }

            val viewModel: RegisterIncomeViewModel = viewModel {
                RegisterIncomeViewModel(
                    accountRepository = accountRepository,
                    movementRepository = movementRepository,
                    preferencesRepository = appContainer.preferencesRepository
                )
            }

            val state by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(viewModel) {
                viewModel.dismissEvent.collect {
                    navController.popBackStack()
                }
            }

            RegisterIncomeScreen(
                state = state,
                onSelectAccount = viewModel::selectAccount,
                onAccountSelectorDismissed = viewModel::onAccountSelectorDismissed,
                onAmountChange = viewModel::updateAmount,
                onAmountFocusLost = viewModel::onAmountFocusLost,
                onConceptChange = viewModel::updateConcept,
                onConceptFocusLost = viewModel::onConceptFocusLost,
                onDateChange = viewModel::updateDate,
                onNoteChange = viewModel::updateNote,
                onNoteFocusLost = viewModel::onNoteFocusLost,
                onConfirm = viewModel::onConfirmClick,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
