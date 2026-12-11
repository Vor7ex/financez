package com.personal.financez.ui.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.personal.financez.core.utils.formatMoney
import com.personal.financez.core.utils.formatSharePercent
import com.personal.financez.data.local.AccountType
import com.personal.financez.ui.components.PillSelector
import com.personal.financez.ui.dashboard.AccountDistributionItem

private enum class AccountFilter(val label: String) {
    ALL("Todas"),
    BANK("Bancarias"),
    CASH("Efectivo")
}

/**
 * Sección de distribución por cuenta ordenada de mayor a menor saldo,
 * con filtro rápido y filas limpias sin separadores ASCII ni badges.
 */
@Composable
fun AccountDistributionSection(
    items: List<AccountDistributionItem>,
    hasBalance: Boolean,
    onViewAllAccounts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val shapes = MaterialTheme.shapes
    var activeFilter by rememberSaveable { mutableStateOf(AccountFilter.ALL) }

    val filteredItems = remember(items, activeFilter) {
        when (activeFilter) {
            AccountFilter.ALL -> items
            AccountFilter.BANK -> items.filter { it.account.type == AccountType.CUENTA_BANCARIA }
            AccountFilter.CASH -> items.filter { it.account.type == AccountType.EFECTIVO }
        }
    }.take(5)

    val actionLabel = if (items.size > 5) "Ver todas (${items.size})" else "Ver cuentas"

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Distribución",
                style = typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.onBackground
            )

            Text(
                text = actionLabel,
                style = typography.titleSmall,
                color = colors.primary,
                modifier = Modifier
                    .clip(shapes.small)
                    .clickable(onClick = onViewAllAccounts)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }

        val filters = remember { AccountFilter.entries }
        PillSelector(
            items = filters,
            selectedIndex = filters.indexOf(activeFilter),
            onSelect = { activeFilter = it },
            labelProvider = { it.label },
            trackColor = colors.surface,
            height = 42.dp
        )

        if (filteredItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shapes.medium)
                    .background(colors.surface)
                    .padding(horizontal = 18.dp, vertical = 18.dp)
            ) {
                Text(
                    text = "Sin cuentas en esta vista",
                    style = typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                filteredItems.forEach { item ->
                    AccountDistributionRow(
                        item = item,
                        hasBalance = hasBalance
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountDistributionRow(
    item: AccountDistributionItem,
    hasBalance: Boolean
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val account = item.account
    val typeLabel = if (account.type == AccountType.EFECTIVO) "Efectivo" else "Bancaria"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(colors.surface)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = account.name,
                style = typography.titleMedium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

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
                    text = account.currency,
                    style = typography.bodySmall,
                    color = colors.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 1
                )
            }
        }

        Column(
            modifier = Modifier.widthIn(max = 180.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = account.balance.formatMoney(account.currency),
                style = typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (hasBalance && item.sharePercent > 0.0) {
                Text(
                    text = item.sharePercent.formatSharePercent(),
                    style = typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
