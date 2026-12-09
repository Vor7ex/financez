# Tareas: Selección Inicial de Moneda Base (Onboarding)

**Entrada**: Documentos de diseño en `specs/001-onboarding-divisa-base/`  
**Prerrequisitos**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `contracts/onboarding-ui-contract.md`, `quickstart.md`  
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

**Propósito**: Utilidades puras, barra de confirmación y estado centralizado requeridos por todas las historias.

**⚠️ CRÍTICO**: Ninguna fase de historia de usuario comienza hasta completar esta fase.

- [X] T002 Implementar `CurrencyLoader.resolveInitialCurrency(locale, catalog)` y `CurrencyLoader.filterAndOrderCurrencies(currencies, query, selectedCode)` cumpliendo las restricciones de `data-model.md` (`Currency.code`, `Currency.name`, `Currency.flagEmoji`) en `app/src/main/kotlin/com/personal/financez/core/utils/CurrencyCatalog.kt`
- [X] T003 [P] Extender `ConfirmButton` y `BottomConfirmationBar` con parámetros opcionales retrocompatibles `enabled: Boolean = true` y `errorMessage: String? = null` usando tokens de `MaterialTheme` en `app/src/main/kotlin/com/personal/financez/ui/components/BottomConfirmationBar.kt`
- [X] T004 Refactorizar `OnboardingUiState` y `OnboardingViewModel` (estado inicial `Loading`, resolución inicial por `Locale`, `selectCurrency`, 6.ª moneda persistente en sesión, guardia `isSubmitting` y manejo de error en `setBaseCurrency`) conforme a `data-model.md` (`OnboardingUiState.SelectCurrency.selectedCurrency`, `OnboardingUiState.SelectCurrency.quickSelectionCurrencies`, `OnboardingUiState.SelectCurrency.isSubmitting`, `OnboardingUiState.SelectCurrency.errorMessage`, `BaseCurrencyPreference.base_currency`) y `contracts/onboarding-ui-contract.md` en `app/src/main/kotlin/com/personal/financez/ui/onboarding/OnboardingViewModel.kt`

**Checkpoint**: Base de utilidades, botón de confirmación y ViewModel lista para todas las historias.

---

## Phase 3: Historia de Usuario 1 — Elegir moneda base en el primer inicio (Prioridad: P1) 🎯 MVP

**Objetivo**: Permitir al usuario confirmar o cambiar su moneda principal en una única pantalla directa al grano con formato consistente, protección contra doble envío y recuperación de errores.

**Prueba Independiente**: Abrir sin moneda base configurada, verificar preselección por `Locale` (o `COP`), vista previa `$ 1.250.000,00 <CÓDIGO>`, cambio de moneda en lista rápida, texto `"Continuar con <CÓDIGO>"`, persistencia y navegación al Dashboard; además validar pruebas unitarias de `CurrencyCatalogTest` y `OnboardingViewModelTest`.

### Pruebas para Historia de Usuario 1

- [X] T005 [P] [US1] Crear pruebas unitarias para `CurrencyLoader.resolveInitialCurrency` (locale válido, locale desconocido/sin país con fallback `COP` y catálogo vacío) en `app/src/test/kotlin/com/personal/financez/core/utils/CurrencyCatalogTest.kt`
- [X] T006 [P] [US1] Ampliar pruebas unitarias de `OnboardingViewModel` cubriendo preselección por `Locale`, cambio de selección, bloqueo ante doble invocación de `confirmSelection` y recuperación de error en `app/src/test/kotlin/com/personal/financez/ui/onboarding/OnboardingViewModelTest.kt`

### Implementación para Historia de Usuario 1

- [X] T007 [P] [US1] Actualizar el subtítulo informativo de `BrandHeader` indicando que la moneda principal podrá cambiarse luego en Ajustes y se podrán usar otras divisas en las cuentas en `app/src/main/kotlin/com/personal/financez/ui/onboarding/components/BrandHeader.kt`
- [X] T008 [P] [US1] Reemplazar el formato hardcodeado en `SelectedCurrencyCard` usando `125_000_000L.formatMoney(currencyCode = currency.code, showDecimalsAlways = true)` en `app/src/main/kotlin/com/personal/financez/ui/onboarding/components/SelectedCurrencyCard.kt`
- [X] T009 [US1] Refactorizar `CurrencySelectionScreen` para recibir `OnboardingUiState.SelectCurrency`, conservar el gesto pull-down del logo sin bloquear scroll ni selección, preservar `showFullCatalogSheet` con `rememberSaveable` ante rotaciones (`FR-012`) y conectar `BottomConfirmationBar` con `"Continuar con ${state.selectedCurrency.code}"`, `enabled = !state.isSubmitting` y `errorMessage = state.errorMessage` en `app/src/main/kotlin/com/personal/financez/ui/onboarding/CurrencySelectionScreen.kt`
- [X] T010 [US1] Actualizar `OnboardingNavGraph` para cargar el catálogo con `CurrencyLoader.loadAllCurrencies(appContainer.context)` al construir `OnboardingViewModel` y conectar `onSelectCurrency` y `onConfirm` en `app/src/main/kotlin/com/personal/financez/ui/onboarding/OnboardingNavGraph.kt`

**Checkpoint**: Historia de Usuario 1 funcional y comprobable de forma independiente (MVP).

---

## Phase 4: Historia de Usuario 3 — Ingreso directo en aperturas posteriores (Prioridad: P1)

**Objetivo**: Garantizar que cuando ya existe moneda base guardada el usuario entra directo al Dashboard sin renderizar ni parpadear la pantalla de selección inicial.

**Prueba Independiente**: Con moneda base guardada en `UserPreferencesRepository`, comprobar que `OnboardingViewModel` inicia en `Loading` y pasa directo a `Completed` sin emitir `SelectCurrency`, y que `AppNavHost` + `OnboardingNavGraph` retiran el onboarding del historial de navegación.

### Pruebas para Historia de Usuario 3

- [X] T011 [US3] Agregar pruebas unitarias verificando estado inicial `OnboardingUiState.Loading` antes de emitir preferencias y transición directa a `OnboardingUiState.Completed` sin pasar por `SelectCurrency` cuando ya existe moneda guardada en `app/src/test/kotlin/com/personal/financez/ui/onboarding/OnboardingViewModelTest.kt`

### Implementación para Historia de Usuario 3

- [X] T012 [US3] Auditar y confirmar que el arranque neutro y la navegación `popUpTo(NavRoutes.ONBOARDING) { inclusive = true }` no producen parpadeos ni retroceso al onboarding en `app/src/main/kotlin/com/personal/financez/ui/navigation/AppNavHost.kt` y `app/src/main/kotlin/com/personal/financez/ui/onboarding/OnboardingNavGraph.kt`

**Checkpoint**: Historias P1 (US1 y US3) completamente verificadas.

---

## Phase 5: Historia de Usuario 2 — Buscar y elegir una divisa fuera de la lista rápida (Prioridad: P2)

**Objetivo**: Permitir explorar y filtrar el catálogo completo de divisas con la moneda activa fijada arriba, sin jerga técnica `"404"`, y conservar la 6.ª moneda temporal en la lista rápida durante la sesión.

**Prueba Independiente**: Abrir el catálogo desde `"Buscar otra divisa"`, verificar moneda activa en primera posición, filtrar por nombre sin tildes y término inexistente (mensaje amigable sin `"404"`), seleccionar divisa externa y confirmar su permanencia como 6.ª opción al alternar hacia una moneda frecuente.

### Pruebas para Historia de Usuario 2

- [X] T013 [P] [US2] Agregar pruebas unitarias para `CurrencyLoader.filterAndOrderCurrencies` (moneda activa fijada primero, orden alfabético sin tildes, espacios y sin coincidencias) en `app/src/test/kotlin/com/personal/financez/core/utils/CurrencyCatalogTest.kt`
- [X] T014 [P] [US2] Agregar pruebas unitarias verificando que la 6.ª divisa externa (proveniente de `Locale` o catálogo) se conserva en `quickSelectionCurrencies` al seleccionar luego una de las 5 frecuentes en `app/src/test/kotlin/com/personal/financez/ui/onboarding/OnboardingViewModelTest.kt`

### Implementación para Historia de Usuario 2

- [X] T015 [P] [US2] Corregir el texto de `SearchTriggerField` a `"Buscar otra divisa"` y eliminar imports sin usar en `app/src/main/kotlin/com/personal/financez/ui/onboarding/components/SearchTriggerField.kt`
- [X] T016 [P] [US2] Actualizar `CurrencyCatalogSheet` para usar `CurrencyLoader.filterAndOrderCurrencies`, reemplazar el estado vacío `"404"` por mensaje amigable en español con ícono de búsqueda, mantener placeholder visible con búsqueda vacía, preservar `searchQuery` con `rememberSaveable` ante rotaciones (`FR-012`) y reiniciar el filtro al cerrar (`FR-009`) en `app/src/main/kotlin/com/personal/financez/ui/components/CurrencyCatalogSheet.kt`

**Checkpoint**: Todas las historias (US1, US3 y US2) integradas y comprobables independientemente.

---

## Phase 6: Pulido y Validación Transversal

**Propósito**: Limpieza final, verificación de tokens Material 3 y ejecución completa de pruebas.

- [X] T017 Limpiar imports sin usar en `app/src/main/kotlin/com/personal/financez/ui/components/CurrencyItem.kt` y verificar que todos los componentes modificados usan exclusivamente tokens de `MaterialTheme`
- [X] T018 Ejecutar `.\gradlew.bat testDebugUnitTest` para validar todas las suites unitarias y repasar los escenarios de `specs/001-onboarding-divisa-base/quickstart.md`
- [X] T019 Agregar el campo `"symbol"` a las 50 divisas en `app/src/main/assets/currencies.json`
- [X] T020 Extender `Currency.symbol`, `CurrencyLoader.getSymbolForCurrency`, `CurrencyLoader.parseCurrenciesJson` y `Long.formatMoney` para usar el símbolo propio de cada divisa en `app/src/main/kotlin/com/personal/financez/core/utils/CurrencyCatalog.kt`, `app/src/main/kotlin/com/personal/financez/core/utils/MoneyFormatter.kt`, `app/src/main/kotlin/com/personal/financez/ui/onboarding/components/SelectedCurrencyCard.kt` y `app/src/main/kotlin/com/personal/financez/ui/navigation/AppNavHost.kt`
- [X] T021 Ampliar pruebas unitarias de símbolos en `app/src/test/kotlin/com/personal/financez/core/utils/MoneyFormatterTest.kt` y `app/src/test/kotlin/com/personal/financez/core/utils/CurrencyCatalogTest.kt`
- [X] T022 Ejecutar `.\gradlew.bat testDebugUnitTest` tras la actualización de símbolos y verificar suite en verde
- [X] T023 Extender `Long.formatMoney` con `includeCurrencyCode: Boolean = true` en `app/src/main/kotlin/com/personal/financez/core/utils/MoneyFormatter.kt`
- [X] T024 Actualizar `SelectedCurrencyCard` para omitir el código ISO redundante (`includeCurrencyCode = false`) y evitar solapamiento con `"Formato de balance"` en `app/src/main/kotlin/com/personal/financez/ui/onboarding/components/SelectedCurrencyCard.kt`
- [X] T025 Ampliar `MoneyFormatterTest` para `includeCurrencyCode = false` (`COP`, `EUR`, `TWD`, `EGP`, `AED`) y verificar `.\gradlew.bat testDebugUnitTest` en verde
- [X] T026 Simplificar `Long.formatMoney` eliminando `includeCurrencyCode` y sufijo ISO, limpiar `SelectedCurrencyCard`, actualizar `MoneyFormatterTest` y registrar la decisión en `.specify/memory/constitution.md` (`v1.1.0`) y `AGENTS.md`
- [X] T027 Remover resolución por `Locale` y dejar `COP` como moneda inicial por defecto en `CurrencyCatalog.kt`, `OnboardingViewModel.kt`, pruebas unitarias y artefactos de `specs/001-onboarding-divisa-base/`

---

## Dependencias y Orden de Ejecución

### Dependencias por Fase

- **Setup (Phase 1)**: Sin dependencias; inicia de inmediato.
- **Foundational (Phase 2)**: Depende de Phase 1; bloquea todas las historias (`T002` y `T003` pueden ir en paralelo; `T004` depende de `T002`).
- **US1 (Phase 3)**, **US3 (Phase 4)** y **US2 (Phase 5)**: Dependen de Phase 2. Se ejecutan en orden de prioridad (`US1` → `US3` → `US2`).
- **Pulido (Phase 6)**: Depende de completar las historias deseadas.

### Orden dentro de cada Historia

- `T002` y `T004` establecen los contratos base en Phase 2; las pruebas unitarias de cada historia (`T005`, `T006`, `T011`, `T013`, `T014`) validan cada incremento antes de cerrar sus componentes e integración.

### Oportunidades de Ejecución en Paralelo

- Phase 2: `T003` en paralelo con `T002`.
- Phase 3 (US1): `T005`, `T006`, `T007` y `T008` en paralelo (archivos distintos).
- Phase 5 (US2): `T013`, `T014`, `T015` y `T016` en paralelo (archivos distintos).

---

## Ejemplos de Ejecución en Paralelo

```text
# US1 - Pruebas y componentes independientes en paralelo:
T005 [P] [US1] CurrencyCatalogTest.kt
T006 [P] [US1] OnboardingViewModelTest.kt
T007 [P] [US1] BrandHeader.kt
T008 [P] [US1] SelectedCurrencyCard.kt

# US2 - Pruebas y componentes UI en paralelo:
T013 [P] [US2] CurrencyCatalogTest.kt
T014 [P] [US2] OnboardingViewModelTest.kt
T015 [P] [US2] SearchTriggerField.kt
T016 [P] [US2] CurrencyCatalogSheet.kt
```

---

## Estrategia de Implementación

1. **MVP primero (`Phase 1` + `Phase 2` + `US1` + `US3`)**: Deja el flujo principal de bienvenida, formato oficial, protección contra doble envío y entrada directa posterior completamente operativos y testeados.
2. **Entrega incremental (`US2`)**: Agrega búsqueda y ordenamiento del catálogo sin jerga técnica y persistencia de la 6.ª moneda en sesión.
3. **Pulido (`Phase 6`)**: Limpieza de imports y validación completa con `.\gradlew.bat testDebugUnitTest`.

## Notas

- El desarrollador mantiene el control manual de ramas y commits (Principio VII de `.specify/memory/constitution.md`).
