package com.personal.financez.ui.dashboard.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.personal.financez.ui.dashboard.DashboardTab
import kotlin.math.roundToInt

/**
 * Cabecera superior escalable y responsive del Dashboard:
 * - En pantallas angostas se ajusta al ancho disponible con scroll horizontal suave.
 * - En vista horizontal o pantallas anchas abraza exactamente el ancho de sus pestañas
 *   sin dejar espacio muerto vacío dentro de la píldora.
 */
@Composable
fun DashboardTopBar(
    selectedTab: DashboardTab,
    onTabSelected: (DashboardTab) -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    pagerState: PagerState? = null,
    settingsEnabled: Boolean = false
) {
    val tabs = remember { DashboardTab.entries }
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ScrollableDashboardTabRail(
            tabs = tabs,
            selectedIndex = selectedIndex,
            pagerState = pagerState,
            onTabSelected = onTabSelected,
            modifier = Modifier
                .weight(1f, fill = false)
                .padding(end = 10.dp)
        )

        SettingsGearButton(
            onClick = onSettingsClick,
            enabled = settingsEnabled
        )
    }
}

@Composable
private fun ScrollableDashboardTabRail(
    tabs: List<DashboardTab>,
    selectedIndex: Int,
    pagerState: PagerState?,
    onTabSelected: (DashboardTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scrollState = rememberScrollState()

    var viewportWidthPx by remember { mutableIntStateOf(0) }
    val tabBounds = remember { mutableStateMapOf<Int, Pair<Float, Float>>() }

    val pagePosition by remember(pagerState, selectedIndex, tabs.size) {
        derivedStateOf {
            if (pagerState != null && tabs.size > 1) {
                (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                    .coerceIn(0f, (tabs.size - 1).toFloat())
            } else {
                selectedIndex.toFloat()
            }
        }
    }

    LaunchedEffect(selectedIndex, viewportWidthPx, tabBounds[selectedIndex]) {
        val bound = tabBounds[selectedIndex] ?: return@LaunchedEffect
        if (viewportWidthPx <= 0 || scrollState.maxValue == 0) return@LaunchedEffect
        val tabCenter = bound.first + bound.second / 2f
        val targetScroll = (tabCenter - viewportWidthPx / 2f)
            .roundToInt()
            .coerceIn(0, scrollState.maxValue)
        scrollState.animateScrollTo(targetScroll)
    }

    val trackHeight = 46.dp
    val innerHeight = 38.dp

    Box(
        modifier = modifier
            .height(trackHeight)
            .clip(CircleShape)
            .background(colors.surface)
            .padding(4.dp)
            .onSizeChanged { viewportWidthPx = it.width }
    ) {
        Box(
            modifier = Modifier
                .height(innerHeight)
                .clip(CircleShape)
                .horizontalScroll(scrollState)
        ) {
            val leftIndex = pagePosition.toInt().coerceIn(0, tabs.lastIndex)
            val rightIndex = (leftIndex + 1).coerceIn(0, tabs.lastIndex)
            val fraction = (pagePosition - leftIndex).coerceIn(0f, 1f)
            val leftBound = tabBounds[leftIndex]
            val rightBound = tabBounds[rightIndex] ?: leftBound

            if (leftBound != null && rightBound != null) {
                val indicatorX = leftBound.first + (rightBound.first - leftBound.first) * fraction
                val indicatorWidthPx = leftBound.second + (rightBound.second - leftBound.second) * fraction
                val indicatorWidthDp = with(density) { indicatorWidthPx.toDp() }

                Box(
                    modifier = Modifier
                        .offset { IntOffset(indicatorX.roundToInt(), 0) }
                        .width(indicatorWidthDp)
                        .height(innerHeight)
                        .clip(CircleShape)
                        .background(colors.secondary)
                )
            }

            Row(
                modifier = Modifier.height(innerHeight),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                tabs.forEachIndexed { index, tab ->
                    val isSelected = index == selectedIndex
                    val label = when (tab) {
                        DashboardTab.PATRIMONIO -> "Patrimonio"
                        DashboardTab.MOVIMIENTOS -> "Movimientos"
                        DashboardTab.CUENTAS -> "Cuentas"
                    }
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) colors.onSecondary else colors.onSurfaceVariant,
                        label = "dashboard_tab_color_$index"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .onGloballyPositioned { coords ->
                                tabBounds[index] = coords.positionInParent().x to coords.size.width.toFloat()
                            }
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (!isSelected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onTabSelected(tab)
                            }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = typography.titleSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = textColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
