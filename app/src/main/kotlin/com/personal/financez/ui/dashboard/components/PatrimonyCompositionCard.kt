package com.personal.financez.ui.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
 * Tarjeta plana de composición patrimonial: contrasta Bancaria frente a Efectivo
 * con una barra apilada 100% y dos columnas de totales y porcentajes.
 */
@Composable
fun PatrimonyCompositionCard(
    summary: PatrimonySummary,
    baseCurrency: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val bankColor = colors.primary
    val cashColor = colors.onSurfaceVariant.copy(alpha = 0.55f)
    val hasBalance = summary.hasPositiveComposition

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CompositionStackedBar(
            hasBalance = hasBalance,
            bankBalance = summary.bankBalance,
            cashBalance = summary.cashBalance,
            bankSharePercent = summary.bankSharePercent,
            cashSharePercent = summary.cashSharePercent,
            bankColor = bankColor,
            cashColor = cashColor,
            emptyTrackColor = colors.secondary
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            CompositionColumn(
                label = "Bancaria",
                dotColor = bankColor,
                amountText = summary.bankBalance.formatMoney(baseCurrency),
                shareText = summary.bankSharePercent.formatSharePercent(),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 14.dp)
            )

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(colors.outline.copy(alpha = 0.55f))
            )

            CompositionColumn(
                label = "Efectivo",
                dotColor = cashColor,
                amountText = summary.cashBalance.formatMoney(baseCurrency),
                shareText = summary.cashSharePercent.formatSharePercent(),
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            )
        }
    }
}

@Composable
private fun CompositionStackedBar(
    hasBalance: Boolean,
    bankBalance: BigInteger,
    cashBalance: BigInteger,
    bankSharePercent: Double,
    cashSharePercent: Double,
    bankColor: Color,
    cashColor: Color,
    emptyTrackColor: Color
) {
    val barShape = RoundedCornerShape(4.dp)
    val hasBank = bankBalance > BigInteger.ZERO
    val hasCash = cashBalance > BigInteger.ZERO
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!hasBalance) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .clip(barShape)
                    .background(emptyTrackColor)
            )
        } else if (hasBank && hasCash) {
            val bankWeight = (bankSharePercent.toFloat() / 100f)
                .takeIf { it.isFinite() }
                ?.coerceIn(0.02f, 1f)
                ?: 0.02f
            val cashWeight = (cashSharePercent.toFloat() / 100f)
                .takeIf { it.isFinite() }
                ?.coerceIn(0.02f, 1f)
                ?: 0.02f
            Box(
                modifier = Modifier
                    .weight(bankWeight)
                    .fillMaxHeight()
                    .clip(barShape)
                    .background(bankColor)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Box(
                modifier = Modifier
                    .weight(cashWeight)
                    .fillMaxHeight()
                    .clip(barShape)
                    .background(cashColor)
            )
        } else {
            val singleColor = if (hasBank) bankColor else cashColor
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .clip(barShape)
                    .background(singleColor)
            )
        }
    }
}

@Composable
private fun CompositionColumn(
    label: String,
    dotColor: Color,
    amountText: String,
    shareText: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = typography.labelSmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
        }

        Text(
            text = amountText,
            style = typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = shareText,
            style = typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = colors.onSurfaceVariant,
            maxLines = 1,
            softWrap = false
        )
    }
}
