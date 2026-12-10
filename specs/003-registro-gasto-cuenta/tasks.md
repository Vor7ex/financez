# Tareas: Registro de Gasto en una Cuenta

**Entrada**: Documentos de diseño en `specs/003-registro-gasto-cuenta/`  
**Prerrequisitos**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `contracts/expense-registration-contract.md`, `quickstart.md`  
**Pruebas**: Incluidas según el Principio VI de `.specify/memory/constitution.md` (JUnit 4 + Kotlin Coroutines Test).  
**Organización**: Tareas agrupadas por historia de usuario para permitir implementación y validación incremental e independiente.

## Formato: `[ID] [P?] [Story] Descripción`

- **[P]**: Puede ejecutarse en paralelo (archivos distintos, sin dependencias pendientes).
- **[Story]**: Historia de usuario a la que pertenece (`[US1]`, `[US2]`, `[US3]`), únicamente en fases de historias.
- Cada tarea incluye la ruta exacta del archivo afectado.

## Convenciones de Rutas

- Código fuente: `app/src/main/kotlin/com/personal/financez/`
- Pruebas unitarias: `app/src/test/kotlin/com/personal/financez/`

---

## Phase 1: Setup (Infraestructura Base)

**Propósito**: Confirmar línea base limpia antes de modificar código.

- [X] T001 Verificar baseline actual de compilación y pruebas ejecutando `.\gradlew.bat testDebugUnitTest` desde la raíz del repositorio

---

## Phase 2: Foundational (Prerrequisitos Bloqueantes)

**Propósito**: Utilidades puras de validación/fecha, repositorio atómico de movimientos, componentes compartidos de formulario y ruta de navegación requeridos por todas las historias.

**⚠️ CRÍTICO**: Ninguna fase de historia de usuario comienza hasta completar esta fase.

- [X] T002 [P] Implementar `AmountValidators.validatePositiveAmountToCents` conforme a `data-model.md` (`RegisterExpenseUiState.amountInput`, `AccountMovementEntity.amount`) y `contracts/expense-registration-contract.md` en `app/src/main/kotlin/com/personal/financez/core/validations/AmountValidators.kt`
- [X] T003 [P] Crear `ExpenseDateUtils` (`toUtcMidnightMillis`, `utcMillisToLocalDate`, `isValidExpenseDate`, `resolveExpenseTimestamp`, `formatExpenseDateLabel`) conforme a `data-model.md` (`RegisterExpenseUiState.selectedDate`, `AccountMovementEntity.timestamp`) y `contracts/expense-registration-contract.md` en `app/src/main/kotlin/com/personal/financez/core/utils/ExpenseDateUtils.kt`
- [X] T004 [P] Crear `BalanceOverflowException`, `MovementRepository` y `DefaultMovementRepository` con transacción atómica y verificación de desbordamiento conforme a `data-model.md` (`AccountMovementEntity.id`, `AccountMovementEntity.type`, `AccountMovementEntity.amount`, `AccountMovementEntity.originAccountId`, `AccountMovementEntity.timestamp`, `AccountMovementEntity.concept`, `AccountMovementEntity.note`, `AccountMovementEntity.destinationAccountId`, `AccountMovementEntity.yieldBoxId`, `AccountMovementEntity.categoryId`, `AccountMovementEntity.exchangeRate`, `AccountEntity.balance`) y `contracts/expense-registration-contract.md` en `app/src/main/kotlin/com/personal/financez/data/repository/MovementRepository.kt`
- [X] T005 [P] Promover `BigAmountInput.kt`, `FormItem.kt` y `ThousandSeparatorVisualTransformation.kt` desde `app/src/main/kotlin/com/personal/financez/ui/account/components/` a `app/src/main/kotlin/com/personal/financez/ui/components/` (paquete `com.personal.financez.ui.components`), actualizar imports en `app/src/main/kotlin/com/personal/financez/ui/account/CreateAccountScreen.kt`, mover `ThousandSeparatorVisualTransformationTest.kt` a `app/src/test/kotlin/com/personal/financez/ui/components/ThousandSeparatorVisualTransformationTest.kt` (actualizando su paquete) y eliminar las copias previas en `ui/account/components/` y `ui/account/`
- [X] T006 [P] Ampliar `TextField` con los parámetros opcionales retrocompatibles `minLines` y `maxLines` conforme a `contracts/expense-registration-contract.md` en `app/src/main/kotlin/com/personal/financez/ui/components/TextField.kt`
- [X] T007 [P] Añadir la ruta `NavRoutes.REGISTER_EXPENSE` en `app/src/main/kotlin/com/personal/financez/ui/navigation/NavRoutes.kt`

**Checkpoint**: Validaciones puras, utilidades de fecha, repositorio atómico, componentes compartidos y ruta base listos para todas las historias.

---

## Phase 3: Historia de Usuario 1 — Registrar un gasto y descontarlo del saldo de una cuenta (Prioridad: P1) 🎯 MVP

**Objetivo**: Permitir al usuario con al menos una cuenta registrada desplegar el botón circular flotante `+` en el panel principal, abrir el formulario de gasto sin categorías, registrar el gasto de forma atómica (incluso llevando la cuenta a saldo negativo) y regresar de forma silenciosa al panel principal.

**Prueba Independiente**: Con al menos una cuenta registrada, pulsar el botón circular flotante `+`, seleccionar `"Registrar gasto"`, completar monto positivo y concepto (con fecha actual o pasada y nota opcional), guardar y confirmar que el gasto persiste y el saldo de la cuenta se descuenta exactamente con retorno silencioso; además ejecutar en verde `ExpenseDateUtilsTest`, `MovementRepositoryTest` y `RegisterExpenseViewModelTest`.

### Pruebas para Historia de Usuario 1

- [X] T008 [P] [US1] Crear pruebas unitarias para `ExpenseDateUtils` (conversión UTC medianoche sin desfase horario, fechas válidas/futuras, resolución de timestamp para hoy vs. días anteriores y etiquetas `"Hoy, ..."`, `"Ayer, ..."` y mes en español) en `app/src/test/kotlin/com/personal/financez/core/utils/ExpenseDateUtilsTest.kt`
- [X] T009 [P] [US1] Crear pruebas unitarias para `DefaultMovementRepository` (descuento exacto a saldo positivo, cero y negativo, rollback atómico ante fallo parcial, cuenta inexistente, monto `<= 0` y protección `BalanceOverflowException`) en `app/src/test/kotlin/com/personal/financez/data/repository/MovementRepositoryTest.kt`
- [X] T010 [P] [US1] Crear pruebas unitarias para `RegisterExpenseViewModel` cubriendo preselección automática con 1 cuenta, selección explícita con múltiples cuentas, guardado exitoso con fecha de hoy y pasada, descuento a saldo negativo, recorte de concepto/nota (`null` si vacía) y emisión silenciosa de `dismissEvent` en `app/src/test/kotlin/com/personal/financez/ui/expense/RegisterExpenseViewModelTest.kt`

### Implementación para Historia de Usuario 1

- [X] T011 [US1] Implementar `RegisterExpenseUiState` y `RegisterExpenseViewModel` conforme a `data-model.md` (`RegisterExpenseUiState.accounts`, `RegisterExpenseUiState.isLoadingAccounts`, `RegisterExpenseUiState.baseCurrency`, `RegisterExpenseUiState.today`, `RegisterExpenseUiState.selectedAccountId`, `RegisterExpenseUiState.amountInput`, `RegisterExpenseUiState.concept`, `RegisterExpenseUiState.selectedDate`, `RegisterExpenseUiState.note`, `RegisterExpenseUiState.accountTouched`, `RegisterExpenseUiState.amountTouched`, `RegisterExpenseUiState.conceptTouched`, `RegisterExpenseUiState.noteTouched`, `RegisterExpenseUiState.accountError`, `RegisterExpenseUiState.amountError`, `RegisterExpenseUiState.conceptError`, `RegisterExpenseUiState.noteError`, `RegisterExpenseUiState.submitError`, `RegisterExpenseUiState.isSubmitting`, `RegisterExpenseUiState.selectedAccount`, `RegisterExpenseUiState.currency`, `RegisterExpenseUiState.isFormValid`, `RegisterExpenseUiState.canSubmit`) y `contracts/expense-registration-contract.md` en `app/src/main/kotlin/com/personal/financez/ui/expense/RegisterExpenseViewModel.kt`
- [X] T012 [P] [US1] Crear `AccountSelectorField` y `AccountSelectorSheet` mostrando nombre, etiqueta de tipo (`"BANCARIA"` / `"EFECTIVO"`), saldo formateado en estilo neutro e ISO separado conforme a `contracts/expense-registration-contract.md` en `app/src/main/kotlin/com/personal/financez/ui/expense/components/AccountSelectorField.kt` y `app/src/main/kotlin/com/personal/financez/ui/expense/components/AccountSelectorSheet.kt`
- [X] T013 [P] [US1] Crear `ExpenseDateField` con Material 3 `DatePickerDialog` y `SelectableDates` bloqueando días y años futuros conforme a `contracts/expense-registration-contract.md` en `app/src/main/kotlin/com/personal/financez/ui/expense/components/ExpenseDateField.kt`
- [X] T014 [US1] Crear `RegisterExpenseScreen` (campos cuenta de origen, monto con `BigAmountInput` y `CurrencyCodeFlag` no clickable, concepto, fecha y nota opcional multilínea, sin campo de categoría, más `BottomConfirmationBar` fija `"Registrar gasto"` con `.imePadding()`) en `app/src/main/kotlin/com/personal/financez/ui/expense/RegisterExpenseScreen.kt`
- [X] T015 [US1] Crear `RegisterExpenseNavGraph` (instanciando `DefaultMovementRepository` con `appContainer.database.withTransaction` y recolectando `dismissEvent` para retorno silencioso con `popBackStack()`) y registrarlo en `AppNavHost` en `app/src/main/kotlin/com/personal/financez/ui/expense/RegisterExpenseNavGraph.kt` y `app/src/main/kotlin/com/personal/financez/ui/navigation/AppNavHost.kt`
- [X] T016 [US1] Crear `QuickActionFabMenu` conforme a `data-model.md` (`QuickActionItem.label`, `QuickActionItem.onClick`) con botón circular `+` en esquina inferior derecha, scrim translúcido de cierre y `BackHandler`, e integrarlo en `DashboardNavGraph` con únicamente `"Registrar gasto"`, cierre al cambiar de pestaña y padding inferior de `96.dp` en `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/QuickActionFabMenu.kt` y `app/src/main/kotlin/com/personal/financez/ui/dashboard/DashboardNavGraph.kt`

**Checkpoint**: Historia de Usuario 1 funcional y comprobable de forma independiente (MVP).

---

## Phase 4: Historia de Usuario 2 — Reflejar inmediatamente el impacto del gasto y posibles saldos negativos en el panel principal (Prioridad: P1)

**Objetivo**: Asegurar que tras cada gasto el panel principal (`Patrimonio` y `Cuentas`) refleje instantáneamente saldos positivos, cero y negativos con estilo tipográfico neutro, y calcule porcentajes y barras de composición/distribución exclusivamente sobre saldos positivos sin superar nunca `100%`.

**Prueba Independiente**: Registrar gastos que dejen cuentas con saldo positivo, en cero y negativo (incluyendo patrimonio consolidado negativo con alguna cuenta positiva y todas las cuentas negativas), verificando signos neutros sin rojo de alarma y porcentajes exactos en `PatrimonyCompositionCard`, `AccountDistributionSection`, `NetWorthHeroCard`, `AccountCard` y `DashboardViewModelTest`.

### Pruebas para Historia de Usuario 2

- [X] T017 [P] [US2] Ampliar `DashboardViewModelTest` cubriendo cuentas negativas, patrimonio consolidado negativo, saldos mixtos (positivo + negativo) validando porcentajes calculados únicamente sobre saldos positivos (`0.0` en cuentas/grupos `<= 0L` y suma `<= 100.0`) y escenario con todas las cuentas negativas (`hasPositiveComposition == false`, `hasPositiveAccounts == false`) en `app/src/test/kotlin/com/personal/financez/ui/dashboard/DashboardViewModelTest.kt`

### Implementación para Historia de Usuario 2

- [X] T018 [US2] Actualizar `PatrimonySummary` y `DashboardViewModel.buildPatrimonySummary` conforme a `data-model.md` (`PatrimonySummary.totalBalance`, `PatrimonySummary.accountCount`, `PatrimonySummary.bankBalance`, `PatrimonySummary.cashBalance`, `PatrimonySummary.bankSharePercent`, `PatrimonySummary.cashSharePercent`, `PatrimonySummary.distribution`, `PatrimonySummary.hasPositiveBalance`, `PatrimonySummary.hasPositiveComposition`, `PatrimonySummary.hasPositiveAccounts`) y `contracts/expense-registration-contract.md` en `app/src/main/kotlin/com/personal/financez/ui/dashboard/DashboardViewModel.kt`
- [X] T019 [US2] Actualizar `PatrimonyCompositionCard`, `AccountDistributionSection` y `DashboardNavGraph` para consumir `summary.hasPositiveComposition` y `summary.hasPositiveAccounts` respectivamente, preservando el estilo tipográfico neutro en montos negativos en `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/PatrimonyCompositionCard.kt`, `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/AccountDistributionSection.kt` y `app/src/main/kotlin/com/personal/financez/ui/dashboard/DashboardNavGraph.kt`

**Checkpoint**: Historias P1 (US1 y US2) completamente integradas y comprobables de forma independiente.

---

## Phase 5: Historia de Usuario 3 — Validar entradas y prevenir gastos inconsistentes o sin cuentas disponibles (Prioridad: P2)

**Objetivo**: Blindar el flujo sin cuentas registradas (ocultando `+` sin crear cuentas automáticas), las validaciones `onBlur` con corrección en vivo (monto `<= 0` o desbordado, concepto vacío o `> 80`, nota `> 200`, cuenta no seleccionada, fecha futura), la protección contra doble envío y la recuperación limpia ante errores de guardado o desbordamiento numérico.

**Prueba Independiente**: Comprobar con 0 cuentas que `+` no aparece y no se crea ninguna cuenta automática; con cuentas registradas, probar entradas inválidas en cada campo, cierre de `AccountSelectorSheet` sin selección, doble pulsación rápida y error de guardado/desbordamiento; además validar `AmountValidationTest` y los casos de validación en `RegisterExpenseViewModelTest`.

### Pruebas para Historia de Usuario 3

- [X] T020 [P] [US3] Ampliar `AmountValidationTest` cubriendo `AmountValidators.validatePositiveAmountToCents` (vacío, `"0"`, `"0,00"`, `"."`, negativo, desbordamiento y montos positivos con `.` y `,`) en `app/src/test/kotlin/com/personal/financez/core/validations/AmountValidationTest.kt`
- [X] T021 [P] [US3] Ampliar `RegisterExpenseViewModelTest` cubriendo `onAccountSelectorDismissed`, `onAmountFocusLost`, `onConceptFocusLost`, `onNoteFocusLost`, limpieza de error en vivo al corregir, concepto vacío / `> 80` caracteres, nota `> 200` caracteres, rechazo de fecha futura en `updateDate`, `canSubmit`, bloqueo de doble envío (`isSubmitting`) y recuperación con `submitError` ante `BalanceOverflowException` y fallos inesperados en `app/src/test/kotlin/com/personal/financez/ui/expense/RegisterExpenseViewModelTest.kt`

### Implementación para Historia de Usuario 3

- [X] T022 [US3] Verificar y reforzar en `DashboardNavGraph`, `RegisterExpenseViewModel` y `RegisterExpenseScreen` el ocultamiento estricto de `QuickActionFabMenu` en `DashboardUiState.Loading` y `DashboardUiState.Empty`, el disparo de `onAccountSelectorDismissed` al cerrar `AccountSelectorSheet` sin selección, la validación `onBlur` completa (sin errores prematuros al abrir) y los mensajes en español ante `BalanceOverflowException` y fallos de persistencia en `app/src/main/kotlin/com/personal/financez/ui/dashboard/DashboardNavGraph.kt`, `app/src/main/kotlin/com/personal/financez/ui/expense/RegisterExpenseViewModel.kt` y `app/src/main/kotlin/com/personal/financez/ui/expense/RegisterExpenseScreen.kt`

**Checkpoint**: Todas las historias (US1, US2 y US3) integradas y comprobables de forma independiente.

---

## Phase 6: Pulido y Validación Transversal

**Propósito**: Auditoría de arquitectura OCP, tokens Material 3, limpieza de imports/archivos promovidos y ejecución completa de pruebas y compilación.

- [X] T023 Auditar archivos creados y modificados eliminando imports sin usar, verificando que no queden duplicados en `app/src/main/kotlin/com/personal/financez/ui/account/components/`, que `AppContainer`, `FinanceZApplication`, `MainActivity` y `FinanceZDatabase` (`version = 1`) permanecen intactos y que todos los componentes usan exclusivamente tokens de `MaterialTheme`
- [X] T024 Ejecutar `.\gradlew.bat testDebugUnitTest` y `.\gradlew.bat assembleDebug` desde la raíz del repositorio confirmando `BUILD SUCCESSFUL` y validar cobertura frente a `specs/003-registro-gasto-cuenta/quickstart.md`

---

## Dependencias y Orden de Ejecución

### Dependencias por Fase

- **Setup (Phase 1)**: Sin dependencias; inicia de inmediato (`T001`).
- **Foundational (Phase 2)**: Depende de Phase 1; bloquea todas las historias (`T002`–`T007` pueden ejecutarse en paralelo al operar sobre archivos distintos).
- **US1 (Phase 3)**, **US2 (Phase 4)** y **US3 (Phase 5)**: Dependen de Phase 2. Se ejecutan en orden de prioridad (`US1` → `US2` → `US3`).
- **Pulido (Phase 6)**: Depende de completar las historias deseadas (`T023` → `T024`).

### Orden dentro de cada Historia

- En `US1`: `T008`, `T009`, `T010` (pruebas), `T012` y `T013` pueden ejecutarse en paralelo; `T011` depende de `T002`, `T003` y `T004`; `T014` depende de `T005`, `T006`, `T011`, `T012` y `T013`; `T015` depende de `T007`, `T011` y `T014`; `T016` depende de `T007` y `T015`.
- En `US2`: `T017` y `T018` pueden diseñarse en orden TDD (`T017` → `T018`); `T019` depende de `T018` (y de `T016` por edición compartida de `DashboardNavGraph.kt`).
- En `US3`: `T020` y `T021` pueden ejecutarse en paralelo; `T022` depende de `T011`, `T014`, `T016`, `T020` y `T021`.

---

## Ejemplos de Ejecución en Paralelo

```text
# Phase 2 - Fundaciones en paralelo:
T002 [P] AmountValidators.kt
T003 [P] ExpenseDateUtils.kt
T004 [P] MovementRepository.kt
T005 [P] Promoción BigAmountInput + FormItem + ThousandSeparatorVisualTransformation a ui/components/
T006 [P] TextField.kt
T007 [P] NavRoutes.kt

# US1 - Pruebas y componentes UI en paralelo:
T008 [P] [US1] ExpenseDateUtilsTest.kt
T009 [P] [US1] MovementRepositoryTest.kt
T010 [P] [US1] RegisterExpenseViewModelTest.kt
T012 [P] [US1] AccountSelectorField.kt + AccountSelectorSheet.kt
T013 [P] [US1] ExpenseDateField.kt

# US3 - Pruebas de validación en paralelo:
T020 [P] [US3] AmountValidationTest.kt
T021 [P] [US3] RegisterExpenseViewModelTest.kt
```

---

## Estrategia de Implementación

1. **MVP primero (`Phase 1` + `Phase 2` + `US1`)**: Entrega de punta a punta el botón circular flotante `+` con `"Registrar gasto"`, el formulario completo sin categorías, persistencia atómica con saldo negativo permitido y retorno silencioso al panel principal.
2. **Entrega incremental (`US2` + `US3`)**: Garantiza precisión matemática y estética neutra en el panel principal con saldos negativos o mixtos (`US2`), y blinda todas las validaciones `onBlur`, estado sin cuentas, fechas futuras y desbordamientos (`US3`).
3. **Pulido (`Phase 6`)**: Auditoría de tokens Material 3, limpieza de imports y verificación final con `.\gradlew.bat testDebugUnitTest` y `.\gradlew.bat assembleDebug`.

## Notas

- El desarrollador mantiene el control manual de ramas y commits (Principio VII de `.specify/memory/constitution.md`).


---

## Phase 7: Convergence

- [X] T025 Ampliar pruebas unitarias en `app/src/test/kotlin/com/personal/financez/ui/expense/RegisterExpenseViewModelTest.kt` para cubrir el bloqueo de doble envío mientras `isSubmitting == true`, la invocación directa de `onNoteFocusLost()` y el guardado con fecha igual a `today` verificando preservación exacta de `nowMillis` per T021 / T010 / FR-007 / SC-004 (partial)
