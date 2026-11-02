package com.personal.financez.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.financez.core.utils.getFlagForCurrency

/**
 * Subcomponente visual que muestra la bandera emoji y el código ISO de una divisa.
 * Puede ser clickable para abrir la selección del catálogo de divisas.
 */
@Composable
fun CurrencyCodeFlag(
    currencyCode: String,
    modifier: Modifier = Modifier,
    flagEmoji: String = getFlagForCurrency(currencyCode),
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    val clickModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .then(clickModifier)
            .background(colors.background)
            .border(
                width = 0.5.dp,
                color = if (isSelected) colors.primary.copy(alpha = 0.4f) else colors.outline.copy(alpha = 0.25f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = flagEmoji,
            fontSize = 18.sp
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = currencyCode,
            style = typography.labelMedium,
            maxLines = 1,
            color = if (isSelected) colors.primary else colors.onSurface
        )
    }
}
