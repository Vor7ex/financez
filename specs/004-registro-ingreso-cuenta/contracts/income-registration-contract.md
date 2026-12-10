# Contratos de Interfaz: Registro de Ingreso en una Cuenta

**Feature**: `004-registro-ingreso-cuenta`  
**Fecha**: 2026-12-10

## 1. Contratos Puros (`core/`)

- **`MovementDateUtils` (`core/utils/MovementDateUtils.kt`, renombrado desde `ExpenseDateUtils.kt`):**
  - `fun LocalDate.toUtcMidnightMillis(): Long`
  - `fun utcMillisToLocalDate(utcMillis: Long): LocalDate`
  - `fun isValidMovementDate(selectedDate: LocalDate, today: LocalDate): Boolean`
  - `fun resolveMovementTimestamp(selectedDate: LocalDate, today: LocalDate, nowMillis: Long, zoneId: ZoneId): Long`
  - `fun formatMovementDateLabel(selectedDate: LocalDate, today: LocalDate): String`
- **`AmountValidators` (`core/validations/AmountValidators.kt`):**
  - Reutiliza `sanitizeAmountInput` y `validatePositiveAmountToCents` sin cambios de firma.
- **`TextValidators` (`core/validations/TextValidators.kt`):**
  - Reutiliza `notBlank` y `maxLength` sin cambios de firma.

## 2. Contrato de Persistencia y Repositorio (`data/repository/MovementRepository.kt`)

- `interface MovementRepository`:
  - Mantiene `registerExpense(...)`.
  - Añade:
    ```kotlin
    suspend fun registerIncome(
        accountId: String,
        amountCents: Long,
        concept: String,
        timestamp: Long,
        note: String? = null
    ): AccountMovementEntity
    ```
- `class DefaultMovementRepository(...) : MovementRepository`:
  - Ejecuta dentro de `runInTransaction`: validación `amountCents > 0L` y `concept.trim().isNotEmpty()`, lectura de `accountDao.getById(accountId)`, verificación en `BigInteger` de `account.balance + amountCents <= Long.MAX_VALUE` (lanzando `BalanceOverflowException` si excede), inserción de `AccountMovementEntity(type = AccountMovementType.INGRESO, originAccountId = account.id, destinationAccountId = null, ...)` y `accountDao.update(account.copy(balance = newBalance))`.

## 3. Sistema de Diseño y Componentes Compartidos (`ui/theme/`, `ui/components/`, `docs/DESIGN_SYSTEM.md`)

- **`ui/theme/Color.kt` + `ui/theme/Theme.kt`:**
  - `ExpenseAmber = Color(0xFFF59E56)` y `OnExpenseDark = Color(0xFF231305)` mapeados a `tertiary` y `onTertiary` en `FinanceZColorScheme`.
- **`ui/components/FinanceZIcons.kt`:**
  - Nuevo `Income: ImageVector` (flecha diagonal entrante `↙`, 24x24, stroke 1.75).
  - `Expense: ImageVector` alineado como flecha diagonal saliente (`↗`, 24x24, stroke 1.75).
- **`ui/components/FormComponents.kt`:**
  - `AmountInputStage` añade parámetros opcionales retrocompatibles `accentColor: Color? = null` y `directionPrefix: String? = null`:
    - Si `accentColor == null` (ej. `CreateAccountScreen`): preserva tinta neutra (`colors.onBackground`), símbolo en `colors.onSurfaceVariant`, cursor en `colors.primary` y sin prefijo.
    - Si `accentColor != null` (`colors.primary` con `directionPrefix = "+"` en ingresos; `colors.tertiary` con `directionPrefix = "-"` en gastos): aplica `accentColor` al prefijo direccional, símbolo de divisa, dígitos escritos y cursor, usando alfa atenuado (`0.45f`) en estado vacío/placeholder (`"0"` y prefijo/símbolo sin valor), manteniendo intactos `ThousandSeparatorVisualTransformation` y reservando `colors.error` estrictamente para el subrayado `2.dp` y `FormErrorMessage`.
- **Componentes promovidos a `ui/components/` (paquete `com.personal.financez.ui.components`):**
  - `AccountSelectorField.kt` (movido desde `ui/expense/components/`).
  - `AccountSelectorSheet.kt` (movido desde `ui/expense/components/`).
  - `MovementDateField.kt` (movido y renombrado desde `ui/expense/components/ExpenseDateField.kt`).
- **`docs/DESIGN_SYSTEM.md`:**
  - Actualizado con los tokens `tertiary` (`ExpenseAmber`) y el par de íconos `Income` / `Expense`.

## 4. Navegación y Feature Dedicada (`ui/navigation/`, `ui/income/`)

- **`NavRoutes` (`ui/navigation/NavRoutes.kt`):**
  - `const val REGISTER_INCOME = "register_income"`
- **`AppNavHost` (`ui/navigation/AppNavHost.kt`):**
  - Registra `RegisterIncomeNavGraph()` en `featureNavGraphs`.
- **`RegisterIncomeViewModel` (`ui/income/RegisterIncomeViewModel.kt`):**
  - Constructor: `(accountRepository: AccountRepository, movementRepository: MovementRepository, preferencesRepository: UserPreferencesRepository, todayProvider: () -> LocalDate = { LocalDate.now() }, nowMillisProvider: () -> Long = { System.currentTimeMillis() }, zoneId: ZoneId = ZoneId.systemDefault())`
  - Estado y eventos: `val uiState: StateFlow<RegisterIncomeUiState>`, `val dismissEvent: SharedFlow<Unit>`
  - Acciones públicas: `selectAccount`, `onAccountSelectorDismissed`, `updateAmount`, `onAmountFocusLost`, `updateConcept`, `onConceptFocusLost`, `updateDate`, `updateNote`, `onNoteFocusLost`, `onConfirmClick`, `suspend fun submit(): Boolean`.
- **`RegisterIncomeScreen` (`ui/income/RegisterIncomeScreen.kt`):**
  - Usa `TopBar("Registrar ingreso")`, `AmountInputStage(accentColor = colors.primary, directionPrefix = "+")`, `FormSectionCard`, `AccountSelectorField` + `AccountSelectorSheet`, `FormTextInputRow` (`placeholder = "Nómina, venta, reembolso..."`), `MovementDateField`, `FormMultilineInputRow` y `FormPrimaryActionBar(buttonText = "Guardar ingreso", ...)`.
- **`RegisterIncomeNavGraph` (`ui/income/RegisterIncomeNavGraph.kt`):**
  - Instancia `DefaultAccountRepository` y `DefaultMovementRepository` con `withTransaction`, y recolecta `viewModel.dismissEvent` para `navController.popBackStack()` silencioso.

## 5. Alineación Cromática en Gastos (`ui/expense/`)

- **`RegisterExpenseScreen.kt`:** actualiza imports a `ui/components/` (`AccountSelectorField`, `AccountSelectorSheet`, `MovementDateField`) y pasa `accentColor = colors.tertiary`, `directionPrefix = "-"` a `AmountInputStage`.
- **`RegisterExpenseViewModel.kt`:** actualiza referencias de `ExpenseDateUtils` a `MovementDateUtils`.

## 6. Panel Principal (`ui/dashboard/`)

- **`DashboardQuickActionMenu.kt`:** `QuickActionItem` añade `accentColor: Color? = null`.
- **`DashboardNavGraph.kt`:** añade `onRegisterIncome = { navController.navigate(NavRoutes.REGISTER_INCOME) }` y pasa:
  1. `QuickActionItem(label = "Registrar ingreso", icon = FinanceZIcons.Income, accentColor = colors.primary, onClick = onRegisterIncome)` (arriba)
  2. `QuickActionItem(label = "Registrar gasto", icon = FinanceZIcons.Expense, accentColor = colors.tertiary, onClick = onRegisterExpense)` (abajo)
- **`DashboardViewModel`:** sin cambios de lógica; cobertura de pruebas ampliada en `DashboardViewModelTest` para recuperación de saldos negativos.
