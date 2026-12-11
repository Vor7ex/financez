# Tareas: Registro de Ingreso en una Cuenta

**Entrada**: Documentos de diseño en `specs/004-registro-ingreso-cuenta/`  
**Prerrequisitos**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `contracts/income-registration-contract.md`, `quickstart.md`  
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

**Propósito**: Utilidades puras de fecha, repositorio atómico de movimientos con `registerIncome`, tokens cromáticos en tema, íconos direccionales, componentes compartidos promovidos a `ui/components/` y ruta de navegación requeridos por todas las historias.

**⚠️ CRÍTICO**: Ninguna fase de historia de usuario comienza hasta completar esta fase.

- [X] T002 [P] Renombrar `ExpenseDateUtils` a `MovementDateUtils` (`toUtcMidnightMillis`, `utcMillisToLocalDate`, `isValidMovementDate`, `resolveMovementTimestamp`, `formatMovementDateLabel`) conforme a `data-model.md` (`RegisterIncomeUiState.selectedDate`, `AccountMovementEntity.timestamp`) y `contracts/income-registration-contract.md` en `app/src/main/kotlin/com/personal/financez/core/utils/MovementDateUtils.kt`, eliminando `app/src/main/kotlin/com/personal/financez/core/utils/ExpenseDateUtils.kt` y actualizando referencias en `app/src/main/kotlin/com/personal/financez/ui/expense/RegisterExpenseViewModel.kt`, `app/src/test/kotlin/com/personal/financez/core/utils/MovementDateUtilsTest.kt` (renombrado desde `ExpenseDateUtilsTest.kt`) y `app/src/test/kotlin/com/personal/financez/ui/expense/RegisterExpenseViewModelTest.kt`
- [X] T003 [P] Extender `MovementRepository` y `DefaultMovementRepository` con `registerIncome` atómico dentro de `runInTransaction` y protección de límite superior conforme a `data-model.md` (`AccountMovementEntity.id`, `AccountMovementEntity.type`, `AccountMovementEntity.amount`, `AccountMovementEntity.originAccountId`, `AccountMovementEntity.timestamp`, `AccountMovementEntity.concept`, `AccountMovementEntity.note`, `AccountMovementEntity.destinationAccountId`, `AccountMovementEntity.yieldBoxId`, `AccountMovementEntity.categoryId`, `AccountMovementEntity.exchangeRate`, `AccountEntity.balance`) y `contracts/income-registration-contract.md` en `app/src/main/kotlin/com/personal/financez/data/repository/MovementRepository.kt`
- [X] T004 [P] Definir los tokens `ExpenseAmber` y `OnExpenseDark` en `app/src/main/kotlin/com/personal/financez/ui/theme/Color.kt` y mapearlos a `tertiary` y `onTertiary` en `FinanceZColorScheme` en `app/src/main/kotlin/com/personal/financez/ui/theme/Theme.kt` conforme a `data-model.md` y `contracts/income-registration-contract.md`
- [X] T005 [P] Añadir el ícono vectorial direccional `FinanceZIcons.Income` (`↙`) y alinear `FinanceZIcons.Expense` (`↗`) conforme a `contracts/income-registration-contract.md` en `app/src/main/kotlin/com/personal/financez/ui/components/FinanceZIcons.kt`
- [X] T006 [P] Ampliar `AmountInputStage` con los parámetros opcionales retrocompatibles `accentColor: Color? = null` y `directionPrefix: String? = null` conforme a `contracts/income-registration-contract.md` en `app/src/main/kotlin/com/personal/financez/ui/components/FormComponents.kt`
- [X] T007 [P] Añadir la ruta `NavRoutes.REGISTER_INCOME = "register_income"` en `app/src/main/kotlin/com/personal/financez/ui/navigation/NavRoutes.kt`
- [X] T008 Promover `AccountSelectorField.kt` y `AccountSelectorSheet.kt` desde `app/src/main/kotlin/com/personal/financez/ui/expense/components/` a `app/src/main/kotlin/com/personal/financez/ui/components/`, mover y renombrar `ExpenseDateField.kt` a `app/src/main/kotlin/com/personal/financez/ui/components/MovementDateField.kt` (usando `MovementDateUtils`), eliminar el directorio vacío `app/src/main/kotlin/com/personal/financez/ui/expense/components/` y actualizar `app/src/main/kotlin/com/personal/financez/ui/expense/RegisterExpenseScreen.kt` con los nuevos imports y la diferenciación cromática (`accentColor = colors.tertiary`, `directionPrefix = "-"` en `AmountInputStage`) conforme a `contracts/income-registration-contract.md` (depende de T002, T004, T006)

**Checkpoint**: Utilidades de fecha, repositorio atómico, tokens cromáticos, íconos direccionales, componentes compartidos y ruta base listos para todas las historias. *(Nota: ejecutar la compilación y pruebas de verificación de Phase 2 tras completar `T008`, ya que `T002` elimina `ExpenseDateUtils.kt` mientras `ExpenseDateField.kt` migra a `MovementDateField.kt` en `T008`.)*

---

## Phase 3: Historia de Usuario 1 — Registrar un ingreso y sumarlo al saldo de una cuenta (Prioridad: P1) 🎯 MVP

**Objetivo**: Permitir al usuario con al menos una cuenta registrada desplegar el botón circular flotante central `+` (con `"Registrar ingreso"` arriba en verde y `"Registrar gasto"` abajo en ámbar/coral), abrir la pantalla dedicada `"Registrar ingreso"`, registrar el ingreso de forma atómica (incluyendo recuperación desde saldo negativo) y regresar de forma silenciosa al panel principal.

**Prueba Independiente**: Con al menos una cuenta registrada, pulsar el botón circular flotante central `+`, seleccionar `"Registrar ingreso"`, completar monto positivo y concepto (con fecha actual o pasada y nota opcional), guardar y confirmar que el ingreso persiste y el saldo de la cuenta aumenta exactamente con retorno silencioso; además ejecutar en verde `MovementRepositoryTest` y `RegisterIncomeViewModelTest`.

### Pruebas para Historia de Usuario 1

- [X] T009 [P] [US1] Ampliar pruebas unitarias para `DefaultMovementRepository.registerIncome` (suma exacta sobre saldo positivo, en cero y recuperación desde negativo hacia negativo menor, cero y positivo; recorte de concepto y nota `null` si vacía; rollback atómico ante fallo parcial; rechazo de cuenta inexistente, monto `<= 0`, concepto vacío y `BalanceOverflowException` sobre el límite superior) en `app/src/test/kotlin/com/personal/financez/data/repository/MovementRepositoryTest.kt`
- [X] T010 [P] [US1] Crear pruebas unitarias para `RegisterIncomeViewModel` cubriendo preselección automática con 1 cuenta, ausencia de preselección con múltiples cuentas, guardado exitoso con fecha de hoy (preservando `nowMillis`) y fecha pasada (conservando fecha elegida y sumando al saldo actual), recuperación desde saldo negativo, recorte de concepto/nota (`null` si vacía) y emisión silenciosa de `dismissEvent` en `app/src/test/kotlin/com/personal/financez/ui/income/RegisterIncomeViewModelTest.kt`

### Implementación para Historia de Usuario 1

- [X] T011 [US1] Implementar `RegisterIncomeUiState` y `RegisterIncomeViewModel` conforme a `data-model.md` (`RegisterIncomeUiState.accounts`, `RegisterIncomeUiState.isLoadingAccounts`, `RegisterIncomeUiState.baseCurrency`, `RegisterIncomeUiState.today`, `RegisterIncomeUiState.selectedAccountId`, `RegisterIncomeUiState.amountInput`, `RegisterIncomeUiState.concept`, `RegisterIncomeUiState.selectedDate`, `RegisterIncomeUiState.note`, `RegisterIncomeUiState.accountTouched`, `RegisterIncomeUiState.amountTouched`, `RegisterIncomeUiState.conceptTouched`, `RegisterIncomeUiState.noteTouched`, `RegisterIncomeUiState.accountError`, `RegisterIncomeUiState.amountError`, `RegisterIncomeUiState.conceptError`, `RegisterIncomeUiState.noteError`, `RegisterIncomeUiState.submitError`, `RegisterIncomeUiState.isSubmitting`, `RegisterIncomeUiState.selectedAccount`, `RegisterIncomeUiState.currency`, `RegisterIncomeUiState.isFormValid`, `RegisterIncomeUiState.canSubmit`) y `contracts/income-registration-contract.md` en `app/src/main/kotlin/com/personal/financez/ui/income/RegisterIncomeViewModel.kt`
- [X] T012 [US1] Crear la pantalla dedicada `RegisterIncomeScreen` (`TopBar("Registrar ingreso")`, `AmountInputStage` con `accentColor = colors.primary` y `directionPrefix = "+"`, `FormSectionCard` con `AccountSelectorField` sin vista previa proyectada, `FormTextInputRow` de concepto obligatorio en texto libre sin chips con placeholder `"Nómina, venta, reembolso..."`, `MovementDateField`, `FormMultilineInputRow` de nota sin copy de reglas internas, sin campo de categoría, `FormPrimaryActionBar("Guardar ingreso")` y `AccountSelectorSheet`) conforme a `contracts/income-registration-contract.md` en `app/src/main/kotlin/com/personal/financez/ui/income/RegisterIncomeScreen.kt`
- [X] T013 [US1] Crear `RegisterIncomeNavGraph` (instanciando `DefaultAccountRepository` y `DefaultMovementRepository` con `appContainer.database.withTransaction` y recolectando `dismissEvent` para retorno silencioso con `popBackStack()`) en `app/src/main/kotlin/com/personal/financez/ui/income/RegisterIncomeNavGraph.kt` y registrarlo en `app/src/main/kotlin/com/personal/financez/ui/navigation/AppNavHost.kt`
- [X] T014 [US1] Extender `QuickActionItem` y `DashboardQuickActionMenu` conforme a `data-model.md` (`QuickActionItem.label`, `QuickActionItem.icon`, `QuickActionItem.accentColor`, `QuickActionItem.onClick`) en `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/DashboardQuickActionMenu.kt`, e integrar en `app/src/main/kotlin/com/personal/financez/ui/dashboard/DashboardNavGraph.kt` la acción `onRegisterIncome` (`NavRoutes.REGISTER_INCOME`) ordenando verticalmente `"Registrar ingreso"` arriba (`colors.primary`, `FinanceZIcons.Income`) y `"Registrar gasto"` abajo (`colors.tertiary`, `FinanceZIcons.Expense`) sin opciones futuras deshabilitadas

**Checkpoint**: Historia de Usuario 1 funcional y comprobable de forma independiente (MVP).

---

## Phase 4: Historia de Usuario 2 — Reflejar inmediatamente el impacto del ingreso en el panel principal y su distribución (Prioridad: P1)

**Objetivo**: Asegurar que tras cada ingreso el panel principal (`Patrimonio` y `Cuentas`) refleje instantáneamente el aumento del saldo, los totales de `Bancaria` / `Efectivo` y el recálculo de porcentajes y barras proporcionales (incluyendo la transición de cuentas negativas o en cero a saldo positivo) manteniendo tinta neutra en negativos remanentes y sin añadir resumen mensual ni lista de movimientos.

**Prueba Independiente**: Registrar ingresos sobre cuentas con saldo positivo, en cero y negativo, verificando que las cuentas que pasan a positivo dejan de mostrar `0%` y se integran en la distribución entre `0%` y `100%` con estilo neutro en negativos remanentes en `DashboardViewModelTest` y en el panel principal.

### Pruebas para Historia de Usuario 2

- [X] T015 [P] [US2] Ampliar `DashboardViewModelTest` cubriendo reactividad tras ingresos: aumento sobre cuenta positiva, recuperación parcial de cuenta negativa (`0.0%`), paso a saldo cero (`0.0%`) y transición de cuenta negativa o en cero a positiva validando `data-model.md` (`PatrimonySummary.totalBalance`, `PatrimonySummary.bankBalance`, `PatrimonySummary.cashBalance`, `PatrimonySummary.bankSharePercent`, `PatrimonySummary.cashSharePercent`, `PatrimonySummary.distribution`, `PatrimonySummary.hasPositiveBalance`, `PatrimonySummary.hasPositiveComposition`, `PatrimonySummary.hasPositiveAccounts`) en `app/src/test/kotlin/com/personal/financez/ui/dashboard/DashboardViewModelTest.kt`

### Verificación e Integración para Historia de Usuario 2

- [X] T016 [US2] Verificar el flujo reactivo de actualización atómica del panel principal y estética neutra de saldos negativos remanentes conforme a `data-model.md` (`PatrimonySummary.totalBalance`, `PatrimonySummary.bankBalance`, `PatrimonySummary.cashBalance`, `PatrimonySummary.bankSharePercent`, `PatrimonySummary.cashSharePercent`, `PatrimonySummary.distribution`, `PatrimonySummary.hasPositiveBalance`, `PatrimonySummary.hasPositiveComposition`, `PatrimonySummary.hasPositiveAccounts`) en `app/src/main/kotlin/com/personal/financez/ui/dashboard/DashboardViewModel.kt`, `app/src/main/kotlin/com/personal/financez/ui/dashboard/DashboardNavGraph.kt`, `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/NetWorthHeroCard.kt`, `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/AccountCard.kt` y `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/AccountDistributionSection.kt` (sin añadir resumen mensual ni lista de movimientos recientes)

**Checkpoint**: Historias P1 (US1 y US2) completamente integradas y comprobables de forma independiente.

---

## Phase 5: Historia de Usuario 3 — Validar entradas, dar retroalimentación inmediata y prevenir registros inconsistentes (Prioridad: P2)

**Objetivo**: Blindar el flujo sin cuentas registradas (ocultando `+` sin crear cuentas automáticas), las validaciones `onBlur` con corrección en vivo (monto `<= 0` o desbordado, concepto vacío o `> 80`, nota `> 200`, cuenta no seleccionada, fecha futura), la retroalimentación inmediata con revelación de errores al pulsar `"Guardar ingreso"` incompleto, la protección contra doble envío y la recuperación limpia ante `BalanceOverflowException` o fallos inesperados.

**Prueba Independiente**: Comprobar con 0 cuentas que `+` no aparece y no se crea ninguna cuenta automática; con cuentas registradas, probar entradas inválidas en cada campo, cierre de `AccountSelectorSheet` sin selección, pulsación de `"Guardar ingreso"` con campos incompletos, doble pulsación rápida y error de guardado/desbordamiento; además validar `RegisterIncomeViewModelTest`.

### Pruebas para Historia de Usuario 3

- [X] T017 [US3] Ampliar `RegisterIncomeViewModelTest` cubriendo `onAccountSelectorDismissed`, `onAmountFocusLost`, `onConceptFocusLost`, `onNoteFocusLost`, limpieza/revalidación en vivo al corregir, sanitización de entrada de monto, concepto vacío o `> 80` caracteres, nota `> 200` caracteres, rechazo de fecha futura en `updateDate`, intento de envío con formulario incompleto (revelando todos los errores sin invocar `registerIncome`), bloqueo de doble envío mientras `isSubmitting == true` y recuperación con `submitError` ante `BalanceOverflowException` y fallos inesperados en `app/src/test/kotlin/com/personal/financez/ui/income/RegisterIncomeViewModelTest.kt`

### Implementación y Blindaje para Historia de Usuario 3

- [X] T018 [US3] Verificar y reforzar el ocultamiento estricto de `DashboardQuickActionMenu` en `DashboardUiState.Loading` y `DashboardUiState.Empty`, la retroalimentación inmediata con revelación de errores al pulsar `"Guardar ingreso"` incompleto, el disparo de `onAccountSelectorDismissed` al cerrar `AccountSelectorSheet` sin selección y la validación `onBlur` sin errores prematuros al abrir en `app/src/main/kotlin/com/personal/financez/ui/dashboard/DashboardNavGraph.kt`, `app/src/main/kotlin/com/personal/financez/ui/income/RegisterIncomeViewModel.kt` y `app/src/main/kotlin/com/personal/financez/ui/income/RegisterIncomeScreen.kt`

**Checkpoint**: Todas las historias (US1, US2 y US3) integradas y comprobables de forma independiente.

---

## Phase 6: Pulido y Validación Transversal

**Propósito**: Sincronización documental de `DESIGN_SYSTEM.md`, auditoría de arquitectura OCP, tokens Material 3, limpieza de archivos promovidos/renombrados y ejecución completa de pruebas y compilación.

- [X] T019 [P] Actualizar la documentación operativa del sistema de diseño con el token `tertiary` (`ExpenseAmber` / `OnExpenseDark`), los parámetros `accentColor` y `directionPrefix` de `AmountInputStage`, los componentes promovidos (`AccountSelectorField`, `AccountSelectorSheet`, `MovementDateField`), los íconos direccionales `Income` / `Expense` y el orden ergonómico en `DashboardQuickActionMenu` en `docs/DESIGN_SYSTEM.md`
- [X] T020 Auditar todos los archivos creados y modificados verificando cero imports sin usar, eliminación limpia de `core/utils/ExpenseDateUtils.kt`, `app/src/test/kotlin/com/personal/financez/core/utils/ExpenseDateUtilsTest.kt` y `ui/expense/components/`, preservación intacta de `FinanceZApplication`, `AppContainer`, `MainActivity` y `FinanceZDatabase` (`version = 1`), y uso estricto de tokens `MaterialTheme` (cero `Color(0x...)` fuera de `Color.kt`, cero copy de reglas internas ni badges coloreados)
- [X] T021 Ejecutar `.\gradlew.bat testDebugUnitTest assembleDebug` desde la raíz del repositorio confirmando `BUILD SUCCESSFUL` y validar cobertura frente a `specs/004-registro-ingreso-cuenta/quickstart.md`

---

## Dependencias y Orden de Ejecución

### Dependencias por Fase

- **Setup (Phase 1)**: Sin dependencias; inicia de inmediato (`T001`).
- **Foundational (Phase 2)**: Depende de Phase 1; bloquea todas las historias (`T002`–`T007` pueden ejecutarse en paralelo; `T008` depende de `T002`, `T004` y `T006`).
- **US1 (Phase 3)**, **US2 (Phase 4)** y **US3 (Phase 5)**: Dependen de Phase 2. Se ejecutan en orden de prioridad (`US1` → `US2` → `US3`).
- **Pulido (Phase 6)**: Depende de completar las historias deseadas (`T019` en paralelo; `T020` → `T021`).

### Orden dentro de cada Historia

- En `US1`: `T009` y `T010` (pruebas) pueden ejecutarse en paralelo; `T011` depende de `T002` y `T003`; `T012` depende de `T004`, `T005`, `T006`, `T008` y `T011`; `T013` depende de `T007`, `T011` y `T012`; `T014` depende de `T004`, `T005`, `T007` y `T013`.
- En `US2`: `T015` (pruebas) puede ejecutarse en paralelo con el cierre de `US1`; `T016` depende de `T014` y `T015`.
- En `US3`: `T017` (pruebas) depende de `T010` y `T011` (solo paralelizable frente a Phase 4 `US2` una vez completada `US1`); `T018` depende de `T011`, `T012`, `T014` y `T017`.

---

## Ejemplos de Ejecución en Paralelo

```text
# Phase 2 - Fundaciones en paralelo:
T002 [P] Renombrar ExpenseDateUtils.kt -> MovementDateUtils.kt (+ tests)
T003 [P] Extender MovementRepository.kt con registerIncome
T004 [P] Tokens ExpenseAmber / OnExpenseDark en Color.kt + Theme.kt
T005 [P] Íconos Income / Expense en FinanceZIcons.kt
T006 [P] Parámetros accentColor / directionPrefix en AmountInputStage (FormComponents.kt)
T007 [P] Ruta NavRoutes.REGISTER_INCOME en NavRoutes.kt

# US1 - Pruebas en paralelo:
T009 [P] [US1] MovementRepositoryTest.kt (registerIncome)
T010 [P] [US1] RegisterIncomeViewModelTest.kt (flujo principal)
```

---

## Estrategia de Implementación

1. **MVP primero (`Phase 1` + `Phase 2` + `US1`, `T001`–`T014`)**: Entrega de punta a punta el menú rápido `+` ergonómico y diferenciado por color/dirección, la pantalla dedicada `"Registrar ingreso"`, la suma atómica en Room (incluyendo recuperación desde saldos negativos) y el retorno silencioso al panel principal.
2. **Entrega incremental (`US2` + `US3`, `T015`–`T018`)**: Valida el recálculo inmediato de proporciones al pasar de negativo/cero a positivo (`US2`) y blinda todas las validaciones `onBlur`, revelación inmediata de errores, fechas futuras y desbordamientos (`US3`).
3. **Pulido (`Phase 6`, `T019`–`T021`)**: Sincronización de `docs/DESIGN_SYSTEM.md`, auditoría de tokens/imports/OCP y verificación final con `.\gradlew.bat testDebugUnitTest assembleDebug`.

## Notas

- El desarrollador mantiene el control manual de ramas y commits (Principio VII de `.specify/memory/constitution.md`).


---

## Phase 7: Convergence

- [X] T022 Ampliar pruebas unitarias en `app/src/test/kotlin/com/personal/financez/ui/dashboard/DashboardViewModelTest.kt` para asertar explícitamente `PatrimonySummary.bankBalance` y `PatrimonySummary.cashBalance`, el incremento por ingreso sobre una cuenta que ya inicia con saldo positivo y la recuperación de una cuenta negativa a positiva en un escenario de saldos mixtos per T015 / FR-009 / US2/AC1-AC2 (partial)
- [X] T023 Ampliar pruebas unitarias en `app/src/test/kotlin/com/personal/financez/data/repository/MovementRepositoryTest.kt` para verificar explícitamente la suma de `registerIncome` sobre una cuenta con saldo positivo previo y el rechazo de un monto negativo (`< 0L`) per T009 / FR-004 / FR-007 / SC-002 (partial)
