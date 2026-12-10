# Modelo de Datos y Estados: Registro de Ingreso en una Cuenta

**Feature**: `004-registro-ingreso-cuenta`  
**Fecha**: 2026-12-10

## 1. Entidades de Persistencia (`data/local/Entities.kt`)

El esquema de `FinanceZDatabase` (`version = 1`) permanece sin cambios ni migraciones.

### `AccountMovementEntity` (tabla `account_movements`)
- **Campos activos en Historia #4 (`INGRESO`):**
  - `id: String` — Identificador único (`UUID`).
  - `type: AccountMovementType` — `AccountMovementType.INGRESO`.
  - `amount: Long` — Monto del ingreso en centavos, estrictamente positivo (`> 0L`).
  - `originAccountId: String` — Identificador de la cuenta de destino obligatoria (FK a `accounts.id`, `onDelete = RESTRICT`).
  - `timestamp: Long` — Marca de tiempo en milisegundos epoch correspondiente a la fecha seleccionada.
  - `concept: String` — Concepto descriptivo obligatorio en texto libre (recortado al guardar, 1..80 caracteres).
  - `note: String?` — Nota adicional opcional (recortada al guardar, 1..200 caracteres o `null` si queda vacía).
- **Campos diferidos (conservan `null` en Historia #4):**
  - `destinationAccountId: String? = null` (reservado para `TRANSFERENCIA` en Historia #6)
  - `yieldBoxId: String? = null` (Historias #11-#12)
  - `categoryId: String? = null` (Historia #13)
  - `exchangeRate: Double? = null` (Historia #8)

### `AccountEntity` (tabla `accounts`)
- `balance: Long` — Saldo actual en centavos; admite valores negativos, `0L` y positivos hasta `Long.MAX_VALUE`.

## 2. Modelos de Estado UI y Dominio

### `RegisterIncomeUiState` (`ui/income/RegisterIncomeViewModel.kt`)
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

### `QuickActionItem` (`ui/dashboard/components/DashboardQuickActionMenu.kt`)
- `label: String`
- `icon: ImageVector`
- `accentColor: Color? = null` (respaldo `colors.primary`)
- `onClick: () -> Unit`

### Tokens Semánticos de Color (`ui/theme/Color.kt`, `ui/theme/Theme.kt`)
- `ExpenseAmber = Color(0xFFF59E56)` y `OnExpenseDark = Color(0xFF231305)` mapeados a `tertiary` y `onTertiary` en `FinanceZColorScheme`.
- `VibrantGreen` (`primary`) para ingresos (`↙` en menú rápido `+` y bloque de monto con prefijo `+`).
- `ExpenseAmber` (`tertiary`) para gastos (`↗` en menú rápido `+` y bloque de monto con prefijo `-`).
- `ErrorCoral` (`error`) exclusivo para errores de validación y fallos de envío.
- Tinta neutra (`onSurface` / `onBackground`) para saldos negativos en panel principal, tarjetas y selector de cuentas.

### `PatrimonySummary` (`ui/dashboard/DashboardViewModel.kt`)
- Recalcula reactivamente `totalBalance`, `bankBalance`, `cashBalance`, `bankSharePercent`, `cashSharePercent`, `distribution`, `hasPositiveBalance`, `hasPositiveComposition` y `hasPositiveAccounts`.
- **Invariante de recuperación desde negativo:** Cuando un ingreso lleva una cuenta de saldo negativo (`<= 0L`) a positivo (`> 0L`), `hasPositiveAccounts` y `distribution[*].sharePercent` se recalculan sobre la suma de saldos `> 0L`, pasando la cuenta de `0%` sin barra a su proporción exacta dentro de `0%..100%`.

## 3. Reglas de Sanitización, Validación y Fecha

- **Monto:** `AmountValidators.sanitizeAmountInput` (dígitos ASCII, primer `.` o `,`, hasta 2 decimales) + `AmountValidators.validatePositiveAmountToCents` (`> 0L` y `<= Long.MAX_VALUE / 100 - 100`).
- **Concepto:** `TextValidators.notBlank` + `TextValidators.maxLength(80)` sobre `concept.trim()`.
- **Nota:** Opcional; `TextValidators.maxLength(200)` sobre `note.trim()`, guardando `null` si está vacía.
- **Fecha:** `MovementDateUtils.isValidMovementDate(selectedDate, today)` (`!selectedDate.isAfter(today)`); `updateDate(date)` ignora cualquier fecha futura manteniendo `selectedDate` intacta (no-op, sin campo `dateError`, dado que `DatePickerDialog` ya bloquea fechas futuras). Todo ingreso válido (hoy o pasado) suma al saldo actual.
- **Cuenta:** `selectedAccount != null` (sin vista previa en vivo de saldo proyectado).
- **Desbordamiento aritmético superior:** `BigInteger.valueOf(account.balance).add(BigInteger.valueOf(amountCents)) <= BigInteger.valueOf(Long.MAX_VALUE)`.

## 4. Transiciones e Invariantes

1. **Carga inicial en `RegisterIncomeViewModel`:**
   - Observa `accountRepository.observeAccounts()`.
   - Si `accounts.size == 1`: preselecciona `accounts.first().id` automáticamente.
   - Si `accounts.size > 1`: mantiene `selectedAccountId = null` hasta selección explícita del usuario.
2. **Edición y pérdida de foco (`onBlur`):**
   - Cada campo valida al perder el foco (`*Touched = true`) y revalida/limpia el error en tiempo real mientras se corrige.
3. **Pulsación de `"Guardar ingreso"` con formulario incompleto:**
   - `FormPrimaryActionBar` dispara retroalimentación háptica + sacudida horizontal e invoca `onConfirm` (`submit()`).
   - `submit()` marca todos los campos como tocados (`*Touched = true`) y asigna los mensajes de error correspondientes sin persistir datos.
4. **Guardado atómico (`submit()`):**
   - Guardia síncrona `if (isSubmitting) return false`.
   - Ejecuta `movementRepository.registerIncome(...)` dentro de transacción Room.
   - Si tiene éxito: emite `dismissEvent` para retorno silencioso al panel principal.
   - Si falla (`BalanceOverflowException`): restaura `isSubmitting = false` y asigna `submitError = "El saldo resultante excede el límite máximo permitido."` conservando el borrador.
   - Si falla (excepción genérica): restaura `isSubmitting = false` y asigna `submitError = "No se pudo guardar el ingreso. Intenta de nuevo."` conservando el borrador.
