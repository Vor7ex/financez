package com.personal.financez.ui.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.personal.financez.core.utils.CurrencyLoader
import com.personal.financez.data.local.AccountType
import com.personal.financez.ui.components.AmountInputStage
import com.personal.financez.ui.components.FormPrimaryActionBar
import com.personal.financez.ui.components.FormRowDivider
import com.personal.financez.ui.components.FormSectionCard
import com.personal.financez.ui.components.FormTextInputRow
import com.personal.financez.ui.components.PillSelector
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
    val typography = MaterialTheme.typography
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
    ) {
        TopBar(
            title = "Nueva cuenta",
            onNavigateBack = onNavigateBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState)
        ) {
            AmountInputStage(
                label = "Saldo inicial",
                value = state.balanceInput,
                onValueChange = onBalanceChange,
                currencyCode = state.currency,
                currencySymbol = CurrencyLoader.getSymbolForCurrency(state.currency),
                errorMessage = state.balanceError,
                onFocusLost = onBalanceFocusLost
            )

            FormSectionCard(
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                FormTextInputRow(
                    label = "Nombre",
                    value = state.name,
                    onValueChange = onNameChange,
                    placeholder = if (state.type == AccountType.EFECTIVO) {
                        "Billetera"
                    } else {
                        "Ahorros Bancolombia"
                    },
                    onFocusLost = onNameFocusLost,
                    errorMessage = state.nameError
                )

                FormRowDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tipo",
                        style = typography.titleSmall,
                        color = colors.onSurfaceVariant
                    )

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
                        labelProvider = { (_, label) -> label },
                        trackColor = colors.background,
                        height = 36.dp,
                        modifier = Modifier.width(204.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        FormPrimaryActionBar(
            buttonText = "Crear cuenta",
            onConfirm = onConfirm,
            isValid = state.isFormValid,
            isSubmitting = state.isSubmitting,
            errorMessage = state.submitError,
            onInvalidTap = { focusManager.clearFocus() }
        )
    }
}
