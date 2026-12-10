# Modelo de Datos y Estados: Registro de Gasto en una Cuenta

**Feature**: `003-registro-gasto-cuenta`  
**Fecha**: 2026-12-10

## 1. Entidades de Persistencia (`data/local/Entities.kt`)

El esquema de `FinanceZDatabase` (`version = 1`) permanece sin cambios ni migraciones.

### `AccountMovementEntity` (tabla `account_movements`)
- **Campos activos en Historia #3:**
  - `id: String` — Identificador único (`UUID`).
  - `type: AccountMovementType` — `AccountMovementType.GASTO`.
  - `amount: Long` — Monto del gasto en centavos, estrictamente positivo (`> 0L`).
  - `originAccountId: String` — Identificador de la cuenta de origen obligatoria (FK a `accounts.id`, `onDelete = RESTRICT`).
  - `timestamp: Long` — Marca de tiempo en milisegundos epoch correspondiente a la fecha seleccionada.
  - `concept: String` — Concepto descriptivo obligatorio (recortado al guardar, 1..80 caracteres).
  - `note: String?` — Nota adicional opcional (recortada al guardar, 1..200 caracteres o `null` si queda vacía).
- **Campos diferidos (conservan `null` en Historia #3):**
  - `destinationAccountId: String? = null` (Historia #6)
  - `yieldBoxId: String? = null` (Historias #11-#12)
  - `categoryId: String? = null` (Historia #13)
  - `exchangeRate: Double? = null` (Historia #8)

### `AccountEntity` (tabla `accounts`)
- `balance: Long` — Saldo actual en centavos; admite valores positivos, `0L` y negativos (`>= Long.MIN_VALUE`).

## 2. Modelos de Estado UI y Dominio

### `RegisterExpenseUiState` (`ui/expense/RegisterExpenseViewModel.kt`)
- `accounts: List<AccountEntity> = emptyList()`
- `isLoadingAccounts: Boolean = true`
- `baseCurrency: String = "COP"`
- `today: LocalDate` (inyectado desde `todayProvider`)
- `selectedAccountId: String? = null`
- `amountInput: String = ""` (texto crudo sanitizado)
- `concept: String = ""`
- `selectedDate: LocalDate` (inicializado en `today`)
- `note: String = ""`
- `accountTouched: Boolean = false`
- `amountTouched: Boolean = false`
- `conceptTouched: Boolean = false`
- `noteTouched: Boolean = false`
- `accountError: String? = null`
- `amountError: String? = null`
- `conceptError: String? = null`
- `noteError: String? = null`
- `submitError: String? = null`
- `isSubmitting: Boolean = false`
- **Propiedades derivadas:**
  - `selectedAccount: AccountEntity?` — Cuenta correspondiente a `selectedAccountId` en `accounts`.
  - `currency: String` — `selectedAccount?.currency ?: baseCurrency` (respaldo `"COP"`).
  - `isFormValid: Boolean` — `true` cuando `selectedAccount != null`, `amountInput` parsea a centavos `> 0L`, `concept.trim()` tiene 1..80 caracteres, `note.trim().length <= 200` y `!selectedDate.isAfter(today)`.
  - `canSubmit: Boolean` — `isFormValid && !isSubmitting`.

### `PatrimonySummary` (`ui/dashboard/DashboardViewModel.kt`)
- `totalBalance: BigInteger` — Suma neta exacta (puede ser positiva, cero o negativa).
- `accountCount: Int`
- `bankBalance: BigInteger` — Suma neta de cuentas bancarias (puede ser negativa).
- `cashBalance: BigInteger` — Suma neta de cuentas en efectivo (puede ser negativa).
- `bankSharePercent: Double` — Calculado sobre `bankBalance.coerceAtLeast(ZERO) + cashBalance.coerceAtLeast(ZERO)` (`0.0` si `bankBalance <= ZERO`).
- `cashSharePercent: Double` — Calculado sobre `bankBalance.coerceAtLeast(ZERO) + cashBalance.coerceAtLeast(ZERO)` (`0.0` si `cashBalance <= ZERO`).
- `distribution: List<AccountDistributionItem>` — Ordenada de mayor a menor saldo; `sharePercent` calculado sobre la suma de saldos `> 0L` (`0.0` si `account.balance <= 0L`).
- **Propiedades derivadas:**
  - `hasPositiveBalance: Boolean` (`totalBalance > BigInteger.ZERO`)
  - `hasPositiveComposition: Boolean` (`bankBalance > BigInteger.ZERO || cashBalance > BigInteger.ZERO`)
  - `hasPositiveAccounts: Boolean` (`distribution.any { it.account.balance > 0L }`)

### `QuickActionItem` (`ui/dashboard/components/QuickActionFabMenu.kt`)
- `label: String`
- `onClick: () -> Unit`

## 3. Reglas de Sanitización, Validación y Fecha

- **Monto:** `AmountValidators.sanitizeAmountInput` (dígitos ASCII, primer `.` o `,`, hasta 2 decimales) + `AmountValidators.validatePositiveAmountToCents` (`> 0L` y `<= Long.MAX_VALUE / 100 - 100`).
- **Concepto:** `TextValidators.notBlank` + `TextValidators.maxLength(80)` sobre `concept.trim()`.
- **Nota:** Opcional; `TextValidators.maxLength(200)` sobre `note.trim()`, guardando `null` si está vacía.
- **Fecha:** `ExpenseDateUtils.isValidExpenseDate(selectedDate, today)` (`!selectedDate.isAfter(today)`); `updateDate(date)` ignora cualquier fecha futura manteniendo `selectedDate` intacta (no-op, sin campo `dateError`, dado que `DatePickerDialog` ya bloquea fechas futuras).
- **Cuenta:** `selectedAccount != null`.
- **Desbordamiento aritmético:** `BigInteger.valueOf(account.balance).subtract(BigInteger.valueOf(amountCents)) >= BigInteger.valueOf(Long.MIN_VALUE)`.

## 4. Transiciones e Invariantes

1. **Carga inicial en `RegisterExpenseViewModel`:**
   - Observa `accountRepository.observeAccounts()`.
   - Si `accounts.size == 1`: preselecciona `accounts.first().id` automáticamente.
   - Si `accounts.size > 1`: mantiene `selectedAccountId = null` hasta selección explícita del usuario.
2. **Edición y pérdida de foco (`onBlur`):**
   - Cada campo valida al perder el foco (`*Touched = true`) y revalida/limpia el error en tiempo real mientras se corrige.
3. **Guardado atómico (`submit()`):**
   - Guardia síncrona `if (isSubmitting) return false`.
   - Ejecuta `movementRepository.registerExpense(...)` dentro de transacción Room.
   - Si tiene éxito: emite `dismissEvent` para retorno silencioso al panel principal.
   - Si falla (`BalanceOverflowException` o excepción de almacenamiento): restaura `isSubmitting = false` y asigna `submitError` conservando el borrador.
4. **Actualización reactiva del Panel Principal (`DashboardViewModel`):**
   - Al actualizarse la tabla `accounts` en Room, `observeAccounts()` emite los nuevos saldos al instante, recalculando `PatrimonySummary` con soporte neutro para saldos negativos y porcentajes acotados a `0%..100%`.
