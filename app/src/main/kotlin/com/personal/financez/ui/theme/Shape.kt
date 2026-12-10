package com.personal.financez.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Escala oficial de radios de FinanceZ.
 * Todos los contenedores y superficies consumen MaterialTheme.shapes o CircleShape.
 */
val FinanceZShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
)
