# Tareas: Registro de Cuenta con Saldo Inicial y Panel Principal

**Entrada**: Documentos de diseño en `specs/002-registro-cuenta-patrimonio/`  
**Prerrequisitos**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `contracts/account-dashboard-contract.md`, `quickstart.md`  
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

**Propósito**: Utilidades de sanitización, DAO, repositorio y ViewModel del panel principal requeridos por todas las historias.

**⚠️ CRÍTICO**: Ninguna fase de historia de usuario comienza hasta completar esta fase.

- [X] T002 [P] Implementar `AmountValidators.sanitizeAmountInput(input: String): String` conforme a `data-model.md` (`CreateAccountUiState.balanceInput`, `AccountEntity.balance`) y `contracts/account-dashboard-contract.md` en `app/src/main/kotlin/com/personal/financez/core/validations/AmountValidators.kt`
- [X] T003 [P] Actualizar `AccountDao.observeAll()` a `ORDER BY name COLLATE NOCASE ASC` conforme a `data-model.md` (`AccountEntity.name`) en `app/src/main/kotlin/com/personal/financez/data/local/Daos.kt`
- [X] T004 [P] Actualizar `AccountRepository` y `DefaultAccountRepository` eliminando la obligatoriedad de `AccountEntity.institutionId` en `createAccount` y filtrando `observeConsolidatedNetWorth(currency: String)` por `AccountEntity.currency` y `AccountEntity.balance` conforme a `data-model.md` y `contracts/account-dashboard-contract.md` en `app/src/main/kotlin/com/personal/financez/data/repository/AccountRepository.kt`
- [X] T005 Actualizar `DashboardUiState` y `DashboardViewModel` para modelar `DashboardUiState.Loading`, `DashboardUiState.Empty` (`DashboardUiState.Empty.baseCurrency`, `DashboardUiState.Empty.selectedTab`), `DashboardUiState.Success` (`DashboardUiState.Success.accounts`, `DashboardUiState.Success.consolidatedNetWorth`, `DashboardUiState.Success.baseCurrency`, `DashboardUiState.Success.selectedTab`) y `DashboardTab` conforme a `data-model.md`, filtrando `observeConsolidatedNetWorth(currency)` por moneda base con `flatMapLatest` en `app/src/main/kotlin/com/personal/financez/ui/dashboard/DashboardViewModel.kt`
- [X] T006 Actualizar `AccountRepositoryTest` (creación de cuenta bancaria sin institución y consolidado filtrado por moneda) y adaptar `FakeAccountRepository.observeConsolidatedNetWorth(currency)` en `app/src/test/kotlin/com/personal/financez/data/repository/AccountRepositoryTest.kt` y `app/src/test/kotlin/com/personal/financez/ui/dashboard/DashboardViewModelTest.kt`

**Checkpoint**: Base de validaciones, repositorio y estado del panel principal lista para todas las historias.

---

## Phase 3: Historia de Usuario 1 — Registrar una cuenta de dinero con su saldo inicial (Prioridad: P1) 🎯 MVP

**Objetivo**: Permitir al usuario registrar una cuenta (`Bancaria` o `Efectivo`) con su saldo inicial en la moneda base, validación al perder el foco, filtrado en vivo del saldo, prevención de doble envío y retorno automático al panel principal.

**Prueba Independiente**: Abrir el formulario desde `"Nueva cuenta"`, comprobar que solo solicita nombre, tipo y saldo inicial con moneda base no editable, validar errores al perder el foco y botón `"Crear cuenta"` deshabilitado hasta validez, guardar una cuenta y verificar su creación y retorno al panel principal; además validar las pruebas unitarias de `AmountValidationTest`, `ThousandSeparatorVisualTransformationTest` y `CreateAccountViewModelTest`.

### Pruebas para Historia de Usuario 1

- [X] T007 [P] [US1] Ampliar pruebas unitarias para `AmountValidators.sanitizeAmountInput` (dígitos, separador único punto/coma, máximo 2 decimales, descarte de letras, signo negativo y separadores extra) y validación de desbordamiento en `app/src/test/kotlin/com/personal/financez/core/validations/AmountValidationTest.kt`
- [X] T008 [P] [US1] Crear pruebas unitarias para `ThousandSeparatorVisualTransformation` verificando formato de miles/coma decimal y mapeo bidireccional de `OffsetMapping` en `app/src/test/kotlin/com/personal/financez/ui/account/ThousandSeparatorVisualTransformationTest.kt`
- [X] T009 [P] [US1] Actualizar y ampliar `CreateAccountViewModelTest` cubriendo herencia de moneda base, validación `onNameFocusLost`/`onBalanceFocusLost`, limpieza en vivo, `canSubmit`, nombres repetidos, saldo vacío (`0L`), bloqueo de doble envío, recuperación ante error de persistencia y emisión de `dismissEvent` en `app/src/test/kotlin/com/personal/financez/ui/account/CreateAccountViewModelTest.kt`

### Implementación para Historia de Usuario 1

- [X] T010 [US1] Refactorizar `CreateAccountUiState` y `CreateAccountViewModel` conforme a `data-model.md` (`CreateAccountUiState.name`, `CreateAccountUiState.type`, `CreateAccountUiState.balanceInput`, `CreateAccountUiState.currency`, `CreateAccountUiState.nameTouched`, `CreateAccountUiState.balanceTouched`, `CreateAccountUiState.nameError`, `CreateAccountUiState.balanceError`, `CreateAccountUiState.submitError`, `CreateAccountUiState.isSubmitting`, `CreateAccountUiState.isFormValid`, `CreateAccountUiState.canSubmit`, `AccountType`, `AccountEntity.id`, `AccountEntity.name`, `AccountEntity.type`, `AccountEntity.balance`, `AccountEntity.currency`, `AccountEntity.institutionId`, `AccountEntity.isGmfExempt`, `AccountEntity.annualEffectiveRate`) y `contracts/account-dashboard-contract.md` en `app/src/main/kotlin/com/personal/financez/ui/account/CreateAccountViewModel.kt`
- [X] T011 [P] [US1] Actualizar `BigAmountInput` para usar `KeyboardType.Decimal`, exponer `onFocusLost: () -> Unit = {}` (disparado internamente cuando `isFocused` transiciona de `true` a `false`), renderizar `currencySymbol` junto al monto dentro de `decorationBox` con ancho mínimo de cursor y verificar robustez de `ThousandSeparatorVisualTransformation` en `app/src/main/kotlin/com/personal/financez/ui/account/components/BigAmountInput.kt` y `app/src/main/kotlin/com/personal/financez/ui/account/components/ThousandSeparatorVisualTransformation.kt`
- [X] T012 [US1] Actualizar `CreateAccountScreen` para limitar el formulario a los campos generales con placeholder `"Ej. Billetera o alcancía"` en `Efectivo`, mostrar moneda base no editable con `CurrencyCodeFlag(currencyCode = state.currency, onClick = null)` retirando `CurrencyCatalogSheet` de esta pantalla, pasar `currencySymbol` y `onFocusLost = onBalanceFocusLost` a `BigAmountInput`, rastrear `hasBeenFocused` en el `TextField` del nombre para disparar `onNameFocusLost` solo al perder foco real y añadir `BottomConfirmationBar` fija (`"Crear cuenta"`, `enabled = state.canSubmit`, `errorMessage = state.submitError`) con `.imePadding()` en `app/src/main/kotlin/com/personal/financez/ui/account/CreateAccountScreen.kt`
- [X] T013 [US1] Actualizar `CreateAccountNavGraph` para conectar callbacks de foco y confirmación (`onNameFocusLost`, `onBalanceFocusLost`, `onConfirmClick`) y recolectar `viewModel.dismissEvent` en `LaunchedEffect(viewModel)` ejecutando `navController.popBackStack()` en `app/src/main/kotlin/com/personal/financez/ui/account/CreateAccountNavGraph.kt`

**Checkpoint**: Historia de Usuario 1 funcional y comprobable de forma independiente (MVP).

---

## Phase 4: Historia de Usuario 2 — Consultar patrimonio disponible y listado de cuentas en el panel principal (Prioridad: P1)

**Objetivo**: Mostrar en el panel principal el patrimonio consolidado en moneda base con código ISO separado y la cuadrícula de cuentas ordenadas alfabéticamente con etiquetas `"BANCARIA"` / `"EFECTIVO"`, manteniendo el ícono de Ajustes visible pero deshabilitado.

**Prueba Independiente**: Con cuentas registradas, alternar entre `Patrimonio` y `Cuentas`, verificar que `NetWorthHeroCard` y `AccountCard` muestran el monto sin sufijo ISO y el código ISO en un elemento separado, que las tarjetas usan `"BANCARIA"` / `"EFECTIVO"` y que `SettingsGearButton` está visible pero deshabilitado; además validar `DashboardViewModelTest`.

### Pruebas para Historia de Usuario 2

- [X] T014 [P] [US2] Ampliar `DashboardViewModelTest` cubriendo consolidado patrimonial filtrado exclusivamente por `baseCurrency`, cuentas con nombres repetidos y estado `Success` con cuentas en saldo `0L` en `app/src/test/kotlin/com/personal/financez/ui/dashboard/DashboardViewModelTest.kt`

### Implementación para Historia de Usuario 2

- [X] T015 [P] [US2] Actualizar `NetWorthHeroCard` para mostrar `baseCurrency` como etiqueta ISO separada junto al encabezado `"Patrimonio total"` manteniendo `consolidatedNetWorth.formatMoney(baseCurrency)` sin sufijo ISO y con control de una línea (`maxLines = 1`, `TextOverflow.Ellipsis`) en `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/NetWorthHeroCard.kt`
- [X] T016 [P] [US2] Actualizar `AccountCard` para unificar etiquetas a `"BANCARIA"` y `"EFECTIVO"` según `AccountType` (`data-model.md`), mostrar `AccountEntity.currency` en etiqueta ISO separada en la esquina superior derecha y retirar los distintivos diferidos `4x1000` y `% EA` en `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/AccountCard.kt`
- [X] T017 [P] [US2] Actualizar `SettingsGearButton` y `DashboardTopBar` agregando `enabled: Boolean = false` y `settingsEnabled: Boolean = false` con tinte `MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)` en `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/SettingsGearButton.kt` y `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/DashboardTopBar.kt`

**Checkpoint**: Historias P1 (US1 y US2) completamente integradas y comprobables de forma independiente.

---

## Phase 5: Historia de Usuario 3 — Experiencia inicial sin cuentas y navegación guiada (Prioridad: P2)

**Objetivo**: Distinguir con claridad el estado inicial sin cuentas (mensaje orientativo con enlace `"agrega una cuenta"` y preservación de pestaña ante rotación) del estado con cuentas en saldo `$ 0`.

**Prueba Independiente**: Con 0 cuentas, verificar `EmptyNetWorthMessage` en `Patrimonio`, rotar en `Cuentas` comprobando que se mantiene la pestaña activa, tocar `"agrega una cuenta"` para ir a `Cuentas` y crear una cuenta con saldo `$ 0` confirmando que desaparece `EmptyNetWorthMessage`.

### Pruebas para Historia de Usuario 3

- [X] T018 [US3] Agregar pruebas unitarias en `DashboardViewModelTest` verificando preservación de `selectedTab` en `DashboardUiState.Empty` y transición de `Empty` a `Success` tras registrar una cuenta con saldo `0L` en `app/src/test/kotlin/com/personal/financez/ui/dashboard/DashboardViewModelTest.kt`

### Implementación para Historia de Usuario 3

- [X] T019 [US3] Actualizar `DashboardNavGraph` (`DashboardScreenHost`) para leer `initialTab` tanto de `DashboardUiState.Empty` como de `DashboardUiState.Success`, renderizar `EmptyNetWorthMessage` únicamente cuando `state is DashboardUiState.Empty`, pasar `settingsEnabled = false` a `DashboardTopBar` y añadir `navigationBarsPadding()`/`contentPadding` a la cuadrícula en `app/src/main/kotlin/com/personal/financez/ui/dashboard/DashboardNavGraph.kt`

**Checkpoint**: Todas las historias (US1, US2 y US3) integradas y comprobables independientemente.

---

## Phase 6: Pulido y Validación Transversal

**Propósito**: Limpieza final, verificación de tokens Material 3, preservación de componentes compartidos y ejecución completa de pruebas.

- [X] T020 Auditar archivos modificados eliminando imports sin usar, verificando que `CurrencyCatalogSheet.kt` y `CurrencyCodeFlag.kt` en `app/src/main/kotlin/com/personal/financez/ui/components/` se conservan intactos y que todos los componentes usan exclusivamente tokens de `MaterialTheme`
- [X] T021 Ejecutar `.\gradlew.bat testDebugUnitTest` desde la raíz del repositorio confirmando `BUILD SUCCESSFUL` y validar cobertura frente a `specs/002-registro-cuenta-patrimonio/quickstart.md`

---

## Dependencias y Orden de Ejecución

### Dependencias por Fase

- **Setup (Phase 1)**: Sin dependencias; inicia de inmediato.
- **Foundational (Phase 2)**: Depende de Phase 1; bloquea todas las historias (`T002`, `T003` y `T004` pueden ir en paralelo; `T005` depende de `T004`; `T006` depende de `T004` y `T005`).
- **US1 (Phase 3)**, **US2 (Phase 4)** y **US3 (Phase 5)**: Dependen de Phase 2. Se ejecutan en orden de prioridad (`US1` → `US2` → `US3`).
- **Pulido (Phase 6)**: Depende de completar las historias deseadas.

### Orden dentro de cada Historia

- En `US1`: `T007`, `T008`, `T009` (siguiendo orden TDD previo a `T010`) y `T011` pueden ejecutarse en paralelo; `T010` depende de `T002` y `T004`; `T012` depende de `T010` y `T011`; `T013` depende de `T010` y `T012`.
- En `US2`: `T014`, `T015`, `T016` y `T017` pueden ejecutarse en paralelo al operar sobre archivos distintos.
- En `US3`: `T018` y `T019` dependen de `T005` (y `T019` se integra tras `T017`).

---

## Ejemplos de Ejecución en Paralelo

```text
# Phase 2 - DAO y sanitización en paralelo:
T002 [P] AmountValidators.kt
T003 [P] Daos.kt

# US1 - Pruebas y componente numérico en paralelo:
T007 [P] [US1] AmountValidationTest.kt
T008 [P] [US1] ThousandSeparatorVisualTransformationTest.kt
T009 [P] [US1] CreateAccountViewModelTest.kt
T011 [P] [US1] BigAmountInput.kt + ThousandSeparatorVisualTransformation.kt

# US2 - Pruebas y componentes de tarjeta/barra en paralelo:
T014 [P] [US2] DashboardViewModelTest.kt
T015 [P] [US2] NetWorthHeroCard.kt
T016 [P] [US2] AccountCard.kt
T017 [P] [US2] SettingsGearButton.kt + DashboardTopBar.kt
```

---

## Estrategia de Implementación

1. **MVP primero (`Phase 1` + `Phase 2` + `US1`)**: Deja completamente operativo el registro de cuentas con campos generales, sanitización en vivo, validación al perder el foco, protección contra doble envío y persistencia local.
2. **Entrega incremental (`US2` + `US3`)**: Alinea las tarjetas del panel principal (`Patrimonio` y `Cuentas`) con códigos ISO separados, etiquetas unificadas, estado de Ajustes deshabilitado y distinción exacta entre `Empty` y saldo `$ 0`.
3. **Pulido (`Phase 6`)**: Auditoría de imports/tokens y validación completa con `.\gradlew.bat testDebugUnitTest`.

## Notas

- El desarrollador mantiene el control manual de ramas y commits (Principio VII de `.specify/memory/constitution.md`).


---

## Phase 7: Convergence

- [X] T022 Añadir pruebas unitarias en `app/src/test/kotlin/com/personal/financez/ui/account/CreateAccountViewModelTest.kt` cubriendo nombre mayor a 50 caracteres, desbordamiento de saldo inicial y `onBalanceFocusLost()` verificando `nameError`, `balanceError` y `canSubmit == false` per SC-003 / FR-002 / FR-003 / T009 (partial)
- [X] T023 Eliminar el import sin usar `import androidx.compose.runtime.Composable` en `app/src/main/kotlin/com/personal/financez/ui/account/CreateAccountNavGraph.kt` per T020 (partial)


---

## Phase 8: Rediseño UI Patrimonio y Centrado de Input

- [X] T024 Centrar el input de saldo inicial con ancho intrínseco y `FocusRequester` en `app/src/main/kotlin/com/personal/financez/ui/account/components/BigAmountInput.kt`
- [X] T025 [P] Crear `Double.formatSharePercent()` y su suite de pruebas en `app/src/main/kotlin/com/personal/financez/core/utils/PercentageFormatter.kt` y `app/src/test/kotlin/com/personal/financez/core/utils/PercentageFormatterTest.kt`
- [X] T026 Ampliar `DashboardViewModel` y `DashboardViewModelTest` con `PatrimonySummary` y `AccountDistributionItem` en `app/src/main/kotlin/com/personal/financez/ui/dashboard/DashboardViewModel.kt` y `app/src/test/kotlin/com/personal/financez/ui/dashboard/DashboardViewModelTest.kt`
- [X] T027 Implementar la nueva UI de `Patrimonio` (`NetWorthHeroCard`, `PatrimonyCompositionCard`, `AccountDistributionSection`, `EmptyNetWorthMessage` y `DashboardNavGraph`) en `app/src/main/kotlin/com/personal/financez/ui/dashboard/`
- [X] T028 Actualizar documentación en `specs/002-registro-cuenta-patrimonio/` y validar `.\gradlew.bat testDebugUnitTest` y `.\gradlew.bat assembleDebug`
