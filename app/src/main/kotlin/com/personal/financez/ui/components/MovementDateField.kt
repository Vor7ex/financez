package com.personal.financez.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.personal.financez.core.utils.MovementDateUtils
import com.personal.financez.core.utils.MovementDateUtils.toUtcMidnightMillis
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovementDateField(
    selectedDate: LocalDate,
    today: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    FormValueRow(
        label = "Fecha",
        value = MovementDateUtils.formatMovementDateLabel(selectedDate, today),
        onClick = { showDatePicker = true },
        modifier = modifier
    )

    if (showDatePicker) {
        FinanceZDatePickerDialog(
            initialDate = selectedDate,
            today = today,
            title = "Seleccionar fecha",
            onDateSelected = { pickedDate ->
                onDateSelected(pickedDate)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
}

/**
 * Diálogo de calendario unificado de FinanceZ:
 * - Bordes redondeados uniformes en las 4 esquinas (`MaterialTheme.shapes.large`)
 * - Respiro superior generoso para el título y encabezado en Creato Display
 * - Bloqueo de fechas posteriores a `today`
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceZDatePickerDialog(
    initialDate: LocalDate,
    today: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
    title: String = "Seleccionar fecha"
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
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

    val pickerColors = DatePickerDefaults.colors(
        containerColor = colors.surface,
        titleContentColor = colors.onSurfaceVariant,
        headlineContentColor = colors.onSurface,
        weekdayContentColor = colors.onSurfaceVariant,
        subheadContentColor = colors.onSurfaceVariant,
        navigationContentColor = colors.onSurface,
        yearContentColor = colors.onSurface,
        disabledYearContentColor = colors.onSurfaceVariant.copy(alpha = 0.28f),
        currentYearContentColor = colors.primary,
        selectedYearContentColor = colors.onPrimary,
        selectedYearContainerColor = colors.primary,
        dayContentColor = colors.onSurface,
        disabledDayContentColor = colors.onSurfaceVariant.copy(alpha = 0.28f),
        selectedDayContentColor = colors.onPrimary,
        selectedDayContainerColor = colors.primary,
        todayContentColor = colors.primary,
        todayDateBorderColor = colors.primary,
        dividerColor = colors.onSurface.copy(alpha = 0.08f)
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        tonalElevation = 0.dp,
        colors = pickerColors,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDateSelected(MovementDateUtils.utcMillisToLocalDate(millis))
                    }
                },
                enabled = datePickerState.selectedDateMillis != null
            ) {
                Text(
                    text = "Aceptar",
                    style = typography.labelMedium,
                    color = if (datePickerState.selectedDateMillis != null) {
                        colors.primary
                    } else {
                        colors.onSurfaceVariant.copy(alpha = 0.4f)
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancelar",
                    style = typography.labelMedium,
                    color = colors.onSurfaceVariant
                )
            }
        }
    ) {
        val selectedDate = datePickerState.selectedDateMillis?.let {
            MovementDateUtils.utcMillisToLocalDate(it)
        }

        DatePicker(
            state = datePickerState,
            modifier = Modifier.verticalScroll(rememberScrollState()),
            colors = pickerColors,
            showModeToggle = false,
            title = {
                Text(
                    text = title,
                    style = typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 6.dp)
                )
            },
            headline = {
                Text(
                    text = selectedDate?.let {
                        MovementDateUtils.formatMovementDateLabel(it, today)
                    } ?: "Elige una fecha",
                    style = typography.headlineSmall,
                    color = colors.onSurface,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 14.dp)
                )
            }
        )
    }
}
