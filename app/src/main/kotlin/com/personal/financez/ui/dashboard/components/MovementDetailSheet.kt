package com.personal.financez.ui.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.personal.financez.core.utils.MovementDateUtils
import com.personal.financez.core.utils.MovementListItem
import com.personal.financez.core.utils.formatMoney
import com.personal.financez.data.local.AccountMovementType
import com.personal.financez.ui.components.FinanceZIcons
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovementDetailSheet(
    movement: MovementListItem,
    today: LocalDate,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val isIncome = movement.type == AccountMovementType.INGRESO
    val directionColor = if (isIncome) colors.primary else colors.tertiary
    val directionIcon = if (isIncome) FinanceZIcons.Income else FinanceZIcons.Expense
    val typeLabel = if (isIncome) "Ingreso" else "Gasto"
    val signedPrefix = if (isIncome) "+" else "-"
    val formattedAmount = "$signedPrefix${movement.amountCents.formatMoney(currencyCode = movement.currencyCode)}"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = directionColor.copy(alpha = 0.14f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = directionIcon,
                            contentDescription = typeLabel,
                            tint = directionColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column {
                    Text(
                        text = typeLabel,
                        style = typography.labelLarge,
                        color = directionColor
                    )
                    Text(
                        text = movement.currencyCode,
                        style = typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = formattedAmount,
                style = typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = directionColor
            )

            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = colors.surfaceVariant
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    DetailRow(label = "Concepto", value = movement.concept)
                    DetailRow(label = "Cuenta", value = movement.accountName)
                    DetailRow(
                        label = "Fecha",
                        value = MovementDateUtils.formatMovementDateLabel(movement.localDate, today)
                    )
                    if (movement.hasNote) {
                        DetailRow(label = "Nota", value = movement.note.orEmpty())
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = typography.labelSmall,
            color = colors.onSurfaceVariant
        )
        Text(
            text = value,
            style = typography.bodyMedium,
            color = colors.onSurface
        )
    }
}
