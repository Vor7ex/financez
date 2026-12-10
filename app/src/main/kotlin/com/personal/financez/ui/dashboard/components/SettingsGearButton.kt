package com.personal.financez.ui.dashboard.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Ícono de engranaje para acceder a la configuración de la app.
 * Utiliza IconButton estándar de Material 3 con su animación de ripple interactiva por defecto.
 */
@Composable
fun SettingsGearButton(
    onClick: () -> Unit,
    enabled: Boolean = false,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(44.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = "Configuración de la aplicación",
            tint = if (enabled) {
                MaterialTheme.colorScheme.onBackground
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
            },
            modifier = Modifier.size(24.dp)
        )
    }
}
