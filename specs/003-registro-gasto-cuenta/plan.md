# Plan de Implementación: Registro de Gasto en una Cuenta

**Directorio de Feature**: `specs/003-registro-gasto-cuenta` | **Fecha**: 2026-12-10 | **Spec**: [spec.md](spec.md)

**Entrada**: Especificación de funcionalidad en `specs/003-registro-gasto-cuenta/spec.md`

## Resumen

Implementar el registro de gastos en una cuenta bajo la arquitectura modular OCP de FinanceZ: añadir `MovementRepository` (`data/repository/MovementRepository.kt`) para persistir `AccountMovementEntity` (`AccountMovementType.GASTO`) y descontar el saldo de `AccountEntity` de forma atómica dentro de una transacción Room (sin migración de esquema, manteniendo `FinanceZDatabase` en `version = 1` y permitiendo saldos negativos dentro de los límites de `Long`); agregar `AmountValidators.validatePositiveAmountToCents` en `core/validations/` y `ExpenseDateUtils` en `core/utils/`; promover `BigAmountInput`, `FormItem` y `ThousandSeparatorVisualTransformation` a `ui/components/` ampliando `TextField` para nota multilínea; crear la nueva feature `ui/expense/` (`RegisterExpenseViewModel`, `RegisterExpenseScreen`, `RegisterExpenseNavGraph` y componentes `AccountSelectorField`, `AccountSelectorSheet`, `ExpenseDateField`) con retorno silencioso al panel principal; e integrar en `ui/dashboard/` el botón circular flotante extensible `QuickActionFabMenu` (visible solo con al menos 1 cuenta) junto al cálculo de composición/distribución porcentual exclusivamente sobre saldos positivos manteniendo estilo tipográfico neutro para saldos negativos.

## Contexto Técnico

**Lenguaje/Versión**: Kotlin 2.0.21, JDK 23  
**Dependencias Principales**: Jetpack Compose + Material 3 (BOM 2024.10.01), Navigation Compose, Room 2.6.1, DataStore Preferences 1.1.1  
**Almacenamiento**: Room (`accounts` y `account_movements` en `FinanceZDatabase` `version = 1`) + DataStore Preferences (`base_currency`)  
**Pruebas**: JUnit 4 + Kotlin Coroutines Test (`.\gradlew.bat testDebugUnitTest`)  
**Plataforma Objetivo**: Android SDK 35 (`minSdk 26`)  
**Tipo de Proyecto**: Aplicación móvil Android nativa (Offline-First)  
**Metas de Rendimiento**: Sanitización instantánea en memoria, transacción atómica en Room y actualización reactiva de saldos vía `Flow`  
**Restricciones**: 100% offline, monousuario, idioma español, moneda única de la cuenta en Historia #3, arquitectura OCP con inyección manual (`AppContainer`)  
**Alcance**: `core/utils/`, `core/validations/`, `data/repository/`, `ui/components/`, `ui/navigation/`, `ui/account/`, `ui/expense/` (nueva) y `ui/dashboard/`

## Verificación de Constitución

*GATE: Evaluado antes de Fase 0 y reconfirmado después de Fase 1.*

| Principio | Estado | Notas |
|---|---|---|
| I. Local-First y Propósito del Producto | PASA | 100% offline con Room + DataStore; prioriza registro diario sin fricción manteniendo trazabilidad 1:1 con cuentas y saldos negativos transparentes |
| II. Arquitectura Modular por Features (OCP) | PASA | `FinanceZApplication`, `AppContainer` y `MainActivity` sin cambios; `RegisterExpenseNavGraph` registrada en `AppNavHost` con `viewModel { ... }` |
| III. Fronteras de Capas y Esquema | PASA | Validaciones/fechas puras en `core/`; `FinanceZDatabase` permanece en `version = 1`; `DefaultMovementRepository` usa `runInTransaction` |
| IV. Precisión Monetaria | PASA | Montos en `Long` centavos, `Long.formatMoney()` sin sufijo ISO y código ISO separado; `ThousandSeparatorVisualTransformation` en `BigAmountInput` |
| V. Sistema de Diseño Material 3 Estricto | PASA | Solo tokens `MaterialTheme.colorScheme` / `MaterialTheme.typography`; saldos negativos con estilo tipográfico neutro; `QuickActionFabMenu` Material 3 estándar |
| VI. Calidad, Pruebas Unitarias y Simplicidad | PASA | Nuevas suites `ExpenseDateUtilsTest`, `MovementRepositoryTest`, `RegisterExpenseViewModelTest` y actualización de `AmountValidationTest`, `DashboardViewModelTest` y `ThousandSeparatorVisualTransformationTest` |
| VII. Control Manual de Git | PASA | Sin operaciones de escritura en Git |

## Estructura del Proyecto

### Documentación (esta feature)

```text
specs/003-registro-gasto-cuenta/
├── spec.md                                # Especificación funcional aclarada y validada
├── plan.md                                # Este archivo (/speckit-plan)
├── research.md                            # Decisiones técnicas (Fase 0)
├── data-model.md                          # Entidades, estados UI e invariantes (Fase 1)
├── quickstart.md                          # Guía de verificación (Fase 1)
├── contracts/
│   └── expense-registration-contract.md   # Contratos internos entre capas (Fase 1)
└── checklists/
    └── requirements.md                    # Checklist de calidad de spec
```

### Código Fuente (raíz del repositorio)

```text
app/src/main/kotlin/com/personal/financez/
├── core/
│   ├── utils/
│   │   └── ExpenseDateUtils.kt                   [NUEVO]
│   └── validations/
│       └── AmountValidators.kt                   [MODIFICAR]
├── data/
│   └── repository/
│       └── MovementRepository.kt                 [NUEVO]
└── ui/
    ├── components/
    │   ├── BigAmountInput.kt                     [MOVER desde ui/account/components/]
    │   ├── FormItem.kt                           [MOVER desde ui/account/components/]
    │   ├── ThousandSeparatorVisualTransformation.kt [MOVER desde ui/account/components/]
    │   └── TextField.kt                          [MODIFICAR]
    ├── navigation/
    │   ├── NavRoutes.kt                          [MODIFICAR]
    │   └── AppNavHost.kt                         [MODIFICAR]
    ├── account/
    │   └── CreateAccountScreen.kt                [MODIFICAR imports]
    ├── expense/
    │   ├── RegisterExpenseNavGraph.kt            [NUEVO]
    │   ├── RegisterExpenseScreen.kt              [NUEVO]
    │   ├── RegisterExpenseViewModel.kt           [NUEVO]
    │   └── components/
    │       ├── AccountSelectorField.kt           [NUEVO]
    │       ├── AccountSelectorSheet.kt           [NUEVO]
    │       └── ExpenseDateField.kt               [NUEVO]
    └── dashboard/
        ├── DashboardNavGraph.kt                  [MODIFICAR]
        ├── DashboardViewModel.kt                 [MODIFICAR]
        └── components/
            ├── AccountDistributionSection.kt     [MODIFICAR]
            ├── PatrimonyCompositionCard.kt       [MODIFICAR]
            └── QuickActionFabMenu.kt             [NUEVO]

app/src/test/kotlin/com/personal/financez/
├── core/
│   ├── utils/
│   │   └── ExpenseDateUtilsTest.kt               [NUEVO]
│   └── validations/
│       └── AmountValidationTest.kt               [MODIFICAR]
├── data/repository/
│   └── MovementRepositoryTest.kt                 [NUEVO]
└── ui/
    ├── components/
    │   └── ThousandSeparatorVisualTransformationTest.kt [MOVER desde ui/account/]
    ├── dashboard/
    │   └── DashboardViewModelTest.kt             [MODIFICAR]
    └── expense/
        └── RegisterExpenseViewModelTest.kt       [NUEVO]
```

**Decisión de Estructura**: Se promueven los componentes de formulario reutilizables a `ui/components/` y se aísla el registro de gastos en `ui/expense/` siguiendo el patrón `FeatureNavGraph` sin modificar `AppContainer` ni `FinanceZDatabase`.

## Seguimiento de Complejidad

No existen violaciones a la constitución ni excepciones pendientes de justificación.
