package com.personal.financez.ui.dashboard.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.personal.financez.core.utils.MovementDirectionFilter
import com.personal.financez.core.utils.MovementListItem
import com.personal.financez.core.utils.MovementPeriodFilter
import com.personal.financez.core.utils.MovementPeriodSummary
import com.personal.financez.core.utils.formatMoney
import com.personal.financez.data.local.AccountMovementType
import com.personal.financez.ui.components.FinanceZIcons
import com.personal.financez.ui.components.FormRowDivider
import com.personal.financez.ui.dashboard.MovementsTabState

@Composable
fun MovementsTabContent(
    hasAccounts: Boolean,
    baseCurrency: String,
    state: MovementsTabState?,
    bottomScrollPadding: Dp,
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "period_header") {
            PeriodControlCard(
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
                        actionLabel = "Cambiar período",
                        onAction = onOpenFilterSheet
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
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp, bottom = 0.dp, start = 4.dp)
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

/**
 * Control de período con geometría fija y estable:
 * la etiqueta central ocupa `weight(1f)` para que nombres largos como "Septiembre 2026"
 * jamás desplacen las flechas ni el botón de filtro.
 */
@Composable
private fun PeriodControlCard(
    state: MovementsTabState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onOpenFilterSheet: () -> Unit,
    onResetToCurrentMonth: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val shapes = MaterialTheme.shapes
    val haptic = LocalHapticFeedback.current

    val isCustomFilter = state.periodFilter !is MovementPeriodFilter.Month
    val filterButtonBg by animateColorAsState(
        targetValue = if (!state.isCurrentMonth) {
            colors.primary.copy(alpha = 0.16f)
        } else {
            colors.surfaceContainerHigh
        },
        label = "filter_btn_bg"
    )
    val filterButtonTint by animateColorAsState(
        targetValue = if (!state.isCurrentMonth) colors.primary else colors.onSurface,
        label = "filter_btn_tint"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.large)
            .background(colors.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isCustomFilter) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPreviousMonth()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = FinanceZIcons.ChevronLeft,
                        contentDescription = "Mes anterior",
                        tint = colors.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(shapes.small)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenFilterSheet()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.periodLabel,
                        style = typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(enabled = state.canNavigateNextMonth) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onNextMonth()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = FinanceZIcons.ChevronRight,
                        contentDescription = "Mes siguiente",
                        tint = if (state.canNavigateNextMonth) {
                            colors.onSurface
                        } else {
                            colors.onSurfaceVariant.copy(alpha = 0.28f)
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(shapes.small)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenFilterSheet()
                        }
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = FinanceZIcons.Calendar,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = state.periodLabel,
                        style = typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .width(1.dp)
                    .height(22.dp)
                    .background(colors.onSurface.copy(alpha = 0.08f))
            )

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(filterButtonBg)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenFilterSheet()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = FinanceZIcons.Filter,
                    contentDescription = "Filtrar período",
                    tint = filterButtonTint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = !state.isCurrentMonth,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            val modeLabel = when (state.periodFilter) {
                is MovementPeriodFilter.Month -> "Mes seleccionado"
                MovementPeriodFilter.Today, MovementPeriodFilter.Last7Days -> "Período rápido"
                is MovementPeriodFilter.SpecificDate -> "Fecha específica"
                is MovementPeriodFilter.CustomRange -> "Rango personalizado"
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                FormRowDivider(modifier = Modifier.padding(horizontal = 16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = modeLabel,
                        style = typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "Volver al mes actual",
                        style = typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.primary,
                        modifier = Modifier
                            .clip(shapes.small)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onResetToCurrentMonth()
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

/**
 * Resumen del período con jerarquía clara:
 * - Balance neto arriba como cifra informativa neutra.
 * - Ingresos y Gastos abajo como dos botones táctiles reales que alternan el filtro por dirección.
 */
@Composable
private fun PeriodSummaryCard(
    summary: MovementPeriodSummary,
    baseCurrency: String,
    directionFilter: MovementDirectionFilter,
    onToggleDirectionFilter: (MovementDirectionFilter) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(colors.surface)
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Balance neto",
                style = typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
            Text(
                text = baseCurrency,
                style = typography.labelMedium,
                color = colors.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = summary.netBalance.formatMoney(currencyCode = baseCurrency),
            style = typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
            color = colors.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DirectionFilterButton(
                label = "Ingresos",
                amountText = summary.totalIncome.formatMoney(currencyCode = baseCurrency),
                icon = FinanceZIcons.Income,
                accentColor = colors.primary,
                onAccentColor = colors.onPrimary,
                isSelected = directionFilter == MovementDirectionFilter.INCOME,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleDirectionFilter(MovementDirectionFilter.INCOME)
                },
                modifier = Modifier.weight(1f)
            )

            DirectionFilterButton(
                label = "Gastos",
                amountText = summary.totalExpense.formatMoney(currencyCode = baseCurrency),
                icon = FinanceZIcons.Expense,
                accentColor = colors.tertiary,
                onAccentColor = colors.onTertiary,
                isSelected = directionFilter == MovementDirectionFilter.EXPENSE,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleDirectionFilter(MovementDirectionFilter.EXPENSE)
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DirectionFilterButton(
    label: String,
    amountText: String,
    icon: ImageVector,
    accentColor: Color,
    onAccentColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    val containerColor by animateColorAsState(
        targetValue = if (isSelected) accentColor else colors.surfaceContainerHigh,
        label = "direction_btn_bg_$label"
    )
    val iconContainerColor by animateColorAsState(
        targetValue = if (isSelected) {
            onAccentColor.copy(alpha = 0.14f)
        } else {
            accentColor.copy(alpha = 0.14f)
        },
        label = "direction_btn_icon_bg_$label"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isSelected) onAccentColor else accentColor,
        label = "direction_btn_icon_tint_$label"
    )
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) {
            onAccentColor.copy(alpha = 0.85f)
        } else {
            colors.onSurfaceVariant
        },
        label = "direction_btn_label_$label"
    )
    val amountColor by animateColorAsState(
        targetValue = if (isSelected) onAccentColor else accentColor,
        label = "direction_btn_amount_$label"
    )

    Surface(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = containerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(iconContainerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(13.dp)
                    )
                }

                Text(
                    text = label,
                    style = typography.bodySmall.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = amountText,
                style = typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = amountColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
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

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(colors.surface)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(directionColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = directionIcon,
                contentDescription = null,
                tint = directionColor,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = item.concept,
                style = typography.titleMedium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
            style = typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = directionColor,
            maxLines = 1
        )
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
    val shapes = MaterialTheme.shapes

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.large)
            .background(colors.surface)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = typography.titleMedium.copy(fontWeight = FontWeight.Bold),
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
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = actionLabel,
                style = typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.primary,
                modifier = Modifier
                    .clip(shapes.small)
                    .clickable(onClick = onAction)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}
