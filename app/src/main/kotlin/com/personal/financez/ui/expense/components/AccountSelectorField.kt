package com.personal.financez.ui.expense.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.personal.financez.core.utils.formatMoney
import com.personal.financez.data.local.AccountEntity
import com.personal.financez.data.local.AccountType
import com.personal.financez.ui.components.FormValueRow

@Composable
fun AccountSelectorField(
    selectedAccount: AccountEntity?,
    onClick: () -> Unit,
    errorMessage: String? = null,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    FormValueRow(
        label = "Cuenta",
        value = selectedAccount?.name,
        onClick = onClick,
        placeholder = "Seleccionar",
        supportingContent = selectedAccount?.let { account ->
            {
                val typeLabel = if (account.type == AccountType.EFECTIVO) "Efectivo" else "Bancaria"
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = typeLabel,
                        style = typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1
                    )
                    Text(
                        text = account.balance.formatMoney(account.currency),
                        style = typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        errorMessage = errorMessage,
        modifier = modifier
    )
}
