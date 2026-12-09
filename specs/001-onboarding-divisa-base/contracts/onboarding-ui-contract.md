# Contratos de Interfaz: Selección Inicial de Moneda Base (Onboarding)

**Feature**: `001-onboarding-divisa-base`  
**Fecha**: 2026-12-09

## 1. Contrato de Utilidades Puras (`core/utils/CurrencyCatalog.kt`)

- `CurrencyLoader.defaultCurrencies: List<Currency>` — Lista fija de 5 divisas frecuentes (`COP`, `USD`, `EUR`, `MXN`, `ARS`).
- `CurrencyLoader.loadAllCurrencies(context: Context): List<Currency>` — Carga diferida del catálogo completo desde assets con fallback seguro a `defaultCurrencies`.
- `CurrencyLoader.getSymbolForCurrency(code: String): String` — Devuelve el símbolo monetario asociado al código ISO desde el catálogo cargado o su respaldo determinista.
- `CurrencyLoader.parseCurrenciesJson(jsonString: String): List<Currency>` — Parsea el JSON de divisas incluyendo el campo `symbol`.
- `CurrencyLoader.resolveInitialCurrency(locale: Locale = Locale.getDefault(), catalog: List<Currency> = defaultCurrencies): Currency` — Resuelve la divisa inicial según `locale` buscando en `catalog`, con fallback a `COP`.
- `CurrencyLoader.filterAndOrderCurrencies(currencies: List<Currency>, query: String, selectedCode: String): List<Currency>` — Filtra por `query` y fija la divisa `selectedCode` al inicio seguida del resto ordenado alfabéticamente por nombre normalizado.

## 2. Contrato de `OnboardingViewModel` (`ui/onboarding/OnboardingViewModel.kt`)

- **Constructor:**
  ```kotlin
  class OnboardingViewModel(
      private val preferencesRepository: UserPreferencesRepository,
      private val catalog: List<Currency> = CurrencyLoader.defaultCurrencies,
      private val defaultLocaleProvider: () -> Locale = { Locale.getDefault() }
  )
  ```
- **Estado expuesto:** `val uiState: StateFlow<OnboardingUiState>` (valor inicial `OnboardingUiState.Loading`).
- **Acciones públicas:**
  - `fun selectCurrency(currency: Currency)`
  - `fun confirmSelection()`

## 3. Contrato de Componentes UI

- **`CurrencySelectionScreen` (`ui/onboarding/CurrencySelectionScreen.kt`):**
  - Recibe `state: OnboardingUiState.SelectCurrency`, `onSelectCurrency: (Currency) -> Unit`, `onConfirm: () -> Unit`.
  - No duplica estado de negocio (`selectedCurrency`, `extraCurrency`, `isSubmitting`, `errorMessage`); solo gestiona estado efímero de UI (`showFullCatalogSheet` con `rememberSaveable` y animación del gesto pull-down).
- **`BottomConfirmationBar` y `ConfirmButton` (`ui/components/BottomConfirmationBar.kt`):**
  - Extiende firma de forma retrocompatible con `enabled: Boolean = true` y `errorMessage: String? = null` (en `BottomConfirmationBar`) para mostrar `"Continuar con <CÓDIGO>"`, deshabilitar clics mientras `isSubmitting == true` y renderizar el mensaje de error si existe.
- **`CurrencyCatalogSheet` (`ui/components/CurrencyCatalogSheet.kt`):**
  - Mantiene su firma pública actual (`selectedCurrencyCode`, `onDismiss`, `onSelectCurrency`, `sheetState`).
  - Internamente usa `CurrencyLoader.filterAndOrderCurrencies(...)`, muestra el placeholder siempre que `searchQuery.isEmpty()` y presenta estado vacío amigable sin `"404"`.

## 4. Contrato de Navegación (`OnboardingNavGraph` + `AppNavHost`)

- `AppNavHost` determina `startDestination` (`NavRoutes.ONBOARDING` si `baseCurrency == null`, `NavRoutes.DASHBOARD` en caso contrario) mostrando indicador neutro mientras resuelve.
- `Long.formatMoney(currencyCode: String = "COP", showDecimalsAlways: Boolean = false, symbol: String? = null): String` (`core/utils/MoneyFormatter.kt`) — Formatea únicamente con signo, símbolo propio de la divisa y monto numérico (sin sufijo ISO).
