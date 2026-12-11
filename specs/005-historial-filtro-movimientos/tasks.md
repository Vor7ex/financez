# Tareas de Implementación: Historial y Filtro Temporal de Movimientos

**Entrada**: Documentos de diseño en `specs/005-historial-filtro-movimientos/` (`plan.md`, `spec.md`, `research.md`, `data-model.md`, `contracts/movements-history-contract.md`).

## Fase 1: Setup (Íconos y Base Visual)

- [ ] T001 Añadir íconos vectoriales `Calendar`, `Filter` y `Note` en `app/src/main/kotlin/com/personal/financez/ui/components/FinanceZIcons.kt`

---

## Fase 2: Foundational (Core, DAO y Repositorio)

- [ ] T002 Crear modelos `MovementPeriodFilter`, `MovementDirectionFilter`, `PeriodBounds`, `MovementPeriodSummary`, `MovementListItem` y `MovementDayGroup` junto con utilidades puras de límites inclusivos, navegación mensual, validación de rango, etiquetas en español y agrupación por día en `app/src/main/kotlin/com/personal/financez/core/utils/MovementPeriodUtils.kt` (ver `data-model.md`)
- [ ] T003 Actualizar `AccountMovementDao.observeBetween` (`ORDER BY timestamp DESC, id DESC`) y añadir `observeTotalCount()` en `app/src/main/kotlin/com/personal/financez/data/local/Daos.kt`
- [ ] T004 Añadir `observeMovementsBetween(startTime, endTime)` y `observeTotalMovementCount()` en `app/src/main/kotlin/com/personal/financez/data/repository/MovementRepository.kt`
- [ ] T005 [P] Crear pruebas unitarias de períodos, límites inclusivos, navegación, validación y agrupación en `app/src/test/kotlin/com/personal/financez/core/utils/MovementPeriodUtilsTest.kt`
- [ ] T006 [P] Ampliar pruebas de observación por rango y conteo total en `app/src/test/kotlin/com/personal/financez/data/repository/MovementRepositoryTest.kt`

---

## Fase 3: Historia de Usuario 1 — Consultar historial cronológico, resumen del período y acceso desde `Patrimonio` (P1) 🎯 MVP

**Meta**: Navegación `Patrimonio | Movimientos | Cuentas`, tarjeta compacta mensual en `Patrimonio`, resumen del período con filtro tocable (`Ingresos`/`Gastos`), listado agrupado por día y hoja modal de detalle en solo lectura.

- [ ] T007 [US1] Ampliar `DashboardTab` con `MOVIMIENTOS` (orden `PATRIMONIO`, `MOVIMIENTOS`, `CUENTAS`), añadir `currentMonthSummary` y `movementsState` (`MovementsTabState`) en `DashboardUiState.Success`, e implementar `toggleDirectionFilter` en `app/src/main/kotlin/com/personal/financez/ui/dashboard/DashboardViewModel.kt`
- [ ] T008 [P] [US1] Mapear `DashboardTab.MOVIMIENTOS -> "Movimientos"` en `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/DashboardTopBar.kt`
- [ ] T009 [P] [US1] Crear tarjeta compacta de resumen del mes actual (`MonthlyFlowSummaryCard`) para `Patrimonio` en `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/MonthlyFlowSummaryCard.kt`
- [ ] T010 [P] [US1] Crear hoja modal inferior de detalle en solo lectura (`MovementDetailSheet`) en `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/MovementDetailSheet.kt`
- [ ] T011 [US1] Crear `MovementsTabContent` con resumen interactivo tocable y listado agrupado por día con indicador sutil de nota en `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/MovementsTabContent.kt`
- [ ] T012 [US1] Cablear `DefaultMovementRepository`, `MonthlyFlowSummaryCard`, pestaña `DashboardTab.MOVIMIENTOS` y `MovementDetailSheet` en `app/src/main/kotlin/com/personal/financez/ui/dashboard/DashboardNavGraph.kt`
- [ ] T013 [US1] Actualizar `app/src/test/kotlin/com/personal/financez/ui/dashboard/DashboardViewModelTest.kt` con fake `MovementRepository` y pruebas de resumen mensual, listado agrupado y filtro tocable de dirección

---

## Fase 4: Historia de Usuario 2 — Filtrar movimientos por mes, atajos rápidos, fecha específica o rango personalizado (P1)

**Meta**: Cabecera `< Mes Año >`, botón de filtro, hoja modal con atajos rápidos (`Hoy`, `Últimos 7 días`, `Este mes`, `Mes anterior`), `Fecha específica`, `Rango personalizado` y acción rápida para restablecer al mes actual.

- [ ] T014 [US2] Añadir `selectPreviousMonth`, `selectNextMonth`, `applyPeriodFilter` y `resetToCurrentMonth` en `app/src/main/kotlin/com/personal/financez/ui/dashboard/DashboardViewModel.kt`
- [ ] T015 [P] [US2] Crear hoja modal de filtro temporal (`MovementFilterSheet`) con atajos rápidos, `Fecha específica` y `Rango personalizado` en `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/MovementFilterSheet.kt`
- [ ] T016 [US2] Integrar cabecera `< Mes Año >`, botón de filtro, acción rápida `"Este mes"` y `MovementFilterSheet` en `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/MovementsTabContent.kt` y `app/src/main/kotlin/com/personal/financez/ui/dashboard/DashboardNavGraph.kt`
- [ ] T017 [US2] Añadir pruebas unitarias de navegación mensual (sin meses futuros), atajos rápidos, fecha específica, rango personalizado y restablecimiento en `app/src/test/kotlin/com/personal/financez/ui/dashboard/DashboardViewModelTest.kt`

---

## Fase 5: Historia de Usuario 3 — Estados vacíos claros, validación de fechas y preservación de estado (P2)

**Meta**: Estados vacíos diferenciados (sin cuentas, sin movimientos históricos, período sin movimientos, filtro de tipo sin coincidencias), validación de fechas futuras y rangos invertidos/incompletos, y preservación de estado ante rotaciones.

- [ ] T018 [US3] Implementar los 4 estados vacíos diferenciados en español en `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/MovementsTabContent.kt`
- [ ] T019 [US3] Verificar y reforzar validación de fechas futuras (`SelectableDates <= today`) y rangos invertidos/incompletos con `FormErrorMessage` en `app/src/main/kotlin/com/personal/financez/ui/dashboard/components/MovementFilterSheet.kt`
- [ ] T020 [US3] Añadir pruebas unitarias de estados vacíos y casos borde en `app/src/test/kotlin/com/personal/financez/ui/dashboard/DashboardViewModelTest.kt`

---

## Fase 6: Polish y Verificación Final

- [ ] T021 Marcar Historia #5 como `**[Completada]**` en `docs/BACKLOG.md`
- [ ] T022 Ejecutar `.\gradlew.bat testDebugUnitTest` y `.\gradlew.bat assembleDebug` para verificar pruebas unitarias y compilación en verde
