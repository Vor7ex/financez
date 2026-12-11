# Plan de Implementación: Historial y Filtro Temporal de Movimientos

**Rama / Directorio**: `specs/005-historial-filtro-movimientos` | **Fecha**: 2026-12-11 | **Spec**: [spec.md](./spec.md)
**Entrada**: Especificación validada y aclarada de la Historia de Usuario #5 (`005-historial-filtro-movimientos`).

## Resumen

Incorporar la sección `Movimientos` en la navegación principal (`Patrimonio | Movimientos | Cuentas`), una tarjeta compacta de resumen del mes actual en `Patrimonio` que navega a `Movimientos`, el resumen interactivo del período (`Ingresos`, `Gastos`, `Balance neto`) con filtro tocable por dirección, la navegación mensual `< Mes Año >`, la hoja de filtro temporal (atajos rápidos, `Fecha específica` y `Rango personalizado`), el listado cronológico agrupado por día y la hoja modal inferior de detalle en solo lectura.

## Contexto Técnico

- **Lenguaje / SDK**: Kotlin 2.0.21, JDK 23, Android SDK 35 (`minSdk 26`).
- **UI**: Jetpack Compose + Material 3 (BOM 2024.10.01), `ModalBottomSheet`, `DatePickerDialog` con `SelectableDates`, `HorizontalPager`, `LazyColumn`.
- **Estado**: `DashboardViewModel` + `StateFlow<DashboardUiState>` con `combine` / `flatMapLatest` sobre flujos de Room y DataStore.
- **Persistencia**: Room 2.6.1 (`AccountMovementDao` sobre tabla `account_movements` existente con índice en `timestamp`; **sin cambios de esquema ni migración**).
- **Inyección**: Manual desde `DashboardNavGraph` (`DefaultAccountRepository`, `DefaultMovementRepository`, `preferencesRepository`).
- **Pruebas**: JUnit 4 + Kotlin Coroutines Test (`.\gradlew.bat testDebugUnitTest`).

## Verificación de Constitución

- **I. Local-First y Propósito del Producto**: PASS — 100% offline, SQLite local, idioma español en artefactos y UI.
- **II. Arquitectura Modular por Features (OCP) e Inyección Manual**: PASS — `FinanceZApplication`, `AppContainer` y `MainActivity` permanecen intactos; `DashboardNavGraph` instancia `DefaultMovementRepository` y construye `DashboardViewModel` mediante DSL `viewModel { ... }`.
- **III. Fronteras de Capas y Código como Fuente de Verdad del Esquema**: PASS — Lógica pura de períodos, límites y agrupación en `core/utils/MovementPeriodUtils.kt`; consultas en `Daos.kt`; mediación en `MovementRepository.kt`.
- **IV. Precisión Monetaria y Manejo de Entradas Numéricas**: PASS — Montos en `Long` (centavos) y agregaciones en `BigInteger` sin desbordamiento; salida vía `Long.formatMoney()` / `BigInteger.formatMoney()`.
- **V. Sistema de Diseño Material 3 Estricto y Consistencia Visual**: PASS — Tokens exclusivamente de `MaterialTheme.colorScheme` (`primary` para ingresos, `tertiary` para gastos, `onSurface`/`onSurfaceVariant` neutro para balance negativo), `MaterialTheme.typography` y `MaterialTheme.shapes`/`CircleShape`; cero separadores ASCII, cero cápsulas coloreadas para metadatos, íconos en `FinanceZIcons.kt`, `LocalHapticFeedback` en interacciones clave.
- **VI. Calidad, Pruebas Unitarias y Simplicidad**: PASS — Pruebas unitarias en `core/utils/`, `data/repository/` y `ui/dashboard/` verificadas con `.\gradlew.bat testDebugUnitTest`.
- **VII. Control Manual de Git**: PASS — Los commits de cada etapa se ejecutan únicamente por instrucción explícita del usuario en esta sesión.

## Estructura de Archivos

### Nuevos
- `app/src/main/kotlin/com/personal/financez/core/utils/MovementPeriodUtils.kt`
- `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/MonthlyFlowSummaryCard.kt`
- `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/MovementsTabContent.kt`
- `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/MovementFilterSheet.kt`
- `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/MovementDetailSheet.kt`
- `app/src/test/kotlin/com/personal/financez/core/utils/MovementPeriodUtilsTest.kt`

### Modificados
- `app/src/main/kotlin/com/personal/financez/data/local/Daos.kt`
- `app/src/main/kotlin/com/personal/financez/data/repository/MovementRepository.kt`
- `app/src/main/kotlin/com/personal/financez/ui/components/FinanceZIcons.kt`
- `app/src/main/kotlin/com/personal/financez/ui/dashboard/DashboardViewModel.kt`
- `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/DashboardTopBar.kt`
- `app/src/main/kotlin/com/personal/financez/ui/dashboard/DashboardNavGraph.kt`
- `app/src/test/kotlin/com/personal/financez/data/repository/MovementRepositoryTest.kt`
- `app/src/test/kotlin/com/personal/financez/ui/dashboard/DashboardViewModelTest.kt`
- `docs/BACKLOG.md`
