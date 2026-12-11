package com.personal.financez.ui.dashboard.components

import android.content.res.Configuration
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.personal.financez.core.utils.MovementDateUtils
import com.personal.financez.core.utils.MovementListItem
import com.personal.financez.core.utils.formatMoney
import com.personal.financez.data.local.AccountMovementType
import com.personal.financez.ui.components.FinanceZIcons
import com.personal.financez.ui.components.FormRowDivider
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
    val shapes = MaterialTheme.shapes
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val isIncome = movement.type == AccountMovementType.INGRESO
    val directionColor = if (isIncome) colors.primary else colors.tertiary
    val directionIcon = if (isIncome) FinanceZIcons.Income else FinanceZIcons.Expense
    val typeLabel = if (isIncome) "Ingreso" else "Gasto"
    val signedPrefix = if (isIncome) "+" else "-"
    val formattedAmount = "$signedPrefix${movement.amountCents.formatMoney(currencyCode = movement.currencyCode)}"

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
                if (isLandscape) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(0.42f)) {
                            MovementDetailHeader(
                                directionColor = directionColor,
                                directionIcon = directionIcon,
                                typeLabel = typeLabel,
                                currencyCode = movement.currencyCode
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = formattedAmount,
                                style = typography.headlineLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = directionColor
                            )
                        }

                        MovementDetailPropertiesCard(
                            movement = movement,
                            today = today,
                            modifier = Modifier.weight(0.58f)
                        )
                    }
                } else {
                    MovementDetailHeader(
                        directionColor = directionColor,
                        directionIcon = directionIcon,
                        typeLabel = typeLabel,
                        currencyCode = movement.currencyCode
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = formattedAmount,
                        style = typography.displaySmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = directionColor
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    MovementDetailPropertiesCard(
                        movement = movement,
                        today = today,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun MovementDetailHeader(
    directionColor: androidx.compose.ui.graphics.Color,
    directionIcon: androidx.compose.ui.graphics.vector.ImageVector,
    typeLabel: String,
    currencyCode: String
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
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(directionColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = directionIcon,
                    contentDescription = typeLabel,
                    tint = directionColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = typeLabel,
                style = typography.titleLarge,
                color = colors.onBackground
            )
        }

        Text(
            text = currencyCode,
            style = typography.labelMedium,
            color = colors.onSurfaceVariant
        )
    }
}

@Composable
private fun MovementDetailPropertiesCard(
    movement: MovementListItem,
    today: LocalDate,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shapes = MaterialTheme.shapes

    Column(
        modifier = modifier
            .clip(shapes.large)
            .background(colors.background)
            .padding(horizontal = 18.dp, vertical = 6.dp)
    ) {
        DetailRow(label = "Concepto", value = movement.concept)
        FormRowDivider()
        DetailRow(label = "Cuenta", value = movement.accountName)
        FormRowDivider()
        DetailRow(
            label = "Fecha",
            value = MovementDateUtils.formatMovementDateLabel(movement.localDate, today)
        )
        if (movement.hasNote) {
            FormRowDivider()
            DetailRow(label = "Nota", value = movement.note.orEmpty())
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = typography.bodySmall,
            color = colors.onSurfaceVariant
        )
        Text(
            text = value,
            style = typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = colors.onSurface
        )
    }
}
