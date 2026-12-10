# Plan de Implementación: Registro de Ingreso en una Cuenta

**Directorio de Feature**: `specs/004-registro-ingreso-cuenta` | **Rama**: `004-registro-ingreso-cuenta` | **Fecha**: 2026-12-10 | **Spec**: [spec.md](spec.md)

**Entrada**: Especificación de funcionalidad en `specs/004-registro-ingreso-cuenta/spec.md`

## Resumen

Implementar el registro de ingresos en una cuenta bajo la arquitectura modular OCP de FinanceZ: extender `MovementRepository` (`data/repository/MovementRepository.kt`) con `registerIncome` para persistir `AccountMovementEntity` (`AccountMovementType.INGRESO`) y sumar el monto al saldo de `AccountEntity` de forma atómica dentro de una transacción Room (sin migración de esquema, manteniendo `FinanceZDatabase` en `version = 1` y protegiendo contra desbordamiento superior `Long.MAX_VALUE`); renombrar `ExpenseDateUtils` a `MovementDateUtils` en `core/utils/` y promover `AccountSelectorField`, `AccountSelectorSheet` y `MovementDateField` a `ui/components/`; definir los tokens `ExpenseAmber` / `OnExpenseDark` (`tertiary` / `onTertiary`) en `ui/theme/` para diferenciar ingresos (verde protagonista `primary` + ícono `Income` `↙`) de gastos (ámbar/coral sutil `tertiary` + ícono `Expense` `↗`) en `DashboardQuickActionMenu` (ordenado con `"Registrar gasto"` abajo cerca del pulgar y `"Registrar ingreso"` arriba) y en `AmountInputStage` (con `accentColor` y `directionPrefix` opcionales), manteniendo tinta neutra en saldos negativos; y crear la feature dedicada `ui/income/` (`RegisterIncomeViewModel`, `RegisterIncomeScreen`, `RegisterIncomeNavGraph`) registrada en `AppNavHost` con retorno silencioso al panel principal.

## Contexto Técnico

**Lenguaje/Versión**: Kotlin 2.0.21, JDK 23  
**Dependencias Principales**: Jetpack Compose + Material 3 (BOM 2024.10.01), Navigation Compose, Room 2.6.1, DataStore Preferences 1.1.1  
**Almacenamiento**: Room (`accounts` y `account_movements` en `FinanceZDatabase` `version = 1`) + DataStore Preferences (`base_currency`)  
**Pruebas**: JUnit 4 + Kotlin Coroutines Test (`.\gradlew.bat testDebugUnitTest`)  
**Plataforma Objetivo**: Android SDK 35 (`minSdk 26`)  
**Tipo de Proyecto**: Aplicación móvil Android nativa (Offline-First)  
**Metas de Rendimiento**: Sanitización instantánea en memoria, transacción atómica en Room y actualización reactiva de saldos vía `Flow`  
**Restricciones**: 100% offline, monousuario, idioma español, moneda única de la cuenta en Historia #4, arquitectura OCP con inyección manual (`AppContainer`)  
**Alcance**: `core/utils/`, `data/repository/`, `ui/theme/`, `ui/components/`, `ui/navigation/`, `ui/expense/`, `ui/income/` (nueva), `ui/dashboard/` y `docs/DESIGN_SYSTEM.md`

## Verificación de Constitución

*GATE: Evaluado antes de Fase 0 y reconfirmado después de Fase 1.*

| Principio | Estado | Notas |
|---|---|---|
| I. Local-First y Propósito del Producto | PASA | 100% offline con Room + DataStore; facilita el registro de entradas reales sin fricción manteniendo trazabilidad 1:1 con cuentas |
| II. Arquitectura Modular por Features (OCP) | PASA | `FinanceZApplication`, `AppContainer` y `MainActivity` sin cambios; `RegisterIncomeNavGraph` registrada en `AppNavHost` con `viewModel { ... }` |
| III. Fronteras de Capas y Esquema | PASA | `MovementDateUtils` puro en `core/utils/`; `FinanceZDatabase` permanece en `version = 1`; `DefaultMovementRepository.registerIncome` usa `runInTransaction` |
| IV. Precisión Monetaria | PASA | Montos en `Long` centavos, `Long.formatMoney()` sin sufijo ISO y código ISO separado; `ThousandSeparatorVisualTransformation` en `AmountInputStage` |
| V. Sistema de Diseño Material 3 Estricto | PASA | Tokens `ExpenseAmber`/`OnExpenseDark` definidos exclusivamente en `Color.kt`/`Theme.kt` (`tertiary`); íconos en `FinanceZIcons.kt`; saldos negativos en tinta neutra; `FormComponents.kt` |
| VI. Calidad, Pruebas Unitarias y Simplicidad | PASA | Nuevas suites `RegisterIncomeViewModelTest`, `MovementDateUtilsTest`, ampliación de `MovementRepositoryTest`, `DashboardViewModelTest` y `RegisterExpenseViewModelTest` |
| VII. Control Manual de Git | PASA | Sin operaciones de escritura en Git |

## Estructura del Proyecto

### Documentación (esta feature)

```text
specs/004-registro-ingreso-cuenta/
├── spec.md                                # Especificación funcional aclarada y validada
├── plan.md                                # Este archivo (/speckit-plan)
├── research.md                            # Decisiones técnicas (Fase 0)
├── data-model.md                          # Entidades, estados UI e invariantes (Fase 1)
├── quickstart.md                          # Guía de verificación (Fase 1)
├── contracts/
│   └── income-registration-contract.md    # Contratos internos entre capas (Fase 1)
└── checklists/
    └── requirements.md                    # Checklist de calidad de spec
```

### Código Fuente y Documentación Operativa (raíz del repositorio)

```text
docs/
└── DESIGN_SYSTEM.md                                  [MODIFICAR]

app/src/main/kotlin/com/personal/financez/
├── core/
│   └── utils/
│       └── MovementDateUtils.kt                      [RENOMBRAR desde ExpenseDateUtils.kt]
├── data/
│   └── repository/
│       └── MovementRepository.kt                     [MODIFICAR]
└── ui/
    ├── theme/
    │   ├── Color.kt                                  [MODIFICAR]
    │   └── Theme.kt                                  [MODIFICAR]
    ├── components/
    │   ├── AccountSelectorField.kt                   [MOVER desde ui/expense/components/]
    │   ├── AccountSelectorSheet.kt                   [MOVER desde ui/expense/components/]
    │   ├── MovementDateField.kt                      [MOVER/RENOMBRAR desde ui/expense/components/ExpenseDateField.kt]
    │   ├── FinanceZIcons.kt                          [MODIFICAR]
    │   └── FormComponents.kt                         [MODIFICAR]
    ├── navigation/
    │   ├── NavRoutes.kt                              [MODIFICAR]
    │   └── AppNavHost.kt                             [MODIFICAR]
    ├── expense/
    │   ├── RegisterExpenseScreen.kt                  [MODIFICAR]
    │   └── RegisterExpenseViewModel.kt               [MODIFICAR]
    ├── income/
    │   ├── RegisterIncomeNavGraph.kt                 [NUEVO]
    │   ├── RegisterIncomeScreen.kt                   [NUEVO]
    │   └── RegisterIncomeViewModel.kt                [NUEVO]
    └── dashboard/
        ├── DashboardNavGraph.kt                      [MODIFICAR]
        └── components/
            └── DashboardQuickActionMenu.kt           [MODIFICAR]

app/src/test/kotlin/com/personal/financez/
├── core/
│   └── utils/
│       └── MovementDateUtilsTest.kt                  [RENOMBRAR desde ExpenseDateUtilsTest.kt]
├── data/repository/
│   └── MovementRepositoryTest.kt                     [MODIFICAR]
└── ui/
    ├── dashboard/
    │   └── DashboardViewModelTest.kt                 [MODIFICAR]
    ├── expense/
    │   └── RegisterExpenseViewModelTest.kt           [MODIFICAR]
    └── income/
        └── RegisterIncomeViewModelTest.kt            [NUEVO]
```

**Decisión de Estructura**: Se promueven los selectores de cuenta y fecha a `ui/components/`, se generaliza `MovementDateUtils` en `core/utils/`, se centralizan los tokens cromáticos en `ui/theme/` y se aísla el registro de ingresos en `ui/income/` siguiendo el patrón `FeatureNavGraph` sin modificar `AppContainer` ni `FinanceZDatabase`.

## Seguimiento de Complejidad

No existen violaciones a la constitución ni excepciones pendientes de justificación.
