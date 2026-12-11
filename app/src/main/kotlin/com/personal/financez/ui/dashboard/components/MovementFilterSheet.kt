package com.personal.financez.ui.dashboard.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.personal.financez.core.utils.MovementPeriodFilter
import com.personal.financez.core.utils.MovementPeriodUtils
import com.personal.financez.ui.components.FinanceZDatePickerDialog
import com.personal.financez.ui.components.FinanceZIcons
import com.personal.financez.ui.components.FormErrorMessage
import com.personal.financez.ui.components.FormRowDivider
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToInt

private enum class FilterDraftOption {
    TODAY,
    LAST_7_DAYS,
    THIS_MONTH,
    PREVIOUS_MONTH,
    SPECIFIC_DATE,
    CUSTOM_RANGE,
    OTHER_MONTH
}

private enum class RangePickerTarget {
    START,
    END
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovementFilterSheet(
    currentFilter: MovementPeriodFilter,
    today: LocalDate,
    onApplyFilter: (MovementPeriodFilter) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val shapes = MaterialTheme.shapes
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val shakeOffset = remember { Animatable(0f) }

    val currentYearMonth = remember(today) { YearMonth.from(today) }
    val previousYearMonth = remember(currentYearMonth) { currentYearMonth.minusMonths(1) }

    val initialOption = remember(currentFilter, currentYearMonth, previousYearMonth) {
        when (currentFilter) {
            MovementPeriodFilter.Today -> FilterDraftOption.TODAY
            MovementPeriodFilter.Last7Days -> FilterDraftOption.LAST_7_DAYS
            is MovementPeriodFilter.Month -> when (currentFilter.yearMonth) {
                currentYearMonth -> FilterDraftOption.THIS_MONTH
                previousYearMonth -> FilterDraftOption.PREVIOUS_MONTH
                else -> FilterDraftOption.OTHER_MONTH
            }
            is MovementPeriodFilter.SpecificDate -> FilterDraftOption.SPECIFIC_DATE
            is MovementPeriodFilter.CustomRange -> FilterDraftOption.CUSTOM_RANGE
        }
    }

    var selectedOption by rememberSaveable { mutableStateOf(initialOption) }
    var showSpecificDatePicker by rememberSaveable { mutableStateOf(false) }
    var activeRangePicker by rememberSaveable { mutableStateOf<RangePickerTarget?>(null) }

    val initialRange = currentFilter as? MovementPeriodFilter.CustomRange
    var rangeStartEpochDay by rememberSaveable { mutableStateOf(initialRange?.startDate?.toEpochDay()) }
    var rangeEndEpochDay by rememberSaveable { mutableStateOf(initialRange?.endDate?.toEpochDay()) }
    var rangeError by rememberSaveable { mutableStateOf<String?>(null) }

    val rangeStartDate = remember(rangeStartEpochDay) { rangeStartEpochDay?.let(LocalDate::ofEpochDay) }
    val rangeEndDate = remember(rangeEndEpochDay) { rangeEndEpochDay?.let(LocalDate::ofEpochDay) }

    val isCustomRangeReady = remember(rangeStartDate, rangeEndDate, today) {
        MovementPeriodUtils.validateCustomRange(rangeStartDate, rangeEndDate, today) == null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = shapes.extraLarge,
        containerColor = colors.surface,
        tonalElevation = 0.dp,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 12.dp, bottom = 14.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceContainerHigh)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Filtrar período",
                    style = typography.titleLarge,
                    color = colors.onBackground
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    FilterOptionRow(
                        label = "Este mes",
                        isSelected = selectedOption == FilterDraftOption.THIS_MONTH,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedOption = FilterDraftOption.THIS_MONTH
                            onApplyFilter(MovementPeriodFilter.Month(currentYearMonth))
                            onDismiss()
                        }
                    )

                    FormRowDivider(modifier = Modifier.padding(horizontal = 12.dp))

                    FilterOptionRow(
                        label = "Mes anterior",
                        isSelected = selectedOption == FilterDraftOption.PREVIOUS_MONTH,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedOption = FilterDraftOption.PREVIOUS_MONTH
                            onApplyFilter(MovementPeriodFilter.Month(previousYearMonth))
                            onDismiss()
                        }
                    )

                    FormRowDivider(modifier = Modifier.padding(horizontal = 12.dp))

                    FilterOptionRow(
                        label = "Hoy",
                        isSelected = selectedOption == FilterDraftOption.TODAY,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedOption = FilterDraftOption.TODAY
                            onApplyFilter(MovementPeriodFilter.Today)
                            onDismiss()
                        }
                    )

                    FormRowDivider(modifier = Modifier.padding(horizontal = 12.dp))

                    FilterOptionRow(
                        label = "Últimos 7 días",
                        isSelected = selectedOption == FilterDraftOption.LAST_7_DAYS,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedOption = FilterDraftOption.LAST_7_DAYS
                            onApplyFilter(MovementPeriodFilter.Last7Days)
                            onDismiss()
                        }
                    )

                    FormRowDivider(modifier = Modifier.padding(horizontal = 12.dp))

                    val specificDateLabel = (currentFilter as? MovementPeriodFilter.SpecificDate)?.let {
                        MovementPeriodUtils.formatShortDate(it.date, includeYear = true)
                    }
                    FilterOptionRow(
                        label = "Fecha específica",
                        valueLabel = specificDateLabel,
                        isSelected = selectedOption == FilterDraftOption.SPECIFIC_DATE,
                        showChevron = true,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedOption = FilterDraftOption.SPECIFIC_DATE
                            showSpecificDatePicker = true
                        }
                    )

                    FormRowDivider(modifier = Modifier.padding(horizontal = 12.dp))

                    FilterOptionRow(
                        label = "Rango personalizado",
                        isSelected = selectedOption == FilterDraftOption.CUSTOM_RANGE,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedOption = FilterDraftOption.CUSTOM_RANGE
                            rangeError = null
                        }
                    )
                }

                AnimatedVisibility(
                    visible = selectedOption == FilterDraftOption.CUSTOM_RANGE,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shapes.large)
                                .background(colors.background)
                                .padding(horizontal = 18.dp, vertical = 4.dp)
                        ) {
                            CompactDateSelectorRow(
                                label = "Desde",
                                value = rangeStartDate?.let {
                                    MovementPeriodUtils.formatShortDate(it, includeYear = true)
                                },
                                placeholder = "Seleccionar",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    activeRangePicker = RangePickerTarget.START
                                }
                            )

                            FormRowDivider()

                            CompactDateSelectorRow(
                                label = "Hasta",
                                value = rangeEndDate?.let {
                                    MovementPeriodUtils.formatShortDate(it, includeYear = true)
                                },
                                placeholder = "Seleccionar",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    activeRangePicker = RangePickerTarget.END
                                }
                            )

                            if (rangeError != null) {
                                HorizontalDivider(
                                    thickness = 2.dp,
                                    color = colors.error
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                FormErrorMessage(
                                    message = rangeError!!,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                                .height(56.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isCustomRangeReady) colors.primary else colors.surfaceContainerHigh
                                )
                                .clickable {
                                    val error = MovementPeriodUtils.validateCustomRange(
                                        startDate = rangeStartDate,
                                        endDate = rangeEndDate,
                                        today = today
                                    )
                                    if (error != null) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        rangeError = error
                                        coroutineScope.launch {
                                            shakeOffset.snapTo(0f)
                                            listOf(-14f, 14f, -10f, 10f, -5f, 0f).forEach { target ->
                                                shakeOffset.animateTo(
                                                    target,
                                                    animationSpec = tween(durationMillis = 36)
                                                )
                                            }
                                        }
                                    } else {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onApplyFilter(
                                            MovementPeriodFilter.CustomRange(
                                                startDate = rangeStartDate!!,
                                                endDate = rangeEndDate!!
                                            )
                                        )
                                        onDismiss()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Aplicar rango",
                                style = typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isCustomRangeReady) colors.onPrimary else colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSpecificDatePicker) {
        val initialDate = (currentFilter as? MovementPeriodFilter.SpecificDate)?.date ?: today
        FinanceZDatePickerDialog(
            initialDate = initialDate,
            today = today,
            title = "Fecha específica",
            onDateSelected = { selected ->
                onApplyFilter(MovementPeriodFilter.SpecificDate(selected))
                showSpecificDatePicker = false
                onDismiss()
            },
            onDismiss = {
                showSpecificDatePicker = false
                selectedOption = initialOption
            }
        )
    }

    activeRangePicker?.let { target ->
        val initialDate = when (target) {
            RangePickerTarget.START -> rangeStartDate ?: today
            RangePickerTarget.END -> rangeEndDate ?: rangeStartDate ?: today
        }
        val dialogTitle = when (target) {
            RangePickerTarget.START -> "Fecha inicial"
            RangePickerTarget.END -> "Fecha final"
        }
        FinanceZDatePickerDialog(
            initialDate = initialDate,
            today = today,
            title = dialogTitle,
            onDateSelected = { selected ->
                when (target) {
                    RangePickerTarget.START -> rangeStartEpochDay = selected.toEpochDay()
                    RangePickerTarget.END -> rangeEndEpochDay = selected.toEpochDay()
                }
                rangeError = null
                activeRangePicker = null
            },
            onDismiss = { activeRangePicker = null }
        )
    }
}

@Composable
private fun FilterOptionRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    valueLabel: String? = null,
    showChevron: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(if (isSelected) colors.surfaceContainerHigh else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = typography.titleMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (isSelected) colors.primary else colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!valueLabel.isNullOrBlank()) {
                Text(
                    text = valueLabel,
                    style = typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            if (isSelected) {
                Icon(
                    imageVector = FinanceZIcons.Check,
                    contentDescription = "Seleccionado",
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp)
                )
            } else if (showChevron) {
                Icon(
                    imageVector = FinanceZIcons.ChevronRight,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactDateSelectorRow(
    label: String,
    value: String?,
    placeholder: String,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = typography.titleSmall,
            color = colors.onSurfaceVariant
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = value ?: placeholder,
                style = typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = if (value != null) {
                    colors.onSurface
                } else {
                    colors.onSurfaceVariant.copy(alpha = 0.52f)
                },
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = FinanceZIcons.ChevronRight,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
