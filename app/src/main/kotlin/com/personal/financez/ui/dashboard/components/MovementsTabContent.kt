package com.personal.financez.ui.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.personal.financez.core.utils.MovementDirectionFilter
import com.personal.financez.core.utils.MovementListItem
import com.personal.financez.core.utils.MovementPeriodFilter
import com.personal.financez.core.utils.MovementPeriodSummary
import com.personal.financez.core.utils.formatMoney
import com.personal.financez.data.local.AccountMovementType
import com.personal.financez.ui.components.FinanceZIcons
import com.personal.financez.ui.dashboard.MovementsTabState

@Composable
fun MovementsTabContent(
    hasAccounts: Boolean,
    baseCurrency: String,
    state: MovementsTabState?,
    bottomScrollPadding: androidx.compose.ui.unit.Dp,
    onAddAccount: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onOpenFilterSheet: () -> Unit,
    onResetToCurrentMonth: () -> Unit,
    onToggleDirectionFilter: (MovementDirectionFilter) -> Unit,
    onMovementClick: (MovementListItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!hasAccounts || state == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            EmptyNetWorthMessage(onAddAccount = onAddAccount)
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = bottomScrollPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "period_header") {
            PeriodHeaderBar(
                state = state,
                onPreviousMonth = onPreviousMonth,
                onNextMonth = onNextMonth,
                onOpenFilterSheet = onOpenFilterSheet,
                onResetToCurrentMonth = onResetToCurrentMonth
            )
        }

        item(key = "period_summary") {
            PeriodSummaryCard(
                summary = state.summary,
                baseCurrency = baseCurrency,
                directionFilter = state.directionFilter,
                onToggleDirectionFilter = onToggleDirectionFilter
            )
        }

        when {
            state.totalHistoricalMovements == 0 -> {
                item(key = "empty_history") {
                    MovementsEmptyCard(
                        title = "Aún no tienes movimientos",
                        description = "Registra tu primer gasto o ingreso con el botón + para ver tu historial aquí."
                    )
                }
            }

            !state.hasMovementsInPeriod -> {
                item(key = "empty_period") {
                    MovementsEmptyCard(
                        title = "Sin movimientos en este período",
                        description = "No hay registros para ${state.periodLabel}.",
                        actionLabel = if (!state.isCurrentMonth) "Volver a este mes" else null,
                        onAction = if (!state.isCurrentMonth) onResetToCurrentMonth else null
                    )
                }
            }

            state.groupedMovements.isEmpty() -> {
                val missingLabel = if (state.directionFilter == MovementDirectionFilter.INCOME) {
                    "ingresos"
                } else {
                    "gastos"
                }
                item(key = "empty_direction") {
                    MovementsEmptyCard(
                        title = "Sin $missingLabel en este período",
                        description = "Hay movimientos del otro tipo en ${state.periodLabel}.",
                        actionLabel = "Ver todos",
                        onAction = { onToggleDirectionFilter(state.directionFilter) }
                    )
                }
            }

            else -> {
                state.groupedMovements.forEach { group ->
                    item(key = "header_${group.date}") {
                        Text(
                            text = group.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp, start = 4.dp)
                        )
                    }

                    items(group.items, key = { it.id }) { item ->
                        MovementRowItem(
                            item = item,
                            onClick = { onMovementClick(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PeriodHeaderBar(
    state: MovementsTabState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onOpenFilterSheet: () -> Unit,
    onResetToCurrentMonth: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val haptic = LocalHapticFeedback.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (state.periodFilter is MovementPeriodFilter.Month) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPreviousMonth()
                        }
                    ) {
                        Icon(
                            imageVector = FinanceZIcons.ChevronLeft,
                            contentDescription = "Mes anterior",
                            tint = colors.onSurface
                        )
                    }

                    Text(
                        text = state.periodLabel,
                        style = typography.titleSmall,
                        color = colors.onSurface
                    )

                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onNextMonth()
                        },
                        enabled = state.canNavigateNextMonth
                    ) {
                        Icon(
                            imageVector = FinanceZIcons.ChevronRight,
                            contentDescription = "Mes siguiente",
                            tint = if (state.canNavigateNextMonth) {
                                colors.onSurface
                            } else {
                                colors.onSurfaceVariant.copy(alpha = 0.35f)
                            }
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = FinanceZIcons.Calendar,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = state.periodLabel,
                        style = typography.titleSmall,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!state.isCurrentMonth) {
                    TextButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onResetToCurrentMonth()
                        }
                    ) {
                        Text(
                            text = "Este mes",
                            style = typography.labelMedium,
                            color = colors.primary
                        )
                    }
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenFilterSheet()
                    }
                ) {
                    Icon(
                        imageVector = FinanceZIcons.Filter,
                        contentDescription = "Filtrar período",
                        tint = colors.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun PeriodSummaryCard(
    summary: MovementPeriodSummary,
    baseCurrency: String,
    directionFilter: MovementDirectionFilter,
    onToggleDirectionFilter: (MovementDirectionFilter) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SummaryMetricTile(
                label = "Ingresos",
                amountText = summary.totalIncome.formatMoney(currencyCode = baseCurrency),
                valueColor = colors.primary,
                isSelected = directionFilter == MovementDirectionFilter.INCOME,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleDirectionFilter(MovementDirectionFilter.INCOME)
                },
                modifier = Modifier.weight(1f)
            )

            SummaryMetricTile(
                label = "Gastos",
                amountText = summary.totalExpense.formatMoney(currencyCode = baseCurrency),
                valueColor = colors.tertiary,
                isSelected = directionFilter == MovementDirectionFilter.EXPENSE,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleDirectionFilter(MovementDirectionFilter.EXPENSE)
                },
                modifier = Modifier.weight(1f)
            )

            SummaryMetricTile(
                label = "Balance neto",
                amountText = summary.netBalance.formatMoney(currencyCode = baseCurrency),
                valueColor = colors.onSurface,
                isSelected = false,
                onClick = null,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SummaryMetricTile(
    label: String,
    amountText: String,
    valueColor: Color,
    isSelected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    val tileModifier = modifier
        .clip(MaterialTheme.shapes.medium)
        .then(
            if (isSelected) {
                Modifier.background(colors.surfaceVariant)
            } else {
                Modifier
            }
        )
        .then(
            if (onClick != null) {
                Modifier.clickable(onClick = onClick)
            } else {
                Modifier
            }
        )
        .padding(horizontal = 8.dp, vertical = 6.dp)

    Column(modifier = tileModifier) {
        Text(
            text = label,
            style = typography.labelSmall,
            color = if (isSelected) valueColor else colors.onSurfaceVariant,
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

@Composable
private fun MovementRowItem(
    item: MovementListItem,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val haptic = LocalHapticFeedback.current

    val isIncome = item.type == AccountMovementType.INGRESO
    val directionColor = if (isIncome) colors.primary else colors.tertiary
    val directionIcon = if (isIncome) FinanceZIcons.Income else FinanceZIcons.Expense
    val signedPrefix = if (isIncome) "+" else "-"
    val formattedAmount = "$signedPrefix${item.amountCents.formatMoney(currencyCode = item.currencyCode)}"

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        shape = MaterialTheme.shapes.large,
        color = colors.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(38.dp),
                shape = CircleShape,
                color = directionColor.copy(alpha = 0.14f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = directionIcon,
                        contentDescription = null,
                        tint = directionColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.concept,
                    style = typography.bodyLarge,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.accountName,
                        style = typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.hasNote) {
                        Icon(
                            imageVector = FinanceZIcons.Note,
                            contentDescription = "Tiene nota",
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            Text(
                text = formattedAmount,
                style = typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = directionColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MovementsEmptyCard(
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = typography.titleSmall,
                color = colors.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = description,
                style = typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                TextButton(onClick = onAction) {
                    Text(
                        text = actionLabel,
                        style = typography.labelLarge,
                        color = colors.primary
                    )
                }
            }
        }
    }
}
