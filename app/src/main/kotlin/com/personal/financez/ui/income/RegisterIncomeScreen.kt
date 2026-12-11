package com.personal.financez.ui.income

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.personal.financez.core.utils.CurrencyLoader
import com.personal.financez.ui.components.AccountSelectorField
import com.personal.financez.ui.components.AccountSelectorSheet
import com.personal.financez.ui.components.AmountInputStage
import com.personal.financez.ui.components.FormMultilineInputRow
import com.personal.financez.ui.components.FormPrimaryActionBar
import com.personal.financez.ui.components.FormRowDivider
import com.personal.financez.ui.components.FormSectionCard
import com.personal.financez.ui.components.FormTextInputRow
import com.personal.financez.ui.components.MovementDateField
import com.personal.financez.ui.components.TopBar
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterIncomeScreen(
    state: RegisterIncomeUiState,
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
    val focusManager = LocalFocusManager.current
    var showAccountSheet by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
    ) {
        TopBar(
            title = "Registrar ingreso",
            onNavigateBack = onNavigateBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState)
        ) {
            AmountInputStage(
                label = "Monto",
                value = state.amountInput,
                onValueChange = onAmountChange,
                currencyCode = state.currency,
                currencySymbol = CurrencyLoader.getSymbolForCurrency(state.currency),
                errorMessage = state.amountError,
                onFocusLost = onAmountFocusLost,
                accentColor = colors.primary,
                directionPrefix = "+"
            )

            FormSectionCard(
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                AccountSelectorField(
                    selectedAccount = state.selectedAccount,
                    onClick = { showAccountSheet = true },
                    errorMessage = state.accountError
                )

                FormRowDivider()

                FormTextInputRow(
                    label = "Concepto",
                    value = state.concept,
                    onValueChange = onConceptChange,
                    placeholder = "Nómina, venta, reembolso...",
                    onFocusLost = onConceptFocusLost,
                    errorMessage = state.conceptError
                )

                FormRowDivider()

                MovementDateField(
                    selectedDate = state.selectedDate,
                    today = state.today,
                    onDateSelected = onDateChange
                )

                FormRowDivider()

                FormMultilineInputRow(
                    label = "Nota",
                    value = state.note,
                    onValueChange = onNoteChange,
                    placeholder = "Escribe una nota...",
                    onFocusLost = onNoteFocusLost,
                    errorMessage = state.noteError,
                    minLines = 3,
                    maxLines = 6
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        FormPrimaryActionBar(
            buttonText = "Guardar ingreso",
            onConfirm = onConfirm,
            isValid = state.isFormValid,
            isSubmitting = state.isSubmitting,
            errorMessage = state.submitError,
            onInvalidTap = { focusManager.clearFocus() }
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
