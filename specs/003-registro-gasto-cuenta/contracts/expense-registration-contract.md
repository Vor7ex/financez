# Contratos de Interfaz: Registro de Gasto en una Cuenta

**Feature**: `003-registro-gasto-cuenta`  
**Fecha**: 2026-12-10

## 1. Contratos Puros (`core/`)

- **`AmountValidators` (`core/validations/AmountValidators.kt`):**
  - `validatePositiveAmountToCents(input: String, fieldName: String = "El monto"): AmountValidationResult` — Valida formato y límite máximo delegando en `validateAndParseToCents`, y rechaza entrada vacía o `cents <= 0L` con `"$fieldName debe ser mayor a cero"`.
- **`ExpenseDateUtils` (`core/utils/ExpenseDateUtils.kt`):**
  - `fun LocalDate.toUtcMidnightMillis(): Long`
  - `fun utcMillisToLocalDate(utcMillis: Long): LocalDate`
  - `fun isValidExpenseDate(selectedDate: LocalDate, today: LocalDate): Boolean`
  - `fun resolveExpenseTimestamp(selectedDate: LocalDate, today: LocalDate, nowMillis: Long, zoneId: ZoneId): Long`
  - `fun formatExpenseDateLabel(selectedDate: LocalDate, today: LocalDate): String`

## 2. Contrato de Persistencia y Repositorio (`data/repository/MovementRepository.kt`)

- `class BalanceOverflowException(message: String) : IllegalStateException(message)`
- `interface MovementRepository`:
  - `suspend fun registerExpense(accountId: String, amountCents: Long, concept: String, timestamp: Long, note: String? = null): AccountMovementEntity`
- `class DefaultMovementRepository(private val accountDao: AccountDao, private val accountMovementDao: AccountMovementDao, private val runInTransaction: suspend (suspend () -> Unit) -> Unit = { block -> block() }) : MovementRepository`
  - Ejecuta lectura de cuenta, verificación de desbordamiento (`BigInteger`), inserción de `AccountMovementEntity(type = AccountMovementType.GASTO, ...)` y `accountDao.update(account.copy(balance = newBalance))` dentro de `runInTransaction`.

## 3. Componentes Compartidos Promovidos (`ui/components/`)

- `BigAmountInput.kt`, `FormItem.kt` y `ThousandSeparatorVisualTransformation.kt` movidos desde `ui/account/components/` a `ui/components/` con paquete `com.personal.financez.ui.components`.
- `TextField.kt` (`ui/components/TextField.kt`): añade parámetros opcionales retrocompatibles `minLines: Int = 1` y `maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE`.

## 4. Navegación y Feature de Registro de Gasto (`ui/navigation/`, `ui/expense/`)

- **`NavRoutes` (`ui/navigation/NavRoutes.kt`):**
  - `const val REGISTER_EXPENSE = "register_expense"`
- **`AppNavHost` (`ui/navigation/AppNavHost.kt`):**
  - Registra `RegisterExpenseNavGraph()` en `featureNavGraphs`.
- **`RegisterExpenseViewModel` (`ui/expense/RegisterExpenseViewModel.kt`):**
  - Constructor: `(accountRepository: AccountRepository, movementRepository: MovementRepository, preferencesRepository: UserPreferencesRepository, todayProvider: () -> LocalDate = { LocalDate.now() }, nowMillisProvider: () -> Long = { System.currentTimeMillis() }, zoneId: ZoneId = ZoneId.systemDefault())`
  - Estado y eventos: `val uiState: StateFlow<RegisterExpenseUiState>`, `val dismissEvent: SharedFlow<Unit>`
  - Acciones públicas:
    - `fun selectAccount(accountId: String)`
    - `fun onAccountSelectorDismissed()`
    - `fun updateAmount(amount: String)`
    - `fun onAmountFocusLost()`
    - `fun updateConcept(concept: String)`
    - `fun onConceptFocusLost()`
    - `fun updateDate(date: LocalDate)` (ignora fechas futuras con `!isValidExpenseDate(date, today)` manteniendo la fecha válida anterior sin `dateError`)
    - `fun updateNote(note: String)`
    - `fun onNoteFocusLost()`
    - `fun onConfirmClick()`
    - `suspend fun submit(): Boolean`
- **`RegisterExpenseScreen` (`ui/expense/RegisterExpenseScreen.kt`):**
  - Usa `TopBar("Nuevo Gasto")`, `AccountSelectorField` + `AccountSelectorSheet`, `BigAmountInput` (con símbolo e ISO separado de la cuenta seleccionada), `TextField` para concepto y nota, `ExpenseDateField` (con `DatePickerDialog` bloqueando fechas futuras) y `BottomConfirmationBar(buttonText = "Registrar gasto", enabled = state.canSubmit, errorMessage = state.submitError)`.
- **`RegisterExpenseNavGraph` (`ui/expense/RegisterExpenseNavGraph.kt`):**
  - Instancia `DefaultAccountRepository` y `DefaultMovementRepository` con `runInTransaction = { block -> appContainer.database.withTransaction { block() } }`, y recolecta `viewModel.dismissEvent` para ejecutar `navController.popBackStack()` de forma silenciosa.

## 5. Panel Principal (`ui/dashboard/`)

- **`DashboardNavGraph`:**
  - Navega a `NavRoutes.REGISTER_EXPENSE` desde `QuickActionFabMenu` (`QuickActionItem("Registrar gasto", onRegisterExpense)`), visible únicamente cuando `state is DashboardUiState.Success`.
  - Cierra el menú al tocar el scrim, cambiar de pestaña (`LaunchedEffect(currentTab)`) o pulsar atrás (`BackHandler`).
  - Añade `96.dp` de padding inferior desplazable en `Patrimonio` y `Cuentas` cuando el botón flotante está visible.
- **`DashboardViewModel`:**
  - `PatrimonySummary` calcula `bankSharePercent`, `cashSharePercent` y `distribution[*].sharePercent` exclusivamente sobre saldos positivos, exponiendo `hasPositiveComposition` y `hasPositiveAccounts`.
- **`PatrimonyCompositionCard` y `AccountDistributionSection`:**
  - Usan `summary.hasPositiveComposition` y `summary.hasPositiveAccounts` respectivamente, manteniendo colores tipográficos neutros para saldos negativos.
