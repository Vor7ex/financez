package com.personal.financez.ui.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.personal.financez.core.utils.formatMoney
import com.personal.financez.core.utils.formatSharePercent
import com.personal.financez.ui.dashboard.PatrimonySummary
import java.math.BigInteger

/**
 * Tarjeta principal de patrimonio consolidado con barras porcentuales directas
 * (sin pista contenedora) y desglose por categoría en filas limpias.
 */
@Composable
fun NetWorthHeroCard(
    consolidatedNetWorth: BigInteger,
    baseCurrency: String,
    accountCount: Int,
    summary: PatrimonySummary? = null,
    isEmptyState: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(colors.surface)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Patrimonio neto",
                style = typography.bodyMedium,
                color = colors.onSurfaceVariant
            )

            Text(
                text = baseCurrency,
                style = typography.labelMedium,
                color = colors.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = consolidatedNetWorth.formatMoney(baseCurrency),
            style = typography.displaySmall.copy(fontFeatureSettings = "tnum"),
            color = if (isEmptyState) colors.onSurfaceVariant else colors.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (summary != null && !isEmptyState) {
            if (summary.hasPositiveComposition) {
                Spacer(modifier = Modifier.height(18.dp))

                CompositionPercentBars(
                    bankBalance = summary.bankBalance,
                    cashBalance = summary.cashBalance,
                    bankSharePercent = summary.bankSharePercent,
                    cashSharePercent = summary.cashSharePercent,
                    bankColor = colors.primary,
                    cashColor = colors.secondaryContainer
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CompositionBreakdownRow(
                    label = "Bancaria",
                    shareText = summary.bankSharePercent.formatSharePercent(),
                    amountText = summary.bankBalance.formatMoney(baseCurrency),
                    indicatorColor = colors.primary
                )

                CompositionBreakdownRow(
                    label = "Efectivo",
                    shareText = summary.cashSharePercent.formatSharePercent(),
                    amountText = summary.cashBalance.formatMoney(baseCurrency),
                    indicatorColor = colors.secondaryContainer
                )
            }
        } else {
            Spacer(modifier = Modifier.height(10.dp))

            val countLabel = when (accountCount) {
                0 -> "Sin cuentas"
                1 -> "1 cuenta"
                else -> "$accountCount cuentas"
            }
            Text(
                text = countLabel,
                style = typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CompositionPercentBars(
    bankBalance: BigInteger,
    cashBalance: BigInteger,
    bankSharePercent: Double,
    cashSharePercent: Double,
    bankColor: Color,
    cashColor: Color
) {
    val hasBank = bankBalance > BigInteger.ZERO
    val hasCash = cashBalance > BigInteger.ZERO

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (hasBank && hasCash) {
            val bankWeight = (bankSharePercent.toFloat() / 100f)
                .takeIf { it.isFinite() }
                ?.coerceIn(0.05f, 1f)
                ?: 0.5f
            val cashWeight = (cashSharePercent.toFloat() / 100f)
                .takeIf { it.isFinite() }
                ?.coerceIn(0.05f, 1f)
                ?: 0.5f

            Box(
                modifier = Modifier
                    .weight(bankWeight)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(bankColor)
            )
            Box(
                modifier = Modifier
                    .weight(cashWeight)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(cashColor)
            )
        } else if (hasBank || hasCash) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(if (hasBank) bankColor else cashColor)
            )
        }
    }
}

@Composable
private fun CompositionBreakdownRow(
    label: String,
    shareText: String,
    amountText: String,
    indicatorColor: Color
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(indicatorColor)
            )

            Text(
                text = label,
                style = typography.bodyMedium,
                color = colors.onSurface,
                maxLines = 1
            )

            Text(
                text = shareText,
                style = typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = colors.onSurfaceVariant,
                maxLines = 1
            )
        }

        Text(
            text = amountText,
            style = typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
