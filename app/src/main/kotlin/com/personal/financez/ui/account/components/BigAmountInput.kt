package com.personal.financez.ui.account.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Campo monetario local para la creación de cuenta:
 * Muestra el número en tipografía grande display/headline, centrado,
 * sobre una línea inferior sobria sin rellenos ni bordes pesados.
 * Usa ThousandSeparatorVisualTransformation para separar miles en UI sin alterar el texto crudo.
 */
@Composable
fun BigAmountInput(
    value: String,
    onValueChange: (String) -> Unit,
    currencySymbol: String = "$",
    errorMessage: String? = null,
    modifier: Modifier = Modifier,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val visualTransformation = remember { ThousandSeparatorVisualTransformation() }

    val lineColor by animateColorAsState(
        targetValue = when {
            errorMessage != null -> colors.error
            isFocused -> colors.primary
            else -> colors.outline.copy(alpha = 0.45f)
        },
        label = "line_color_anim"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            textStyle = typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = colors.onBackground,
                textAlign = TextAlign.Center
            ),
            singleLine = true,
            cursorBrush = SolidColor(colors.primary),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            keyboardActions = keyboardActions,
            interactionSource = interactionSource,
            visualTransformation = visualTransformation,
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (value.isEmpty() && !isFocused) {
                        Text(
                            text = "0",
                            style = typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurfaceVariant.copy(alpha = 0.45f),
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                    innerTextField()
                }
            }
        )

        HorizontalDivider(
            color = lineColor,
            thickness = if (isFocused || errorMessage != null) 2.dp else 1.dp,
            modifier = Modifier.fillMaxWidth(0.75f)
        )

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = errorMessage,
                style = typography.bodySmall,
                color = colors.error,
                textAlign = TextAlign.Center
            )
        }
    }
}
