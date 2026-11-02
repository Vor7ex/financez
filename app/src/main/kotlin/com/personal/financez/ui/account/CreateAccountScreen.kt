package com.personal.financez.ui.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.personal.financez.data.local.AccountType
import com.personal.financez.ui.account.components.BigAmountInput
import com.personal.financez.ui.account.components.FormItem
import com.personal.financez.ui.components.CurrencyCatalogSheet
import com.personal.financez.ui.components.CurrencyCodeFlag
import com.personal.financez.ui.components.PillSelector
import com.personal.financez.ui.components.TextField
import com.personal.financez.ui.components.TopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateAccountScreen(
    state: CreateAccountUiState,
    onNameChange: (String) -> Unit,
    onTypeChange: (AccountType) -> Unit,
    onBalanceChange: (String) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    var isCurrencySheetVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Barra superior reutilizable
        TopBar(
            title = "Nueva Cuenta",
            onNavigateBack = onNavigateBack
        )

        // Contenido del formulario modularizado con FormItem
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Nombre de la cuenta
            FormItem(title = "Nombre de la cuenta") {
                TextField(
                    value = state.name,
                    onValueChange = onNameChange,
                    placeholderText = if (state.type == AccountType.EFECTIVO) "Ej. Efectivo cartera" else "Ej. Ahorros Bancolombia",
                    errorMessage = state.nameError
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Tipo de cuenta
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

            // 3. Saldo inicial
            FormItem(
                title = "Saldo inicial",
                headerTrailing = {
                    Spacer(modifier = Modifier.width(8.dp))
                    CurrencyCodeFlag(
                        currencyCode = state.currency,
                        onClick = { isCurrencySheetVisible = true }
                    )
                }
            ) {
                BigAmountInput(
                    value = state.balanceInput,
                    onValueChange = onBalanceChange,
                    errorMessage = state.balanceError
                )
            }
        }
    }

    if (isCurrencySheetVisible) {
        CurrencyCatalogSheet(
            selectedCurrencyCode = state.currency,
            onSelectCurrency = { currency ->
                onCurrencyChange(currency.code)
                isCurrencySheetVisible = false
            },
            onDismiss = { isCurrencySheetVisible = false }
        )
    }
}
