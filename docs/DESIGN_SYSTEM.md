# Sistema de Diseño — FinanceZ

Este documento es la referencia operativa de la interfaz de FinanceZ para el desarrollador y futuros agentes. Los valores concretos de color, tipografía y radios viven **exclusivamente en código** bajo `app/src/main/kotlin/com/personal/financez/ui/theme/` (única fuente de verdad; no duplicar valores aquí).

---

## 1. Tokens y Fuente de Verdad (`ui/theme/`)

| Archivo | Rol en `MaterialTheme` | Regla de uso |
| --- | --- | --- |
| `Color.kt` + `Theme.kt` | `MaterialTheme.colorScheme` | Escalera tonal oscura (`background` → `surface` → `surfaceContainerHigh`), acento verde hoja vibrante (`primary`, ingresos y acciones primarias), verde bosque secundario (`secondaryContainer`), ámbar/coral sutil (`tertiary`, dirección de gastos) y error coral (`error`, exclusivo para validaciones y fallos). Prohibido usar `Color(0x...)` fuera de `Color.kt`. |
| `Type.kt` | `MaterialTheme.typography` | Familia **Creato Display** en exactamente **3 pesos** (`Normal`, `Medium`, `Bold`; archivos `creato_display_{regular,medium,bold}.otf`). Mínimo `14.sp` Medium para textos pequeños y errores; `16.sp` consistente entre etiquetas, inputs y opciones de selector. Toda cifra monetaria o porcentaje usa `fontFeatureSettings = "tnum"`. |
| `Shape.kt` | `MaterialTheme.shapes` | `small` (elementos compactos), `medium` (filas de cuentas, ítems de listas, opciones de menú y sheets), `large` (tarjetas hero, tarjetas de estado vacío y paneles de formulario), `extraLarge` (esquinas superiores de `ModalBottomSheet`) y `CircleShape` (cápsulas, botones primarios, botón `+` y barras porcentuales). Prohibido declarar `RoundedCornerShape(...)` sueltos en pantallas nuevas. |

---

## 2. Principios Visuales y Antipatrones Prohibidos

1. **Profundidad tonal sin bordes `1.dp`:** Las tarjetas y filas se separan del fondo mediante `surface` y `surfaceContainerHigh`, sin contornos `1.dp` en reposo.
2. **Cero badges/pills de colores para metadatos:** El tipo de cuenta (`Bancaria`, `Efectivo`), la divisa (`COP`) o porcentajes se expresan mediante tipografía limpia y posición, nunca en etiquetas cápsula coloreadas.
3. **Cero separadores ASCII en layouts:** Prohibido concatenar textos con `·`, `-` o `•` (ej. `"Bancaria · COP"`). Usar `Row`, `Column` y `Arrangement.spacedBy(...)` nativos de Compose. Las banderas emoji de divisas en onboarding/catálogo son la única excepción permitida.
4. **Cero copy de reglas de negocio en la UI:** No mostrar aclaraciones internas como `"(opcional)"`, `"déjalo en 0"` o textos técnicos innecesarios.
5. **Saldos negativos en tinta neutra:** Un saldo negativo (`-$ 110.000`) se renderiza en `colors.onSurface` / `colors.onBackground`, nunca en rojo de alarma.
6. **Visualización de datos limpia:** Las barras porcentuales se dibujan directamente por proporción sin pista contenedora de fondo, acompañadas por filas ordenadas con indicador circular, nombre, porcentaje y monto alineado a la derecha.
7. **Estabilidad de Onboarding:** Las pantallas bajo `ui/onboarding/` mantienen su diseño y componentes (`BottomConfirmationBar`, `SelectedCurrencyCard`, `CurrencyItem`, `CurrencyCatalogSheet`) sin alteraciones salvo solicitud explícita.

---

## 3. Catálogo de Bloques Reutilizables (`ui/components/`)

### Formularios (`FormComponents.kt`)
Toda pantalla de creación o edición se construye con estos bloques:

- **`AmountInputStage`:** Captura monetaria principal alineada a la izquierda sobre `colors.background`, con etiqueta + código ISO en texto plano, `ThousandSeparatorVisualTransformation` y soporte opcional de `accentColor` y `directionPrefix` (`+` en `primary` para ingresos, `-` en `tertiary` para gastos, neutro sin prefijo en cuentas).
- **`FormSectionCard` + `FormRowDivider`:** Panel unificado (`MaterialTheme.shapes.large`, `colors.surface`) que agrupa las propiedades del formulario separadas por divisores sutiles (`6%` alpha).
- **`FormTextInputRow`:** Fila de texto de una línea con altura mínima uniforme (`60.dp`), etiqueta a la izquierda e input alineado a la derecha.
- **`FormValueRow`:** Fila interactiva de selección (`60.dp`) con `supportingContent` composable (sin ASCII) y chevron derecho (`FinanceZIcons.ChevronRight`).
- **`FormMultilineInputRow`:** Bloque apilado espacioso (`minLines = 3`, `maxLines = 6`) para campos libres como `Nota`.
- **`FormErrorMessage`:** Fila de error estándar con `FinanceZIcons.WarningTriangle` + texto en `colors.error`. Todo campo con error dibuja además un subrayado `HorizontalDivider(thickness = 2.dp, color = colors.error)` debajo del input.
- **`AccountSelectorField`, `AccountSelectorSheet` y `MovementDateField`:** Selectores compartidos de cuenta (nombre, tipo, código ISO y saldo actual en tinta neutra) y fecha de movimiento (sin fechas futuras).
- **`FormPrimaryActionBar`:** Botón pill de confirmación (`CircleShape`, `56.dp`) sin divisor superior. Siempre captura toques (excepto durante `isSubmitting`): si es válido ejecuta con háptica; si está incompleto dispara háptica de alerta, sacudida horizontal breve y fuerza validación para revelar los errores en los campos faltantes.

### Controles e Íconos Compartidos
- **`FinanceZIcons.kt`:** Fuente central de íconos vectoriales `ImageVector` (`24x24`, trazo geométrico redondeado): `Wallet`, `Income` (`↙`), `Expense` (`↗`), `Plus`, `ChevronLeft`, `ChevronRight`, `WarningTriangle`, `Check`. Todo nuevo ícono de la app debe añadirse aquí.
- **`PillSelector.kt`:** Selector segmentado deslizante (`CircleShape`) con soporte de `trackColor`, `height`, sincronización con `PagerState` y respuesta háptica (`HapticFeedbackType.TextHandleMove`).
- **`TopBar.kt`:** Barra superior minimalista con `FinanceZIcons.ChevronLeft` y título en `titleLarge`.

---

## 4. Arquitectura de Navegación del Dashboard (`ui/dashboard/components/`)

- **Cabecera escalable (`DashboardTopBar`):** Selector segmentado superior basado en `DashboardTab.entries` sincronizado con `HorizontalPager`, diseñado para crecer a 2, 3 o 4 secciones (ej. `Patrimonio`, `Cuentas`, `Movimientos`) sin competir por espacio con las acciones rápidas.
- **Acción rápida central (`DashboardQuickActionMenu`):** Botón circular `+` protagonista (`64.dp`) centrado en la parte inferior con respuesta háptica. Al abrirse despliega tarjetas táctiles (`MaterialTheme.shapes.medium`) con ícono en contenedor circular tintado (`primary` para `Registrar ingreso` arriba con `↙`, `tertiary` para `Registrar gasto` abajo más cerca del pulgar con `↗`), título bold y chevron derecho.

---

## 5. Checklist Rápido para Nuevas Pantallas
Antes de dar por terminada cualquier pantalla nueva o rediseño:
1. ¿Todos los colores salen de `MaterialTheme.colorScheme`, textos de `MaterialTheme.typography` y radios de `MaterialTheme.shapes` / `CircleShape`?
2. ¿Se evitaron badges de colores, bordes `1.dp` en reposo, separadores ASCII (`·`) y copy de reglas de negocio?
3. ¿Los formularios reutilizan `FormComponents.kt`, muestran errores con subrayado + triángulo `!`, incluyen háptica y dan feedback al tocar el botón primario incompleto?
4. ¿Todos los íconos nuevos viven en `FinanceZIcons.kt`?
5. ¿Pasa `.\gradlew.bat testDebugUnitTest assembleDebug` en verde?
