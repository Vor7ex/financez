package com.personal.financez.ui.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.personal.financez.core.utils.formatMoney
import java.math.BigInteger

/**
 * Bloque principal de patrimonio sin caja: muestra el saldo total consolidado
 * directamente sobre el fondo, con la etiqueta ISO separada y el conteo de cuentas.
 */
@Composable
fun NetWorthHeroCard(
    consolidatedNetWorth: BigInteger,
    baseCurrency: String,
    accountCount: Int,
    isEmptyState: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Patrimonio total",
                style = typography.titleMedium,
                color = colors.onSurfaceVariant
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(colors.surface)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = baseCurrency,
                    style = typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.onSurfaceVariant
                )
            }
        }

        Text(
            text = consolidatedNetWorth.formatMoney(baseCurrency),
            style = typography.displaySmall.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = if (isEmptyState) colors.onSurfaceVariant else colors.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        val countLabel = when (accountCount) {
            0 -> "Sin cuentas"
            1 -> "1 cuenta"
            else -> "$accountCount cuentas"
        }
        Text(
            text = countLabel,
            style = typography.bodySmall,
            color = colors.onSurfaceVariant
        )
    }
}
