# Contratos de Interfaz: Registro de Cuenta con Saldo Inicial y Panel Principal

**Feature**: `002-registro-cuenta-patrimonio`  
**Fecha**: 2026-12-09

## 1. Contrato de Validación Pura (`core/validations/AmountValidators.kt`)

- `AmountValidators.sanitizeAmountInput(input: String): String` — Filtra en vivo la entrada del usuario conservando únicamente dígitos ASCII (`0..9`), el primer separador decimal (`.` o `,`) y hasta 2 decimales.
- `AmountValidators.validateAndParseToCents(input: String, allowNegative: Boolean = false, fieldName: String = "El monto"): AmountValidationResult` — Valida formato, límite máximo y convierte a centavos (`Long`).

## 2. Contrato de Persistencia y Repositorio

- **`AccountDao` (`data/local/Daos.kt`):**
  - `observeAll(): Flow<List<AccountEntity>>` con consulta `SELECT * FROM accounts ORDER BY name COLLATE NOCASE ASC`.
- **`AccountRepository` (`data/repository/AccountRepository.kt`):**
  - `fun observeConsolidatedNetWorth(currency: String): Flow<Long>` — Suma `balance` únicamente de las cuentas cuya `currency` coincide con `currency` (insensible a mayúsculas).
  - `suspend fun createAccount(account: AccountEntity)` — Persiste `account` directamente sin exigir `institutionId` para ningún `AccountType`.

## 3. Contrato de Creación de Cuenta (`ui/account/`)

- **`CreateAccountViewModel` (`CreateAccountViewModel.kt`):**
  - Constructor: `(private val accountRepository: AccountRepository, private val preferencesRepository: UserPreferencesRepository)`
  - Estado y eventos: `val uiState: StateFlow<CreateAccountUiState>`, `val dismissEvent: SharedFlow<Unit>`
  - Acciones públicas:
    - `fun updateName(name: String)`
    - `fun onNameFocusLost()`
    - `fun updateType(type: AccountType)`
    - `fun updateBalance(balance: String)`
    - `fun onBalanceFocusLost()`
    - `fun onConfirmClick()`
    - `suspend fun submit(): Boolean`
- **`CreateAccountScreen` (`CreateAccountScreen.kt`):**
  - Recibe `state: CreateAccountUiState`, callbacks de edición/foco (`onNameChange`, `onNameFocusLost`, `onTypeChange`, `onBalanceChange`, `onBalanceFocusLost`), `onConfirm: () -> Unit` y `onNavigateBack: () -> Unit`.
  - Muestra la moneda base con `CurrencyCodeFlag(currencyCode = state.currency, onClick = null)` (sin abrir catálogo).
  - Incluye `BottomConfirmationBar` fija con `buttonText = "Crear cuenta"`, `enabled = state.canSubmit`, `errorMessage = state.submitError` y `.imePadding()`.
- **`BigAmountInput` (`components/BigAmountInput.kt`):**
  - Usa `KeyboardType.Decimal`, expone `onFocusLost: () -> Unit = {}` (disparado internamente cuando `isFocused` transiciona de `true` a `false`) y renderiza `currencySymbol` junto al monto dentro de `decorationBox` con `ThousandSeparatorVisualTransformation`.
- **`CreateAccountNavGraph` (`CreateAccountNavGraph.kt`):**
  - Recolecta `viewModel.dismissEvent` en `LaunchedEffect(viewModel)` para ejecutar `navController.popBackStack()`.

## 4. Contrato del Panel Principal (`ui/dashboard/`)

- **`DashboardViewModel` (`DashboardViewModel.kt`):**
  - Observa `preferencesRepository.baseCurrency` con `flatMapLatest` para consultar `accountRepository.observeConsolidatedNetWorth(currency)`.
  - Preserva `selectedTab` tanto en `DashboardUiState.Empty` como en `DashboardUiState.Success`.
- **`DashboardNavGraph` (`DashboardNavGraph.kt`):**
  - Muestra `EmptyNetWorthMessage` únicamente cuando `state is DashboardUiState.Empty`.
- **`NetWorthHeroCard` (`components/NetWorthHeroCard.kt`):**
  - Muestra `consolidatedNetWorth.formatMoney(baseCurrency)` (sin sufijo ISO, `maxLines = 1`, `TextOverflow.Ellipsis`) y `baseCurrency` como etiqueta separada.
- **`AccountCard` (`components/AccountCard.kt`):**
  - Muestra `"BANCARIA"` o `"EFECTIVO"`, `account.currency` en etiqueta separada, `account.name` y `account.balance.formatMoney(account.currency)` (sin `4x1000` ni `% EA`).
- **`DashboardTopBar` y `SettingsGearButton`:**
  - `SettingsGearButton(onClick: () -> Unit, enabled: Boolean = false, ...)` permanece visible y visualmente deshabilitado.

## 5. Componentes Compartidos Preservados (`ui/components/`)

- `CurrencyCatalogSheet.kt` y `CurrencyCodeFlag.kt` permanecen intactos en `ui/components/` para su uso en Onboarding (`001`) y futura Historia #7.
