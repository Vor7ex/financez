package com.personal.financez.ui.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.personal.financez.ui.components.PillSelector
import com.personal.financez.ui.dashboard.DashboardTab

/**
 * Cabecera superior escalable del Dashboard:
 * selector segmentado sincronizado con el pager (preparado para 2, 3 o 4 secciones)
 * y acceso de configuración a la derecha.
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

    val overrideBias by remember(pagerState, tabs) {
        derivedStateOf {
            if (pagerState != null && tabs.size > 1) {
                val rawProgress = (pagerState.currentPage + pagerState.currentPageOffsetFraction) /
                    (tabs.size - 1).toFloat()
                (rawProgress * 2f - 1f).coerceIn(-1f, 1f)
            } else {
                null
            }
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PillSelector(
            items = tabs,
            selectedIndex = selectedIndex,
            onSelect = onTabSelected,
            labelProvider = { tab ->
                when (tab) {
                    DashboardTab.PATRIMONIO -> "Patrimonio"
                    DashboardTab.MOVIMIENTOS -> "Movimientos"
                    DashboardTab.CUENTAS -> "Cuentas"
                }
            },
            overrideHorizontalBias = overrideBias,
            height = 46.dp,
            modifier = Modifier.weight(1f)
        )

        SettingsGearButton(
            onClick = onSettingsClick,
            enabled = settingsEnabled
        )
    }
}
