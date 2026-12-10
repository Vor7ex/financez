package com.personal.financez.ui.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp
import com.personal.financez.core.utils.CurrencyLoader
import com.personal.financez.data.local.AccountType
import com.personal.financez.ui.account.components.BigAmountInput
import com.personal.financez.ui.account.components.FormItem
import com.personal.financez.ui.components.BottomConfirmationBar
import com.personal.financez.ui.components.CurrencyCodeFlag
import com.personal.financez.ui.components.PillSelector
import com.personal.financez.ui.components.TextField
import com.personal.financez.ui.components.TopBar

@Composable
fun CreateAccountScreen(
    state: CreateAccountUiState,
    onNameChange: (String) -> Unit,
    onNameFocusLost: () -> Unit,
    onTypeChange: (AccountType) -> Unit,
    onBalanceChange: (String) -> Unit,
    onBalanceFocusLost: () -> Unit,
    onConfirm: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    var nameHasBeenFocused by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding()
    ) {
        TopBar(
            title = "Nueva Cuenta",
            onNavigateBack = onNavigateBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FormItem(title = "Nombre de la cuenta") {
                TextField(
                    value = state.name,
                    onValueChange = onNameChange,
                    modifier = Modifier.onFocusChanged { focusState ->
                        if (focusState.isFocused) {
                            nameHasBeenFocused = true
                        } else if (nameHasBeenFocused) {
                            onNameFocusLost()
                        }
                    },
                    placeholderText = if (state.type == AccountType.EFECTIVO) {
                        "Ej. Billetera o alcancía"
                    } else {
                        "Ej. Ahorros Bancolombia"
                    },
                    errorMessage = state.nameError
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            FormItem(title = "Tipo de cuenta") {
                val accountTypes = remember {
                    listOf(
                        AccountType.CUENTA_BANCARIA to "Bancaria",
                        AccountType.EFECTIVO to "Efectivo"
                    )
                }
                val selectedTypeIndex = if (state.type == AccountType.CUENTA_BANCARIA) 0 else 1

                PillSelector(
                    items = accountTypes,
                    selectedIndex = selectedTypeIndex,
                    onSelect = { (type, _) -> onTypeChange(type) },
                    labelProvider = { (_, label) -> label }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            FormItem(
                title = "Saldo inicial",
                headerTrailing = {
                    Spacer(modifier = Modifier.width(8.dp))
                    CurrencyCodeFlag(
                        currencyCode = state.currency,
                        onClick = null
                    )
                }
            ) {
                BigAmountInput(
                    value = state.balanceInput,
                    onValueChange = onBalanceChange,
                    currencySymbol = CurrencyLoader.getSymbolForCurrency(state.currency),
                    errorMessage = state.balanceError,
                    onFocusLost = onBalanceFocusLost
                )
            }
        }

        BottomConfirmationBar(
            onConfirm = onConfirm,
            buttonText = "Crear cuenta",
            enabled = state.canSubmit,
            errorMessage = state.submitError
        )
    }
}
