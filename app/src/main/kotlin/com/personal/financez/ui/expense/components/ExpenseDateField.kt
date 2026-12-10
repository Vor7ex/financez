package com.personal.financez.ui.expense.components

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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.personal.financez.core.utils.ExpenseDateUtils
import com.personal.financez.core.utils.ExpenseDateUtils.toUtcMidnightMillis
import com.personal.financez.ui.components.FormValueRow
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseDateField(
    selectedDate: LocalDate,
    today: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    var showDatePicker by remember { mutableStateOf(false) }

    FormValueRow(
        label = "Fecha",
        value = ExpenseDateUtils.formatExpenseDateLabel(selectedDate, today),
        onClick = { showDatePicker = true },
        modifier = modifier
    )

    if (showDatePicker) {
        val maxDateMillis = remember(today) { today.toUtcMidnightMillis() }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.toUtcMidnightMillis(),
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
            onDismissRequest = { showDatePicker = false },
            colors = DatePickerDefaults.colors(containerColor = colors.surface),
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDateSelected(ExpenseDateUtils.utcMillisToLocalDate(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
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
}
