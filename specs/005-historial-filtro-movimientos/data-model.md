# Modelo de Datos: Historial y Filtro Temporal de Movimientos

## Modelos de Dominio / UI (`core/utils/MovementPeriodUtils.kt`)

### `MovementPeriodFilter` (sealed interface)
- `Month(val yearMonth: YearMonth)`: Período por defecto (mes actual) y navegación `< Mes Año >`.
- `Today`: Atajo rápido para el día actual.
- `Last7Days`: Atajo rápido para los últimos 7 días inclusivos (`today.minusDays(6)` hasta `today`).
- `SpecificDate(val date: LocalDate)`: Fecha única hasta `today`.
- `CustomRange(val startDate: LocalDate, val endDate: LocalDate)`: Rango inclusivo con `startDate <= endDate <= today`.

### `MovementDirectionFilter` (enum)
- `ALL`: Muestra ingresos y gastos.
- `INCOME`: Muestra solo `AccountMovementType.INGRESO`.
- `EXPENSE`: Muestra solo `AccountMovementType.GASTO`.

### `PeriodBounds`
- `startMillis: Long` (inicio inclusivo del día inicial en zona local).
- `endMillis: Long` (fin inclusivo del día final en zona local).

### `MovementPeriodSummary`
- `totalIncome: BigInteger` (centavos).
- `totalExpense: BigInteger` (centavos).
- `netBalance: BigInteger` (`totalIncome - totalExpense`, puede ser negativo).

### `MovementListItem`
- `id: String` (de `AccountMovementEntity.id`).
- `type: AccountMovementType` (`INGRESO` o `GASTO`, de `AccountMovementEntity.type`).
- `amountCents: Long` (de `AccountMovementEntity.amount`).
- `accountId: String` (de `AccountMovementEntity.originAccountId`).
- `accountName: String` (resuelto desde `AccountEntity.name`).
- `currencyCode: String` (resuelto desde `AccountEntity.currency` o `baseCurrency`).
- `concept: String` (de `AccountMovementEntity.concept`, 1..80 caracteres).
- `note: String?` (de `AccountMovementEntity.note`, opcional hasta 200 caracteres).
- `hasNote: Boolean` (`!note.isNullOrBlank()`).
- `timestamp: Long` (de `AccountMovementEntity.timestamp`).
- `localDate: LocalDate` (convertido en `zoneId` local).

### `MovementDayGroup`
- `date: LocalDate`
- `label: String` (`"Hoy"`, `"Ayer"`, o fecha en español con año si difiere del año actual).
- `items: List<MovementListItem>`

### `MovementsTabState` (en `DashboardUiState.Success`)
- `periodFilter: MovementPeriodFilter`
- `periodLabel: String`
- `isCurrentMonth: Boolean`
- `canNavigateNextMonth: Boolean`
- `directionFilter: MovementDirectionFilter`
- `summary: MovementPeriodSummary`
- `groupedMovements: List<MovementDayGroup>`
- `totalHistoricalMovements: Int`
- `hasMovementsInPeriod: Boolean`
