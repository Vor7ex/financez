package com.personal.financez.ui.dashboard.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.personal.financez.core.utils.MovementPeriodSummary
import com.personal.financez.core.utils.formatMoney
import com.personal.financez.ui.components.FinanceZIcons

/**
 * Tarjeta compacta en Patrimonio con el resumen de ingresos, gastos y balance neto del mes actual.
 * Al tocarla navega directamente a la sección Movimientos.
 */
@Composable
fun MonthlyFlowSummaryCard(
    monthLabel: String,
    summary: MovementPeriodSummary,
    baseCurrency: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val haptic = LocalHapticFeedback.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        shape = MaterialTheme.shapes.large,
        color = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Resumen del mes",
                        style = typography.titleSmall,
                        color = colors.onSurface
                    )
                    if (monthLabel.isNotEmpty()) {
                        Text(
                            text = monthLabel,
                            style = typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                }

                Icon(
                    imageVector = FinanceZIcons.ChevronRight,
                    contentDescription = "Ir a Movimientos",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MonthlyFlowMetric(
                    label = "Ingresos",
                    amountText = summary.totalIncome.formatMoney(currencyCode = baseCurrency),
                    valueColor = colors.primary,
                    modifier = Modifier.weight(1f)
                )
                MonthlyFlowMetric(
                    label = "Gastos",
                    amountText = summary.totalExpense.formatMoney(currencyCode = baseCurrency),
                    valueColor = colors.tertiary,
                    modifier = Modifier.weight(1f)
                )
                MonthlyFlowMetric(
                    label = "Balance neto",
                    amountText = summary.netBalance.formatMoney(currencyCode = baseCurrency),
                    valueColor = colors.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MonthlyFlowMetric(
    label: String,
    amountText: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Column(modifier = modifier) {
        Text(
            text = label,
            style = typography.labelSmall,
            color = colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = amountText,
            style = typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
