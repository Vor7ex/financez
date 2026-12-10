package com.personal.financez.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Selector segmentado reutilizable con cápsula deslizante y respuesta háptica.
 */
@Composable
fun <T> PillSelector(
    items: List<T>,
    selectedIndex: Int,
    onSelect: (T) -> Unit,
    labelProvider: (T) -> String,
    modifier: Modifier = Modifier,
    overrideHorizontalBias: Float? = null,
    trackColor: Color = MaterialTheme.colorScheme.surface,
    height: Dp = 44.dp
) {
    if (items.isEmpty()) return

    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(trackColor)
            .padding(4.dp)
    ) {
        val targetBias = if (items.size > 1) {
            val fraction = selectedIndex.toFloat() / (items.size - 1).toFloat()
            fraction * 2f - 1f
        } else 0f

        val animatedBias by animateFloatAsState(
            targetValue = overrideHorizontalBias ?: targetBias,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "pill_selector_bias_anim"
        )

        val itemWidthFraction = 1f / items.size.toFloat()

        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(itemWidthFraction)
                .align(BiasAlignment(horizontalBias = animatedBias, verticalBias = 0f))
                .clip(CircleShape)
                .background(colors.secondary)
        )

        Row(
            modifier = Modifier.fillMaxSize()
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex
                val animatedTextColor by animateColorAsState(
                    targetValue = if (isSelected) colors.onSecondary else colors.onSurfaceVariant,
                    label = "pill_text_color_anim"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (!isSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onSelect(item)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelProvider(item),
                        style = typography.titleSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = animatedTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
