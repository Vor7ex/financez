# Investigación Técnica: Registro de Gasto en una Cuenta

**Feature**: `003-registro-gasto-cuenta`  
**Fecha**: 2026-12-10

## 1. Persistencia atómica en Room sin migración de esquema (`FR-006`, `FR-008`, Principio III)
- **Decisión:** Reutilizar `AccountMovementEntity` (`tableName = "account_movements"`), `AccountMovementType.GASTO`, `AccountMovementDao` y `AccountDao` existentes en `data/local/` manteniendo `FinanceZDatabase` en `version = 1` sin migración. Crear `MovementRepository` y `DefaultMovementRepository` en `data/repository/MovementRepository.kt` recibiendo `accountDao`, `accountMovementDao` y un ejecutor transaccional inyectable `runInTransaction: suspend (suspend () -> Unit) -> Unit = { block -> block() }` que en producción invoca `appContainer.database.withTransaction { block() }` (`androidx.room.withTransaction`). Dentro de la transacción: validar `amountCents > 0L`, leer `accountDao.getById(accountId)`, verificar con `BigInteger` que `balance - amountCents >= Long.MIN_VALUE` (lanzando `BalanceOverflowException` si desborda), insertar `AccountMovementEntity` y actualizar `AccountEntity` con el nuevo saldo.
- **Justificación:** Garantiza atomicidad real en SQLite (si falla cualquier escritura se revierte toda la operación) y permite pruebas unitarias puras en JUnit 4 con DAOs falsos y rollback simulado sin Robolectric ni emulador.
- **Alternativas evaluadas:**
  - Pasar `FinanceZDatabase` directamente al repositorio: descartado porque acopla pruebas unitarias a Room concreto.
  - Ejecutar `insert` y `update` fuera de transacción: descartado por riesgo de descuadre ante fallos parciales.

## 2. Validación pura de monto positivo, concepto y nota (`FR-004`, `FR-005`, `SC-003`)
- **Decisión:** Mantener intacta la firma de `AmountValidators.validateAndParseToCents(...)` (para no afectar Historia #2) y agregar `AmountValidators.validatePositiveAmountToCents(input: String, fieldName: String = "El monto"): AmountValidationResult`, la cual delega el parseo y límite máximo (`Long.MAX_VALUE / 100 - 100`) y rechaza entrada vacía o resultado `<= 0L` con `"$fieldName debe ser mayor a cero"`. Reutilizar `AmountValidators.sanitizeAmountInput(...)` para filtrado en vivo y `TextValidators.notBlank` / `TextValidators.maxLength` para concepto (1..80 caracteres tras `trim()`) y nota opcional (hasta 200 caracteres tras `trim()`, guardando `null` si queda vacía).
- **Justificación:** Cero regresiones en Historia #2, máxima reutilización en `core/validations/` y mensajes claros en español natural.
- **Alternativas evaluadas:**
  - Cambiar el comportamiento por defecto de `validateAndParseToCents` para rechazar `0`: descartado porque rompería cuentas con saldo inicial `$ 0`.

## 3. Manejo determinista de fechas y prevención de desfase horario en `DatePicker` (`FR-005`, Casos Borde)
- **Decisión:** Crear `core/utils/ExpenseDateUtils.kt` (usando `java.time.*`, nativo desde `minSdk 26`) con funciones puras y deterministas: `LocalDate.toUtcMidnightMillis()`, `utcMillisToLocalDate(utcMillis: Long)`, `isValidExpenseDate(selectedDate: LocalDate, today: LocalDate)`, `resolveExpenseTimestamp(selectedDate: LocalDate, today: LocalDate, nowMillis: Long, zoneId: ZoneId)` (usa `nowMillis` si `selectedDate == today` para preservar el orden cronológico intradía, y las `12:00` en `zoneId` si `selectedDate < today` para evitar saltos de día por medianoche/DST) y `formatExpenseDateLabel(selectedDate: LocalDate, today: LocalDate)` con abreviaturas de mes en español fijas (`ene..dic`, independiente del `Locale` de la JVM) mostrando `"Hoy, ..."` / `"Ayer, ..."` / `"d mmm yyyy"`. En UI, usar Material 3 `DatePickerDialog` + `DatePicker` con `rememberDatePickerState(initialSelectedDateMillis = selectedDate.toUtcMidnightMillis(), selectableDates = ...)` bloqueando días posteriores a `today.toUtcMidnightMillis()` y años posteriores a `today.year` (compatible con Compose BOM `2024.10.01`).
- **Justificación:** Evita el error clásico de Android donde `selectedDateMillis` (UTC medianoche) interpretado en zona local UTC-5 (Colombia) retrocede un día; además hace 100% deterministas las pruebas unitarias inyectando relojes en `RegisterExpenseViewModel`.
- **Alternativas evaluadas:**
  - Usar `SimpleDateFormat` con `Locale.getDefault()` y `System.currentTimeMillis()` directo: descartado por inestabilidad en entornos con locale inglés y riesgo de desfase de fecha en UTC-5.

## 4. Promoción de componentes de formulario compartidos a `ui/components/` (`FR-004`, `FR-005`, Principios III y V)
- **Decisión:** Mover `BigAmountInput.kt`, `FormItem.kt` y `ThousandSeparatorVisualTransformation.kt` de `ui/account/components/` a `ui/components/` (actualizando el `package` a `com.personal.financez.ui.components` e imports en `CreateAccountScreen.kt` y `ThousandSeparatorVisualTransformationTest.kt`). Añadir parámetros opcionales con valores por defecto retrocompatibles `minLines: Int = 1` y `maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE` a `ui/components/TextField.kt` para soportar la nota multilínea.
- **Justificación:** Evita duplicar la lógica de cursor/formateo de `BigAmountInput` y `ThousandSeparatorVisualTransformation` entre cuentas y gastos (y futuros ingresos/transferencias), cumpliendo `AGENTS.md` sobre componentes globales compartidos en `ui/components/`.
- **Alternativas evaluadas:**
  - Duplicar `BigAmountInput` en `ui/expense/components/` o importar desde `ui/account/components/`: descartado por duplicación y acoplamiento cruzado entre features.

## 5. Feature modular `ui/expense/` bajo OCP y retorno silencioso (`FR-003`, `FR-007`, `FR-009`, `FR-011`, Principio II)
- **Decisión:** Agregar `NavRoutes.REGISTER_EXPENSE = "register_expense"` y registrar `RegisterExpenseNavGraph()` en `AppNavHost.kt` sin tocar `FinanceZApplication`, `AppContainer` ni `MainActivity`. En `RegisterExpenseViewModel`: observar `accountRepository.observeAccounts()`, preseleccionar automáticamente la cuenta única si `accounts.size == 1`, requerir selección explícita si `accounts.size > 1`, validar cada campo al perder foco (`onBlur`) con limpieza/revalidación en vivo al corregir, deshabilitar `"Registrar gasto"` mientras el formulario sea inválido o `isSubmitting == true`, y emitir `dismissEvent` tras persistencia exitosa para que `RegisterExpenseNavGraph` ejecute `navController.popBackStack()` de forma silenciosa (sin aviso temporal ni deshacer). En `ui/expense/components/`, crear `AccountSelectorField.kt` + `AccountSelectorSheet.kt` (siguiendo el patrón de `ModalBottomSheet` de `CurrencyCatalogSheet`) y `ExpenseDateField.kt`.
- **Justificación:** Aislamiento total de la nueva feature, consistencia visual con Onboarding/Cuentas y preservación de estado ante rotación vía `ViewModel`.
- **Alternativas evaluadas:**
  - Usar un `DropdownMenu` sobre el campo de cuenta: descartado porque con múltiples cuentas, tipo (`BANCARIA`/`EFECTIVO`), saldo e ISO separado, un `ModalBottomSheet` ofrece mucha mejor legibilidad táctil y consistencia con el resto de la app.

## 6. Botón circular flotante `+` extensible en el Panel Principal (`FR-001`, `FR-002`, Principio V)
- **Decisión:** Crear `QuickActionFabMenu.kt` (con modelo extensible `data class QuickActionItem(val label: String, val onClick: () -> Unit)`) en `ui/dashboard/components/` usando `FloatingActionButton` (`CircleShape`), íconos estándar de `material-icons-core` (`Icons.Default.Add`, rotación de 45° al desplegar con `animateFloatAsState`), scrim translúcido para cerrar al tocar fuera, `BackHandler(enabled = expanded)` para cerrar con el botón atrás del sistema y `LaunchedEffect(currentTab)` en `DashboardNavGraph` para cerrarlo al cambiar de pestaña. Renderizar `QuickActionFabMenu` **únicamente cuando `state is DashboardUiState.Success`** (oculto en `Loading` y `Empty`), pasando únicamente `QuickActionItem(label = "Registrar gasto", onClick = onRegisterExpense)` en Historia #3. Incrementar el padding inferior desplazable en `Patrimonio` y `Cuentas` a `96.dp` cuando el botón flotante esté visible.
- **Justificación:** Cumple exactamente la acción atómica y granular aprobada, sin añadir dependencias de íconos extra y dejando lista la extensión trivial para `"Registrar ingreso"` (#4) y `"Transferir"` (#6).
- **Alternativas evaluadas:**
  - Usar `Scaffold.floatingActionButton` sin overlay: descartado porque un `Box` raíz con scrim controla de forma limpia el cierre al tocar fuera sobre el `HorizontalPager` y la barra superior.

## 7. Composición y distribución con saldos negativos en estilo neutro (`FR-010`, `SC-005`)
- **Decisión:** En `DashboardViewModel.buildPatrimonySummary`, mantener `totalBalance`, `bankBalance` y `cashBalance` como sumas netas exactas en `BigInteger` (pudiendo ser negativos), pero calcular:
  - `positiveGroupTotal = bankBalance.coerceAtLeast(ZERO) + cashBalance.coerceAtLeast(ZERO)` para `bankSharePercent` y `cashSharePercent`.
  - `positiveAccountsTotal = suma de saldos > 0L` para `AccountDistributionItem.sharePercent` (asignando `0.0` a cualquier cuenta con `balance <= 0L`).
  - Añadir en `PatrimonySummary` las propiedades explícitas `hasPositiveComposition: Boolean` (`bankBalance > ZERO || cashBalance > ZERO`) y `hasPositiveAccounts: Boolean` (`distribution.any { it.account.balance > 0L }`) para que `PatrimonyCompositionCard` y `AccountDistributionSection` rendericen barras basadas en existencia de saldos positivos incluso cuando `totalBalance <= 0`.
  - Conservar los colores tipográficos neutros (`colors.onBackground`, `colors.onSurface`) en `NetWorthHeroCard`, `AccountCard`, `PatrimonyCompositionCard` y `AccountDistributionSection` (sin usar `colors.error` para saldos negativos).
- **Justificación:** Corrige el caso borde crítico donde una cuenta negativa grande hace negativo el patrimonio total mientras otra cuenta sigue positiva (con `hasPositiveBalance` anterior se ocultarían erróneamente las barras de cuentas positivas, y dividir por `totalBalance` produciría porcentajes mayores a `100%`).
- **Alternativas evaluadas:**
  - Dividir por la suma de valores absolutos: descartado porque presentaría un saldo negativo como porcentaje positivo de participación patrimonial.
