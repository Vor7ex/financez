# Modelo de Datos y Estados: Registro de Cuenta con Saldo Inicial y Panel Principal

**Feature**: `002-registro-cuenta-patrimonio`  
**Fecha**: 2026-12-09

## 1. Entidades de Persistencia (`data/local/Entities.kt`)

El esquema de `FinanceZDatabase` (`version = 1`) permanece sin cambios ni migraciones.

### `AccountType`
- `CUENTA_BANCARIA` — Cuenta en entidad bancaria o depósito electrónico (etiqueta en formulario: `"Bancaria"`, etiqueta en tarjeta: `"BANCARIA"`).
- `EFECTIVO` — Dinero físico o compartimiento físico como billetera o alcancía (etiqueta en formulario: `"Efectivo"`, etiqueta en tarjeta: `"EFECTIVO"`).

### `AccountEntity` (tabla `accounts`)
- **Campos activos en Historia 002:**
  - `id: String` — Identificador único (`UUID`).
  - `name: String` — Nombre de la cuenta (recortado al guardar, 1..50 caracteres, permite duplicados).
  - `type: AccountType` — `CUENTA_BANCARIA` o `EFECTIVO`.
  - `balance: Long` — Saldo inicial en centavos (`0L` por defecto; no negativo en creación).
  - `currency: String` — Código ISO de la moneda base configurada (ej. `"COP"`).
- **Campos diferidos (Historia #16, conservan valores por defecto):**
  - `institutionId: String? = null`
  - `isGmfExempt: Boolean = false`
  - `annualEffectiveRate: Double? = null`

## 2. Modelos de Estado UI

### `CreateAccountUiState` (`ui/account/CreateAccountViewModel.kt`)
- `name: String = ""`
- `type: AccountType = AccountType.CUENTA_BANCARIA`
- `balanceInput: String = ""` (texto crudo sanitizado)
- `currency: String = "COP"` (moneda base informativa, no editable)
- `nameTouched: Boolean = false`
- `balanceTouched: Boolean = false`
- `nameError: String? = null`
- `balanceError: String? = null`
- `submitError: String? = null`
- `isSubmitting: Boolean = false`
- **Propiedades derivadas:**
  - `isFormValid: Boolean` — `true` cuando `name.trim()` no está vacío, `name.trim().length <= 50` y el saldo parseado es válido.
  - `canSubmit: Boolean` — `isFormValid && !isSubmitting`.

### `DashboardTab` y `DashboardUiState` (`ui/dashboard/DashboardViewModel.kt`)
- `DashboardTab`: `PATRIMONIO`, `CUENTAS`.
- `DashboardUiState.Loading`: estado neutro inicial mientras cargan cuentas y moneda base.
- `DashboardUiState.Empty(baseCurrency: String = "COP", selectedTab: DashboardTab = DashboardTab.PATRIMONIO)`: estado cuando existen 0 cuentas registradas.
- `DashboardUiState.Success(accounts: List<AccountEntity>, consolidatedNetWorth: Long, baseCurrency: String = "COP", selectedTab: DashboardTab = DashboardTab.PATRIMONIO, summary: PatrimonySummary)`: estado cuando existe al menos 1 cuenta registrada (incluso si `consolidatedNetWorth == 0L`).
- `AccountDistributionItem(account: AccountEntity, sharePercent: Double)` y `PatrimonySummary(totalBalance: Long, accountCount: Int, bankBalance: Long, cashBalance: Long, bankSharePercent: Double, cashSharePercent: Double, distribution: List<AccountDistributionItem>)`.

## 3. Reglas de Sanitización y Validación

- **Sanitización en vivo del saldo (`AmountValidators.sanitizeAmountInput`):** conserva únicamente dígitos ASCII (`0..9`), el primer separador decimal (`.` o `,`) y hasta 2 dígitos decimales; descarta letras, signo `-`, separadores adicionales y un 3.er decimal.
- **Validación de monto (`AmountValidators.validateAndParseToCents`):** `allowNegative = false`; entrada vacía equivale a `0L`; verifica límite máximo (`Long.MAX_VALUE / 100 - 100`).
- **Validación de nombre (`TextValidators`):** `notBlank` y `maxLength(50)` sobre `name.trim()`.

## 4. Transiciones e Invariantes

1. **Creación de cuenta (`CreateAccountViewModel`):**
   - Inicio: carga `baseCurrency` desde `UserPreferencesRepository` (respaldo `"COP"`).
   - Edición / pérdida de foco: `updateBalance` sanitiza en vivo y valida límites; `onNameFocusLost` marca `nameTouched = true` y valida nombre; `updateName` revalida en vivo si `nameTouched == true` o si supera 50 caracteres.
   - Envío (`submit()`): si `isSubmitting` es `true`, ignora; valida campos; si es válido marca `isSubmitting = true`, persiste en `AccountRepository.createAccount(entity)` y emite `dismissEvent`; ante excepción no cancelatoria restaura `isSubmitting = false` y asigna `submitError`.
2. **Panel principal (`DashboardViewModel`):**
   - `Loading` → `Empty`: cuando `accounts.isEmpty()`.
   - `Loading` → `Success`: cuando `accounts.isNotEmpty()`; `consolidatedNetWorth` suma únicamente cuentas con `currency == baseCurrency`.
   - `Empty` ↔ `Success`: preserva `selectedTab` ante cambios de estado o rotación de pantalla.
