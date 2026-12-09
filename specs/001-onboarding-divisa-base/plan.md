# Plan de Implementación: Selección Inicial de Moneda Base (Onboarding)

**Directorio de Feature**: `specs/001-onboarding-divisa-base` | **Fecha**: 2026-12-09 | **Spec**: [spec.md](spec.md)

**Entrada**: Especificación de funcionalidad en `specs/001-onboarding-divisa-base/spec.md`

## Resumen

Alinear la implementación existente del onboarding de moneda base con la especificación validada (`spec.md`): centralizar el estado de selección, la 6.ª moneda temporal, la protección contra doble envío y la recuperación de errores en `OnboardingViewModel` (iniciando en `Loading` para evitar parpadeos); resolver la moneda inicial según `Locale` con fallback a `COP` desde `core/utils/CurrencyCatalog.kt`; corregir la vista previa de formato en `SelectedCurrencyCard` usando `Long.formatMoney(..., showDecimalsAlways = true)`; fijar la moneda activa al inicio del catálogo y reemplazar el estado vacío `"404"` en `CurrencyCatalogSheet`; actualizar `BottomConfirmationBar` con texto contextual `"Continuar con <CÓDIGO>"` y estado deshabilitado durante guardado; y conservar el gesto pull-down del logo en `CurrencySelectionScreen`.

## Contexto Técnico

**Lenguaje/Versión**: Kotlin 2.0.21, JDK 23  
**Dependencias Principales**: Jetpack Compose + Material 3 (BOM 2024.10.01), Navigation Compose, DataStore Preferences 1.1.1  
**Almacenamiento**: DataStore Preferences (`base_currency`) + catálogo estático local `assets/currencies.json`  
**Pruebas**: JUnit 4 + Kotlin Coroutines Test (`.\gradlew.bat testDebugUnitTest`)  
**Plataforma Objetivo**: Android SDK 35 (`minSdk 26`)  
**Tipo de Proyecto**: Aplicación móvil Android nativa (Offline-First)  
**Metas de Rendimiento**: Filtrado y ordenamiento instantáneo offline (< 100 ms sobre 178 divisas)  
**Restricciones**: 100% offline, monousuario, idioma español, arquitectura OCP con inyección manual (`AppContainer`)  
**Alcance**: 1 feature (`ui/onboarding/`), utilidades puras (`core/utils/CurrencyCatalog.kt`) y 2 componentes compartidos retrocompatibles (`BottomConfirmationBar`, `CurrencyCatalogSheet`)

## Verificación de Constitución

*GATE: Evaluado antes de Fase 0 y reconfirmado después de Fase 1.*

| Principio | Estado | Notas |
|---|---|---|
| I. Local-First y Alcance del Producto | PASA | 100% offline con DataStore Preferences; artefactos y UI en español |
| II. Arquitectura Modular por Features (OCP) | PASA | `AppContainer` y `MainActivity` sin cambios; `OnboardingNavGraph` usa `viewModel { ... }` |
| III. Fronteras de Capas y Esquema | PASA | Lógica pura de `Locale` y ordenamiento en `core/utils/`; Room intacto |
| IV. Precisión Monetaria | PASA | Vista previa usa `125_000_000L.formatMoney(currency.code, showDecimalsAlways = true)` |
| V. Sistema de Diseño Material 3 Estricto | PASA* | Solo tokens `MaterialTheme.colorScheme` / `MaterialTheme.typography`; ver nota en Seguimiento de Complejidad |
| VI. Calidad, Pruebas Unitarias y Simplicidad | PASA | Incluye `CurrencyCatalogTest` nuevo y ampliación de `OnboardingViewModelTest` |
| VII. Control Manual de Git | PASA | Sin operaciones de escritura en Git |

## Estructura del Proyecto

### Documentación (esta feature)

```text
specs/001-onboarding-divisa-base/
├── spec.md                                # Especificación funcional validada
├── plan.md                                # Este archivo (/speckit-plan)
├── research.md                            # Decisiones técnicas (Fase 0)
├── data-model.md                          # Entidades y máquina de estados (Fase 1)
├── quickstart.md                          # Guía de verificación (Fase 1)
├── contracts/
│   └── onboarding-ui-contract.md          # Contratos internos entre capas (Fase 1)
└── checklists/
    └── requirements.md                    # Checklist de calidad de spec
```

### Código Fuente (raíz del repositorio)

```text
app/src/main/kotlin/com/personal/financez/
├── core/utils/
│   └── CurrencyCatalog.kt                 [MODIFICAR]
└── ui/
    ├── components/
    │   ├── BottomConfirmationBar.kt       [MODIFICAR]
    │   ├── CurrencyCatalogSheet.kt        [MODIFICAR]
    │   └── CurrencyItem.kt                [MODIFICAR]
    ├── navigation/
    │   └── AppNavHost.kt                  [AUDITAR]
    └── onboarding/
        ├── OnboardingViewModel.kt         [MODIFICAR]
        ├── OnboardingNavGraph.kt          [MODIFICAR]
        ├── CurrencySelectionScreen.kt     [MODIFICAR]
        └── components/
            ├── BrandHeader.kt             [MODIFICAR]
            ├── SelectedCurrencyCard.kt    [MODIFICAR]
            └── SearchTriggerField.kt      [MODIFICAR]

app/src/test/kotlin/com/personal/financez/
├── core/utils/
│   └── CurrencyCatalogTest.kt             [NUEVO]
└── ui/onboarding/
    └── OnboardingViewModelTest.kt         [MODIFICAR]
```

**Decisión de Estructura**: Se reutilizan los paquetes y componentes compartidos existentes sin introducir módulos, capas ni dependencias nuevas.

## Seguimiento de Complejidad

No existen violaciones no justificadas. **Nota sobre Principio V (`D1`):** por decisión explícita del usuario (`Q1: B`, `FR-004`), se conserva el gesto pull-down del logo en `CurrencySelectionScreen`, mientras todos los botones e ítems mantienen Material 3 estándar sin `tactileScale`.
