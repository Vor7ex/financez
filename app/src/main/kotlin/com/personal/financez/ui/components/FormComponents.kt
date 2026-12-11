package com.personal.financez.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Mensaje de validación con ícono de advertencia triangular y texto legible.
 */
@Composable
fun FormErrorMessage(
    message: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = FinanceZIcons.WarningTriangle,
            contentDescription = null,
            tint = colors.error,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = message,
            style = typography.bodySmall,
            color = colors.error
        )
    }
}

/**
 * Cabecera de captura monetaria directa sobre el fondo principal.
 * Formatea miles mediante VisualTransformation sin modificar el texto crudo.
 */
@Composable
fun AmountInputStage(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    currencyCode: String,
    currencySymbol: String = "$",
    errorMessage: String? = null,
    onFocusLost: () -> Unit = {},
    modifier: Modifier = Modifier,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    accentColor: Color? = null,
    directionPrefix: String? = null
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

    val primaryInk = accentColor ?: colors.onBackground
    val secondaryInk = accentColor?.let {
        if (value.isEmpty() && !isFocused) it.copy(alpha = 0.45f) else it
    } ?: if (value.isEmpty() && !isFocused) {
        colors.onSurfaceVariant.copy(alpha = 0.55f)
    } else {
        colors.onSurfaceVariant
    }
    val placeholderInk = accentColor?.copy(alpha = 0.45f) ?: colors.onSurfaceVariant.copy(alpha = 0.4f)
    val cursorInk = accentColor ?: colors.primary

    val amountTextStyle = typography.displayMedium.copy(
        fontFeatureSettings = "tnum",
        color = primaryInk
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                focusRequester.requestFocus()
            }
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = typography.titleSmall,
                color = colors.onSurfaceVariant
            )
            Text(
                text = currencyCode,
                style = typography.labelMedium,
                color = colors.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!directionPrefix.isNullOrBlank()) {
                Text(
                    text = directionPrefix,
                    style = typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = secondaryInk
                )
                Spacer(modifier = Modifier.width(4.dp))
            }

            if (currencySymbol.isNotBlank()) {
                Text(
                    text = currencySymbol,
                    style = typography.headlineSmall.copy(fontWeight = FontWeight.Normal),
                    color = secondaryInk
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = "0",
                        style = amountTextStyle.copy(
                            color = placeholderInk
                        ),
                        maxLines = 1
                    )
                }

                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    textStyle = amountTextStyle,
                    singleLine = true,
                    cursorBrush = SolidColor(cursorInk),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    keyboardActions = keyboardActions,
                    interactionSource = interactionSource,
                    visualTransformation = visualTransformation
                )
            }
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(
                thickness = 2.dp,
                color = colors.error
            )
            Spacer(modifier = Modifier.height(8.dp))
            FormErrorMessage(message = errorMessage)
        }
    }
}

/**
 * Contenedor agrupado para filas de propiedades en formularios.
 */
@Composable
fun FormSectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 20.dp, vertical = 6.dp),
        content = content
    )
}

/**
 * Separador sutil entre filas dentro de un FormSectionCard.
 */
@Composable
fun FormRowDivider(
    modifier: Modifier = Modifier
) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
    )
}

/**
 * Fila interactiva de selección (Etiqueta | Valor + Chevron) con soporte de error subrayado.
 */
@Composable
fun FormValueRow(
    label: String,
    value: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Seleccionar",
    supportingContent: (@Composable () -> Unit)? = null,
    errorMessage: String? = null
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 60.dp)
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = typography.titleSmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(end = 16.dp)
            )

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f, fill = false),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = value ?: placeholder,
                        style = typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = if (value != null) {
                            colors.onSurface
                        } else {
                            colors.onSurfaceVariant.copy(alpha = 0.52f)
                        },
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    supportingContent?.invoke()
                }

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    imageVector = FinanceZIcons.ChevronRight,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(
                thickness = 2.dp,
                color = colors.error
            )
            Spacer(modifier = Modifier.height(6.dp))
            FormErrorMessage(message = errorMessage)
        }
    }
}

/**
 * Fila de entrada de texto en una línea con altura y espaciado consistentes.
 */
@Composable
fun FormTextInputRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onFocusLost: () -> Unit = {},
    errorMessage: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val interactionSource = remember { MutableInteractionSource() }
    val focusRequester = remember { FocusRequester() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    var hasBeenFocused by remember { mutableStateOf(false) }

    LaunchedEffect(isFocused) {
        if (isFocused) {
            hasBeenFocused = true
        } else if (hasBeenFocused) {
            onFocusLost()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                focusRequester.requestFocus()
            }
            .heightIn(min = 60.dp)
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = typography.titleSmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(end = 16.dp)
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = colors.onSurfaceVariant.copy(alpha = 0.48f),
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    textStyle = typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurface,
                        textAlign = TextAlign.End
                    ),
                    singleLine = true,
                    cursorBrush = SolidColor(colors.primary),
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    interactionSource = interactionSource
                )
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(
                thickness = 2.dp,
                color = colors.error
            )
            Spacer(modifier = Modifier.height(6.dp))
            FormErrorMessage(message = errorMessage)
        }
    }
}

/**
 * Fila de entrada multilínea con espacio amplio para notas libres de varios renglones.
 */
@Composable
fun FormMultilineInputRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onFocusLost: () -> Unit = {},
    errorMessage: String? = null,
    minLines: Int = 3,
    maxLines: Int = 6,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val interactionSource = remember { MutableInteractionSource() }
    val focusRequester = remember { FocusRequester() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    var hasBeenFocused by remember { mutableStateOf(false) }

    LaunchedEffect(isFocused) {
        if (isFocused) {
            hasBeenFocused = true
        } else if (hasBeenFocused) {
            onFocusLost()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                focusRequester.requestFocus()
            }
            .padding(vertical = 14.dp)
    ) {
        Text(
            text = label,
            style = typography.titleSmall,
            color = colors.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 88.dp),
            contentAlignment = Alignment.TopStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = typography.bodyLarge,
                    color = colors.onSurfaceVariant.copy(alpha = 0.48f)
                )
            }

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 88.dp)
                    .focusRequester(focusRequester),
                textStyle = typography.bodyLarge.copy(color = colors.onSurface),
                singleLine = false,
                minLines = minLines,
                maxLines = maxLines,
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                interactionSource = interactionSource
            )
        }

        if (!errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(
                thickness = 2.dp,
                color = colors.error
            )
            Spacer(modifier = Modifier.height(6.dp))
            FormErrorMessage(message = errorMessage)
        }
    }
}

/**
 * Barra inferior de confirmación para formularios.
 * Siempre captura toques (salvo en envío en curso) para ofrecer háptica y revelar errores cuando faltan campos.
 */
@Composable
fun FormPrimaryActionBar(
    buttonText: String,
    onConfirm: () -> Unit,
    isValid: Boolean,
    modifier: Modifier = Modifier,
    isSubmitting: Boolean = false,
    errorMessage: String? = null,
    onInvalidTap: (() -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val shakeOffset = remember { Animatable(0f) }

    val isActionable = isValid && !isSubmitting

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        if (!errorMessage.isNullOrBlank()) {
            FormErrorMessage(
                message = errorMessage,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                .height(56.dp)
                .clip(CircleShape)
                .background(if (isActionable) colors.primary else colors.surfaceContainerHigh)
                .clickable(enabled = !isSubmitting) {
                    if (isValid) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onConfirm()
                    } else {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onInvalidTap?.invoke()
                        onConfirm()
                        coroutineScope.launch {
                            shakeOffset.snapTo(0f)
                            val amplitudes = listOf(-14f, 14f, -10f, 10f, -5f, 0f)
                            amplitudes.forEach { target ->
                                shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 36))
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = buttonText,
                style = typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isActionable) colors.onPrimary else colors.onSurfaceVariant
            )
        }
    }
}
