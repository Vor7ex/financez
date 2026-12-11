package com.personal.financez.ui.dashboard.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.personal.financez.core.utils.MovementDateUtils
import com.personal.financez.core.utils.MovementDateUtils.toUtcMidnightMillis
import com.personal.financez.core.utils.MovementPeriodFilter
import com.personal.financez.core.utils.MovementPeriodUtils
import com.personal.financez.ui.components.FinanceZIcons
import com.personal.financez.ui.components.FormErrorMessage
import com.personal.financez.ui.components.FormValueRow
import java.time.LocalDate
import java.time.YearMonth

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
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var showSpecificDatePicker by remember { mutableStateOf(false) }
    var activeRangePicker by remember { mutableStateOf<RangePickerTarget?>(null) }

    val initialRange = currentFilter as? MovementPeriodFilter.CustomRange
    var isCustomRangeExpanded by remember { mutableStateOf(initialRange != null) }
    var rangeStartDate by remember { mutableStateOf(initialRange?.startDate) }
    var rangeEndDate by remember { mutableStateOf(initialRange?.endDate) }
    var rangeError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Filtrar período",
                style = typography.titleMedium,
                color = colors.onSurface,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )

            FilterPresetRow(
                label = "Hoy",
                isSelected = currentFilter is MovementPeriodFilter.Today,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onApplyFilter(MovementPeriodFilter.Today)
                    onDismiss()
                }
            )

            FilterPresetRow(
                label = "Últimos 7 días",
                isSelected = currentFilter is MovementPeriodFilter.Last7Days,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onApplyFilter(MovementPeriodFilter.Last7Days)
                    onDismiss()
                }
            )

            FilterPresetRow(
                label = "Este mes",
                isSelected = currentFilter == MovementPeriodFilter.Month(YearMonth.from(today)),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onApplyFilter(MovementPeriodFilter.Month(YearMonth.from(today)))
                    onDismiss()
                }
            )

            FilterPresetRow(
                label = "Mes anterior",
                isSelected = currentFilter == MovementPeriodFilter.Month(YearMonth.from(today).minusMonths(1)),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onApplyFilter(MovementPeriodFilter.Month(YearMonth.from(today).minusMonths(1)))
                    onDismiss()
                }
            )

            FilterPresetRow(
                label = "Fecha específica",
                isSelected = currentFilter is MovementPeriodFilter.SpecificDate,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    showSpecificDatePicker = true
                }
            )

            FilterPresetRow(
                label = "Rango personalizado",
                isSelected = currentFilter is MovementPeriodFilter.CustomRange || isCustomRangeExpanded,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    isCustomRangeExpanded = !isCustomRangeExpanded
                }
            )

            if (isCustomRangeExpanded) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = colors.surfaceVariant
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FormValueRow(
                            label = "Desde",
                            value = rangeStartDate?.let {
                                MovementPeriodUtils.formatShortDate(it, includeYear = true)
                            } ?: "Seleccionar fecha",
                            onClick = { activeRangePicker = RangePickerTarget.START }
                        )

                        FormValueRow(
                            label = "Hasta",
                            value = rangeEndDate?.let {
                                MovementPeriodUtils.formatShortDate(it, includeYear = true)
                            } ?: "Seleccionar fecha",
                            onClick = { activeRangePicker = RangePickerTarget.END }
                        )

                        if (rangeError != null) {
                            FormErrorMessage(message = rangeError!!)
                        }

                        Button(
                            onClick = {
                                val error = MovementPeriodUtils.validateCustomRange(
                                    startDate = rangeStartDate,
                                    endDate = rangeEndDate,
                                    today = today
                                )
                                if (error != null) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    rangeError = error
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
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary
                            )
                        ) {
                            Text(text = "Aplicar rango", style = typography.labelLarge)
                        }
                    }
                }
            }
        }
    }

    if (showSpecificDatePicker) {
        val initialDate = (currentFilter as? MovementPeriodFilter.SpecificDate)?.date ?: today
        PastOrTodayDatePickerDialog(
            initialDate = initialDate,
            today = today,
            onDateSelected = { selected ->
                onApplyFilter(MovementPeriodFilter.SpecificDate(selected))
                showSpecificDatePicker = false
                onDismiss()
            },
            onDismiss = { showSpecificDatePicker = false }
        )
    }

    activeRangePicker?.let { target ->
        val initialDate = when (target) {
            RangePickerTarget.START -> rangeStartDate ?: today
            RangePickerTarget.END -> rangeEndDate ?: rangeStartDate ?: today
        }
        PastOrTodayDatePickerDialog(
            initialDate = initialDate,
            today = today,
            onDateSelected = { selected ->
                when (target) {
                    RangePickerTarget.START -> rangeStartDate = selected
                    RangePickerTarget.END -> rangeEndDate = selected
                }
                rangeError = null
                activeRangePicker = null
            },
            onDismiss = { activeRangePicker = null }
        )
    }
}

@Composable
private fun FilterPresetRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = if (isSelected) colors.surfaceVariant else colors.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = typography.bodyLarge,
                color = if (isSelected) colors.primary else colors.onSurface
            )

            if (isSelected) {
                Icon(
                    imageVector = FinanceZIcons.Check,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PastOrTodayDatePickerDialog(
    initialDate: LocalDate,
    today: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val maxDateMillis = remember(today) { today.toUtcMidnightMillis() }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate.toUtcMidnightMillis(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis <= maxDateMillis
            }

            override fun isSelectableYear(year: Int): Boolean {
                return year <= today.year
            }
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        colors = DatePickerDefaults.colors(containerColor = colors.surface),
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDateSelected(MovementDateUtils.utcMillisToLocalDate(millis))
                    }
                }
            ) {
                Text("Aceptar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    ) {
        DatePicker(
            state = datePickerState,
            colors = DatePickerDefaults.colors(containerColor = colors.surface)
        )
    }
}
