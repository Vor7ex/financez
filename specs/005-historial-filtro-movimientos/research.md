# Investigación Técnica: Historial y Filtro Temporal de Movimientos

## Decisiones de Diseño

### 1. Reutilización del esquema SQLite sin migración
- **Decisión**: Reutilizar la tabla `account_movements` existente (ya indexada por `timestamp`) sin incrementar la versión de `FinanceZDatabase`.
- **Justificación**: `AccountMovementEntity` ya contiene `id`, `type`, `amount`, `originAccountId`, `timestamp`, `concept` y `note`. Solo se ajusta `AccountMovementDao.observeBetween` a `ORDER BY timestamp DESC, id DESC` y se añade `observeTotalCount(): Flow<Int>`.
- **Alternativas consideradas**: Crear una vista SQL o tabla de resumen mensual; descartado por complejidad innecesaria frente al volumen local.

### 2. Límites inclusivos en zona horaria local
- **Decisión**: Calcular `PeriodBounds(startMillis, endMillis)` en `ZoneId` local del dispositivo usando `[startDate.atStartOfDay(zoneId).toInstant().toEpochMilli(), endDate.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1L]`.
- **Justificación**: Garantiza que tanto movimientos del día actual (`nowMillis`) como movimientos retroactivos (`12:00` local) queden incluidos exactamente dentro del día calendario correspondiente.

### 3. Agregación monetaria sin desbordamiento
- **Decisión**: Calcular `totalIncome`, `totalExpense` y `netBalance` en `BigInteger` dentro de `MovementPeriodUtils.calculatePeriodSummary`.
- **Justificación**: Evita desbordamientos en `Long` al sumar múltiples movimientos grandes y se formatea directamente con `BigInteger.formatMoney()`.

### 4. Selector de rango personalizado
- **Decisión**: Dentro de `MovementFilterSheet`, el modo `Rango personalizado` presenta dos filas tocables (`Desde` y `Hasta`) que abren `DatePickerDialog` con `SelectableDates` bloqueando fechas posteriores a `today`, y valida `startDate <= endDate` mostrando `FormErrorMessage` si falta una fecha o el rango está invertido.
- **Justificación**: Reutiliza el patrón nativo de `MovementDateField.kt` y `FormComponents.kt`, evitando problemas de teclado o formato.

### 5. Integración en `DashboardViewModel`
- **Decisión**: Ampliar `DashboardTab` a `PATRIMONIO`, `MOVIMIENTOS`, `CUENTAS` e inyectar `MovementRepository` (más `todayProvider` y `zoneIdProvider` testeables) en `DashboardViewModel`.
- **Justificación**: Mantiene sincronizados en un único `StateFlow<DashboardUiState>` la tarjeta mensual de `Patrimonio` y la pestaña `Movimientos`, preservando filtros ante rotaciones de pantalla.
