package com.personal.financez.ui.account.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.AnnotatedString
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
    onFocusLost: () -> Unit = {},
    modifier: Modifier = Modifier,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val interactionSource = remember { MutableInteractionSource() }
    val focusRequester = remember { FocusRequester() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    var hasBeenFocused by remember { mutableStateOf(false) }
    val visualTransformation = remember { ThousandSeparatorVisualTransformation() }

    LaunchedEffect(isFocused) {
        if (isFocused) {
            hasBeenFocused = true
        } else if (hasBeenFocused) {
            onFocusLost()
        }
    }

    val lineColor by animateColorAsState(
        targetValue = when {
            errorMessage != null -> colors.error
            isFocused -> colors.primary
            else -> colors.outline.copy(alpha = 0.45f)
        },
        label = "line_color_anim"
    )

    val amountTextStyle = typography.headlineMedium.copy(
        fontWeight = FontWeight.Bold,
        color = colors.onBackground,
        textAlign = TextAlign.Start
    )

    val ghostText = remember(value) {
        visualTransformation.filter(AnnotatedString(value.ifEmpty { "0" })).text.text
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    focusRequester.requestFocus()
                }
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (currencySymbol.isNotBlank()) {
                    Text(
                        text = currencySymbol,
                        style = typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (value.isEmpty() && !isFocused) {
                                colors.onSurfaceVariant.copy(alpha = 0.45f)
                            } else {
                                colors.onSurfaceVariant
                            }
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }

                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .width(IntrinsicSize.Min),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = ghostText,
                        style = amountTextStyle,
                        maxLines = 1,
                        modifier = Modifier
                            .alpha(0f)
                            .padding(end = 4.dp)
                    )

                    if (value.isEmpty() && !isFocused) {
                        Text(
                            text = "0",
                            style = amountTextStyle.copy(
                                color = colors.onSurfaceVariant.copy(alpha = 0.45f)
                            ),
                            maxLines = 1
                        )
                    }

                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier
                            .matchParentSize()
                            .focusRequester(focusRequester),
                        textStyle = amountTextStyle,
                        singleLine = true,
                        cursorBrush = SolidColor(colors.primary),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        keyboardActions = keyboardActions,
                        interactionSource = interactionSource,
                        visualTransformation = visualTransformation
                    )
                }
            }
        }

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
