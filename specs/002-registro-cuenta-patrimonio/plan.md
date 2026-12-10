# Plan de Implementación: Registro de Cuenta con Saldo Inicial y Panel Principal

**Directorio de Feature**: `specs/002-registro-cuenta-patrimonio` | **Fecha**: 2026-12-09 | **Spec**: [spec.md](spec.md)

**Entrada**: Especificación de funcionalidad en `specs/002-registro-cuenta-patrimonio/spec.md`

## Resumen

Alinear e integrar la creación de cuentas y el panel principal con la especificación validada de la Historia 002: limitar el formulario a los campos generales (`name`, `type`, `balanceInput`) asociados a la moneda base no editable (conservando `CurrencyCatalogSheet` y `CurrencyCodeFlag` en `ui/components/` para la futura Historia #7); eliminar la obligatoriedad de `institutionId` en `DefaultAccountRepository` y ordenar `AccountDao.observeAll()` con `COLLATE NOCASE`; añadir sanitización en vivo en `AmountValidators`, teclado decimal y símbolo de moneda en `BigAmountInput`, validación al perder el foco (`onBlur`) con botón `"Crear cuenta"` deshabilitado hasta validez, prevención de doble envío y retorno automático en `CreateAccountNavGraph`; corregir `DashboardViewModel` y `DashboardNavGraph` para filtrar el patrimonio por moneda base, distinguir `Empty` de saldo `$ 0`, preservar `selectedTab` en `Empty`, mostrar el código ISO separado en `NetWorthHeroCard` y `AccountCard`, unificar `"BANCARIA"` / `"EFECTIVO"` y dejar `SettingsGearButton` visible pero deshabilitado.

## Contexto Técnico

**Lenguaje/Versión**: Kotlin 2.0.21, JDK 23  
**Dependencias Principales**: Jetpack Compose + Material 3 (BOM 2024.10.01), Navigation Compose, Room 2.6.1, DataStore Preferences 1.1.1  
**Almacenamiento**: Room (`accounts` en `FinanceZDatabase` `version = 1`) + DataStore Preferences (`base_currency`)  
**Pruebas**: JUnit 4 + Kotlin Coroutines Test (`.\gradlew.bat testDebugUnitTest`)  
**Plataforma Objetivo**: Android SDK 35 (`minSdk 26`)  
**Tipo de Proyecto**: Aplicación móvil Android nativa (Offline-First)  
**Metas de Rendimiento**: Validación/sanitización instantánea en memoria y actualización reactiva de Room vía `Flow`  
**Restricciones**: 100% offline, monousuario, idioma español, moneda base única en Historia 002, arquitectura OCP con inyección manual (`AppContainer`)  
**Alcance**: 2 features (`ui/account/`, `ui/dashboard/`), `core/validations/AmountValidators.kt`, `data/local/Daos.kt` y `data/repository/AccountRepository.kt`

## Verificación de Constitución

*GATE: Evaluado antes de Fase 0 y reconfirmado después de Fase 1.*

| Principio | Estado | Notas |
|---|---|---|
| I. Local-First y Alcance del Producto | PASA | 100% offline con Room + DataStore; artefactos y UI en español |
| II. Arquitectura Modular por Features (OCP) | PASA | `AppContainer` y `MainActivity` sin cambios; `CreateAccountNavGraph` y `DashboardNavGraph` usan `viewModel { ... }` |
| III. Fronteras de Capas y Esquema | PASA | Sanitización pura en `core/validations/`; esquema Room `version = 1` intacto |
| IV. Precisión Monetaria | PASA | Saldos en `Long` centavos, `Long.formatMoney()` sin sufijo ISO y código ISO separado en tarjetas; `ThousandSeparatorVisualTransformation` en `BigAmountInput` |
| V. Sistema de Diseño Material 3 Estricto | PASA | Solo tokens `MaterialTheme.colorScheme` / `MaterialTheme.typography`; `SettingsGearButton` usa estado deshabilitado estándar |
| VI. Calidad, Pruebas Unitarias y Simplicidad | PASA | Incluye `ThousandSeparatorVisualTransformationTest` nuevo y actualización de suites en `core/`, `data/repository/` y `ui/` |
| VII. Control Manual de Git | PASA | Sin operaciones de escritura en Git |

## Estructura del Proyecto

### Documentación (esta feature)

```text
specs/002-registro-cuenta-patrimonio/
├── spec.md                                # Especificación funcional validada
├── plan.md                                # Este archivo (/speckit-plan)
├── research.md                            # Decisiones técnicas (Fase 0)
├── data-model.md                          # Entidades y máquina de estados (Fase 1)
├── quickstart.md                          # Guía de verificación (Fase 1)
├── contracts/
│   └── account-dashboard-contract.md      # Contratos internos entre capas (Fase 1)
└── checklists/
    └── requirements.md                    # Checklist de calidad de spec
```

### Código Fuente (raíz del repositorio)

```text
app/src/main/kotlin/com/personal/financez/
├── core/validations/
│   └── AmountValidators.kt                [MODIFICAR]
├── data/
│   ├── local/Daos.kt                      [MODIFICAR]
│   └── repository/AccountRepository.kt    [MODIFICAR]
└── ui/
    ├── components/
    │   ├── CurrencyCatalogSheet.kt        [CONSERVAR]
    │   └── CurrencyCodeFlag.kt            [CONSERVAR]
    ├── account/
    │   ├── CreateAccountViewModel.kt      [MODIFICAR]
    │   ├── CreateAccountScreen.kt         [MODIFICAR]
    │   ├── CreateAccountNavGraph.kt       [MODIFICAR]
    │   └── components/
    │       ├── BigAmountInput.kt          [MODIFICAR]
    │       └── ThousandSeparatorVisualTransformation.kt [VERIFICAR]
    └── dashboard/
        ├── DashboardViewModel.kt          [MODIFICAR]
        ├── DashboardNavGraph.kt           [MODIFICAR]
        └── components/
            ├── AccountCard.kt             [MODIFICAR]
            ├── NetWorthHeroCard.kt        [MODIFICAR]
            ├── DashboardTopBar.kt         [MODIFICAR]
            └── SettingsGearButton.kt      [MODIFICAR]

app/src/test/kotlin/com/personal/financez/
├── core/validations/
│   └── AmountValidationTest.kt            [MODIFICAR]
├── data/repository/
│   └── AccountRepositoryTest.kt           [MODIFICAR]
└── ui/
    ├── account/
    │   ├── CreateAccountViewModelTest.kt  [MODIFICAR]
    │   └── ThousandSeparatorVisualTransformationTest.kt [NUEVO]
    └── dashboard/
        └── DashboardViewModelTest.kt      [MODIFICAR]
```

**Decisión de Estructura**: Se reutilizan las features y componentes compartidos existentes sin introducir módulos, capas ni dependencias nuevas.

## Seguimiento de Complejidad

No existen violaciones a la constitución ni excepciones pendientes de justificación.
