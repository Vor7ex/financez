# Constitución de FinanceZ

## Principios Fundamentales

### I. Local-First y Propósito del Producto
Aplicación Android nativa 100% offline y privada (SQLite con Room + DataStore Preferences). Monousuario, sin autenticación, sin red, sin telemetría ni sincronización en la nube. Su propósito principal es facilitar el registro diario y mensual de flujos reales (gastos e ingresos) con baja fricción, complementado con la trazabilidad del patrimonio que el usuario decida registrar, sin presupuestos restrictivos ni la obligación de registrar la totalidad del patrimonio previamente (las cuentas pueden reflejar saldos negativos de forma transparente cuando las salidas superan los fondos registrados). Idioma español en la interfaz de usuario y en todos los artefactos de Spec Kit (`spec.md`, `plan.md`, `tasks.md`), manteniendo identificadores de código en inglés/Kotlin según las convenciones existentes.

### II. Arquitectura Modular por Features (OCP) e Inyección Manual
Principio Abierto/Cerrado estricto: `FinanceZApplication` permanece cerrado (solo inicializa `AppContainer`), `AppContainer` es inmutable exponiendo únicamente `context`, `database` y `preferencesRepository` (sin librerías externas de DI), `MainActivity` es un host pasivo que monta `AppNavHost(app.container)`, y cada feature encapsula su navegación mediante `FeatureNavGraph` registrada declarativamente en `AppNavHost`. Los ViewModels se construyen con el DSL Compose `viewModel { ... }` (prohibidas factories manuales con casts `as T`).

### III. Fronteras de Capas y Código como Fuente de Verdad del Esquema
- `core/utils/` y `core/validations/`: utilidades y validaciones puras, deterministas y libres de dependencias de UI o Android framework.
- `data/local/`: persistencia consolidada en `Entities.kt`, `Daos.kt` y `FinanceZDatabase.kt`. Estas clases son la única fuente de verdad del esquema SQLite (no se mantienen documentos estáticos duplicados de ERD/esquema). Toda evolución del esquema debe incrementar `version` en `FinanceZDatabase` e incluir migración explícita sin pérdida de datos locales.
- `data/repository/`: capa mediadora entre `data/local`/DataStore y los ViewModels; cada feature instancia sus repositorios a partir de los DAOs expuestos por `AppContainer.database`.
- `ui/`: gestión de estado reactivo con `ViewModel` + `StateFlow<UiState>`, pantallas descompuestas en `ui/<feature>/components/` y componentes reutilizables globales en `ui/components/`.

### IV. Precisión Monetaria y Manejo de Entradas Numéricas
Todo monto o saldo monetario se almacena y opera como entero `Long` en centavos (prohibido `Float` o `Double` para representar dinero). El formateo de salida usa `Long.formatMoney()`, el cual presenta únicamente signo, símbolo propio de la divisa y monto numérico (sin incluir sufijo de código ISO); la identificación de la divisa (código ISO o etiqueta) se muestra como elemento visual separado en las pantallas y tarjetas con contexto multimoneda. En entradas numéricas, el `ViewModel` conserva el texto crudo introducido por el usuario y el formateo visual (separadores de miles, coma decimal) se delega estrictamente a `VisualTransformation` en Compose (`ThousandSeparatorVisualTransformation`) para evitar desfasajes del cursor.

### V. Sistema de Diseño Material 3 Estricto y Consistencia Visual
La única fuente de verdad de tokens visuales es `ui/theme/` (`Color.kt`, `Type.kt`, `Shape.kt`, `Theme.kt`). Todos los colores, estilos tipográficos y radios provienen exclusivamente de `MaterialTheme.colorScheme`, `MaterialTheme.typography` (Creato Display restringida a 3 pesos reales: `Normal`, `Medium`, `Bold`) y `MaterialTheme.shapes` o `CircleShape`; prohibidas constantes directas de color, fuente o `RoundedCornerShape` arbitrarios en pantallas y componentes nuevos. La jerarquía visual se construye por escalones tonales sobre fondo oscuro (sin bordes `1.dp` en reposo) y saldos negativos en tinta neutra (sin rojo de alarma). Quedan prohibidos: badges/pills de colores para metadatos, caracteres ASCII como separadores de layout (`·`, `-`, `•`; se usa composición nativa en Jetpack Compose, siendo las banderas de divisa la única excepción) y textos que filtren reglas internas de negocio a la UI (como `"(opcional)"` o ayudas redundantes). Los formularios siguen el patrón unificado de `ui/components/FormComponents.kt` con errores subrayados en `colors.error` + ícono triangular `!` (`FormErrorMessage`), respuesta háptica en interacciones clave y retroalimentación inmediata al pulsar botones de envío con campos incompletos. Los íconos vectoriales se centralizan en `ui/components/FinanceZIcons.kt`, la navegación del Dashboard permanece escalable a múltiples secciones separada del botón `+` central, y se mantiene `clearFocusOnTap()` sin animaciones táctiles elásticas custom (`tactileScale`). La referencia operativa de bloques reutilizables vive en `docs/DESIGN_SYSTEM.md`.

### VI. Calidad, Pruebas Unitarias y Simplicidad
Toda nueva lógica en `core/`, `data/repository/` y `ViewModel` requiere pruebas unitarias con JUnit 4 + Kotlin Coroutines Test. Ninguna tarea de implementación se considera completa hasta que `.\gradlew.bat testDebugUnitTest` pase en verde. Se favorece la solución más simple que cumple la especificación, evitando abstracciones especulativas.

### VII. Control Manual de Git
La creación de ramas, commits, merges y pushes es responsabilidad exclusiva del desarrollador. Los agentes y flujos de Spec Kit nunca ejecutan operaciones de escritura en Git automáticamente.

## Stack Tecnológico y Restricciones de Plataforma
- **Lenguaje y SDK:** Kotlin 2.0.21, JDK 23, Android SDK 35 (`minSdk 26`).
- **UI:** Jetpack Compose + Material 3 (BOM 2024.10.01).
- **Estado:** `ViewModel` + `StateFlow<UiState>`.
- **Persistencia:** Room 2.6.1, DataStore Preferences 1.1.1.
- **Navegación:** Navigation Compose (`FeatureNavGraph` + `AppNavHost`).
- **Build y pruebas:** Gradle 8.11.1 (`.\gradlew.bat`), JUnit 4 + Kotlin Coroutines Test.

## Flujo Spec-Driven (Spec Kit)
- Toda funcionalidad nueva se gestiona bajo `specs/NNN-<feature>/` usando los comandos `/speckit-*` instalados para Antigravity.
- Las reglas de negocio específicas de cada dominio se definen dentro de su respectivo `spec.md`, nunca en esta constitución.
- Las funcionalidades existentes pueden auditarse y formalizarse con Spec Kit para corregir vacíos de diseño, casos borde o deuda funcional, prevaleciendo la especificación aprobada sobre la implementación previa.
- Carril corto (`/speckit-specify` → `/speckit-plan` → `/speckit-tasks` → `/speckit-implement` → `/speckit-converge`) para cambios acotados; carril completo añadiendo `/speckit-clarify`, `/speckit-checklist` y `/speckit-analyze` para funcionalidades con lógica compleja.

## Gobernanza
- Esta constitución prevalece sobre decisiones ad-hoc durante `/speckit-plan`, `/speckit-analyze`, `/speckit-implement` y `/speckit-converge`.
- Cualquier enmienda requiere aprobación explícita del desarrollador y actualización de versión semántica (`MAJOR` cambios incompatibles de principios, `MINOR` nuevos principios o ampliaciones materiales, `PATCH` aclaraciones o redacción).
- `AGENTS.md` actúa como guía operativa complementaria alineada con esta constitución.

**Version**: 1.3.0 | **Ratified**: 2026-12-09 | **Last Amended**: 2026-12-10
