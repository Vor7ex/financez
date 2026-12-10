package com.personal.financez.ui.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.personal.financez.core.utils.formatMoney
import com.personal.financez.core.utils.formatSharePercent
import com.personal.financez.data.local.AccountType
import com.personal.financez.ui.dashboard.AccountDistributionItem

/**
 * Sección de distribución por cuenta ordenada de mayor a menor saldo,
 * con barra proporcional delgada y enlace directo a la pestaña de Cuentas.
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
    val visibleItems = items.take(5)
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
                style = typography.titleMedium,
                color = colors.onBackground
            )

            Text(
                text = actionLabel,
                style = typography.titleSmall,
                color = colors.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onViewAllAccounts)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.surface)
        ) {
            visibleItems.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = colors.outline.copy(alpha = 0.55f)
                    )
                }

                AccountDistributionRow(
                    item = item,
                    hasBalance = hasBalance
                )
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
    val barColor = if (account.type == AccountType.EFECTIVO) {
        colors.onSurfaceVariant.copy(alpha = 0.55f)
    } else {
        colors.primary
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = account.name,
                    style = typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = typeLabel,
                    style = typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Column(
                modifier = Modifier.widthIn(max = 180.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = account.balance.formatMoney(account.currency),
                    style = typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = item.sharePercent.formatSharePercent(),
                    style = typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        if (hasBalance && item.sharePercent > 0.0) {
            Spacer(modifier = Modifier.height(8.dp))
            val fraction = (item.sharePercent.toFloat() / 100f)
                .takeIf { it.isFinite() }
                ?.coerceIn(0.02f, 1f)
                ?: 0.02f
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(2.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(barColor)
            )
        }
    }
}
