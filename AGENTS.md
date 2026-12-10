# Guía para Agentes — FinanceZ

## 1. Contexto del Producto
FinanceZ es una aplicación móvil Android nativa orientada principalmente al registro diario y mensual de gastos e ingresos reales con baja fricción, complementado con trazabilidad del patrimonio que el usuario decida registrar (sin presupuestos restrictivos).

### Pilares Fundamentales
- **Local-First:** 100% manual y privada en SQLite (Room). Sin red ni telemetría.
- **Flujo Diario sin Fricción y Visibilidad Patrimonial:** Registro exacto de gastos e ingresos cotidianos sin exigir cargar la totalidad del patrimonio previamente; se permiten saldos negativos en cuentas de forma transparente cuando una salida supera el saldo registrado.
- **Estética:** Neobanco minimalista (Dark Khaki, Hunter Green, Ocean Mist, Frosted Mint).

## 2. Decisiones Caras y Alcance
- **Multi-tenant / Roles:** Monousuario local, sin autenticación.
- **Offline:** 100% Offline estricto.
- **Multimoneda:** Moneda base en onboarding; secundarias con TRM manual.
- **Idioma:** Español.

## 3. Stack Tecnológico
- Kotlin 2.0.21, JDK 23 (Android SDK 35, minSdk 26).
- UI: Jetpack Compose + Material 3 (BOM 2024.10.01).
- Estado: `ViewModel` + `StateFlow<UiState>`.
- Persistencia: Room 2.6.1, DataStore Preferences 1.1.1.
- DI: Inyección manual (`AppContainer`).
- Build: Gradle 8.11.1 (`.\gradlew.bat`).

## 4. Convenciones de Desarrollo
- Persistencia exclusiva en `data/local/` (`Entities.kt`, `Daos.kt`, `FinanceZDatabase.kt`).
- Catálogo estático de divisas en `core/utils/CurrencyCatalog.kt`.
- Repositorios en `data/repository/`: median entre `data/local`/DataStore y los ViewModels.
- Validaciones puras en `core/validations/`: texto, montos y porcentajes sin dependencias de UI ni Android framework.
- Utilidades puras (texto, matemáticas, divisas) en `core/utils/`. Cero dependencias de UI.
- Dinero en enteros (`Long` en centavos). Formato visual vía `Long.formatMoney()` (solo signo, símbolo propio de la divisa y monto, sin sufijo ISO; el código de divisa se muestra como etiqueta/elemento separado en pantalla).
- Inputs numéricos: el estado (`ViewModel`) almacena el texto crudo del usuario; el formateo visual (puntos de miles, coma decimal) se delega estrictamente a `VisualTransformation` en Compose (`ThousandSeparatorVisualTransformation`) para evitar desfasajes en el cursor.
- UI: Solo colores de `MaterialTheme.colorScheme` y tipografía de `MaterialTheme.typography` (Creato Display). Cero constantes directas.
- Micro-interacciones e interactividad: Material 3 estándar (ripples, tonal elevation) y deselección/limpieza de foco global al tocar fuera (`clearFocusOnTap()`). Sin animaciones táctiles elásticas custom (`tactileScale`).
- Componentes compartidos globales en `ui/components/` (`CurrencyCatalogSheet`, `CurrencyCodeFlag`, `CurrencyItem`, `PillSelector`, `TextField`, `TopBar`). Componentes locales de feature en su respectivo `ui/<feature>/components/`.
- Modularidad: Pantallas descompuestas en `components/`.

## 5. Arquitectura de Features (OCP)
- **`FinanceZApplication` cerrado:** Solo inicializa `AppContainer`.
- **`AppContainer` inmutable:** Solo expone `context`, `database` y `preferencesRepository`. Las features construyen sus repositorios con los DAOs.
- **`FeatureNavGraph`:** Cada feature orquesta y registra sus rutas en `NavGraphBuilder`.
- **ViewModels:** DSL Compose `viewModel { ... }` (cero factories manuales con `as T`).
- **`MainActivity` pasivo:** Host de ~20 líneas que solo monta `AppNavHost(app.container)`.
- **`AppNavHost`:** Registro declarativo de features en una lista.

## 6. Metodología Spec-Driven (Spec Kit)
- **Constitución:** `.specify/memory/constitution.md` gobierna la planificación y el análisis arquitectónico; las reglas de negocio específicas viven en cada `specs/NNN-<feature>/spec.md`.
- **Flujo de skills:** `/speckit-specify`, `/speckit-clarify`, `/speckit-plan`, `/speckit-checklist`, `/speckit-tasks`, `/speckit-analyze`, `/speckit-implement`, `/speckit-converge`.
- **Esquema de BD:** `data/local/` (`Entities.kt`, `Daos.kt`, `FinanceZDatabase.kt`) es la única fuente de verdad (no duplicar en `docs/`).
- **Control manual de Git:** El desarrollador gestiona ramas y commits manualmente.
