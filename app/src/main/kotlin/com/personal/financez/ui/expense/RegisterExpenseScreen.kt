package com.personal.financez.ui.expense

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
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.personal.financez.ui.components.BigAmountInput
import com.personal.financez.ui.components.BottomConfirmationBar
import com.personal.financez.ui.components.CurrencyCodeFlag
import com.personal.financez.ui.components.FormItem
import com.personal.financez.ui.components.TextField
import com.personal.financez.ui.components.TopBar
import com.personal.financez.ui.expense.components.AccountSelectorField
import com.personal.financez.ui.expense.components.AccountSelectorSheet
import com.personal.financez.ui.expense.components.ExpenseDateField
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterExpenseScreen(
    state: RegisterExpenseUiState,
    onSelectAccount: (String) -> Unit,
    onAccountSelectorDismissed: () -> Unit,
    onAmountChange: (String) -> Unit,
    onAmountFocusLost: () -> Unit,
    onConceptChange: (String) -> Unit,
    onConceptFocusLost: () -> Unit,
    onDateChange: (LocalDate) -> Unit,
    onNoteChange: (String) -> Unit,
    onNoteFocusLost: () -> Unit,
    onConfirm: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    var conceptHasBeenFocused by remember { mutableStateOf(false) }
    var noteHasBeenFocused by remember { mutableStateOf(false) }
    var showAccountSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding()
    ) {
        TopBar(
            title = "Nuevo Gasto",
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
            FormItem(
                title = "Monto",
                headerTrailing = {
                    Spacer(modifier = Modifier.width(8.dp))
                    CurrencyCodeFlag(
                        currencyCode = state.currency,
                        onClick = null
                    )
                }
            ) {
                BigAmountInput(
                    value = state.amountInput,
                    onValueChange = onAmountChange,
                    currencySymbol = CurrencyLoader.getSymbolForCurrency(state.currency),
                    errorMessage = state.amountError,
                    onFocusLost = onAmountFocusLost
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            FormItem(title = "Cuenta de origen") {
                AccountSelectorField(
                    selectedAccount = state.selectedAccount,
                    onClick = { showAccountSheet = true },
                    errorMessage = state.accountError
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            FormItem(title = "Concepto") {
                TextField(
                    value = state.concept,
                    onValueChange = onConceptChange,
                    modifier = Modifier.onFocusChanged { focusState ->
                        if (focusState.isFocused) {
                            conceptHasBeenFocused = true
                        } else if (conceptHasBeenFocused) {
                            onConceptFocusLost()
                        }
                    },
                    placeholderText = "Ej. Almuerzo, supermercado, transporte",
                    errorMessage = state.conceptError
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            FormItem(title = "Fecha") {
                ExpenseDateField(
                    selectedDate = state.selectedDate,
                    today = state.today,
                    onDateSelected = onDateChange
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            FormItem(title = "Nota (opcional)") {
                TextField(
                    value = state.note,
                    onValueChange = onNoteChange,
                    modifier = Modifier.onFocusChanged { focusState ->
                        if (focusState.isFocused) {
                            noteHasBeenFocused = true
                        } else if (noteHasBeenFocused) {
                            onNoteFocusLost()
                        }
                    },
                    placeholderText = "Ej. Detalles adicionales",
                    errorMessage = state.noteError,
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4
                )
            }
        }

        BottomConfirmationBar(
            onConfirm = onConfirm,
            buttonText = "Registrar gasto",
            enabled = state.canSubmit,
            errorMessage = state.submitError
        )
    }

    if (showAccountSheet) {
        AccountSelectorSheet(
            accounts = state.accounts,
            selectedAccountId = state.selectedAccountId,
            onSelectAccount = { account ->
                onSelectAccount(account.id)
                showAccountSheet = false
            },
            onDismiss = {
                showAccountSheet = false
                onAccountSelectorDismissed()
            }
        )
    }
}
