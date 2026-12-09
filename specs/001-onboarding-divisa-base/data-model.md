# Modelo de Datos y Estados: Selección Inicial de Moneda Base (Onboarding)

**Feature**: `001-onboarding-divisa-base`  
**Fecha**: 2026-12-09

## 1. Entidades y Modelos

### `Currency` (`core/utils/CurrencyCatalog.kt`)
- `code: String` — Código ISO 4217 de 3 letras (ej. `"COP"`, `"USD"`).
- `name: String` — Nombre legible en español (ej. `"Peso colombiano"`).
- `flagEmoji: String` — Bandera emoji asociada.
- `symbol: String` — Símbolo monetario de la divisa (ej. `"$"`, `"€"`, `"£"`, `"S/"`), cargado desde `assets/currencies.json`.
- **Regla de búsqueda (`matchesQuery`):** Ignora espacios iniciales/finales, mayúsculas/minúsculas y tildes (`unaccent().lowercase()`) sobre `code` y `name`.

### `BaseCurrencyPreference` (`data/repository/UserPreferencesRepository.kt`)
- `base_currency: String?` — Campo almacenado en DataStore Preferences bajo `stringPreferencesKey("base_currency")`; `null` indica onboarding pendiente y un código ISO no nulo indica onboarding completado.

## 2. Máquina de Estados: `OnboardingUiState`

- **`Loading`**
  - Estado inicial mientras `preferencesRepository.baseCurrency` emite su primer valor.
  - Impide que se renderice momentáneamente `SelectCurrency` cuando ya existe moneda guardada.

- **`SelectCurrency`**
  - `selectedCurrency: Currency` — Divisa actualmente elegida.
  - `quickSelectionCurrencies: List<Currency>` — Las 5 divisas frecuentes (`COP`, `USD`, `EUR`, `MXN`, `ARS`) más, opcionalmente, una 6.ª divisa (`extraCurrency`) si la preseleccionada por `Locale` o una elegida desde el catálogo no pertenece a las 5. Una vez agregada, permanece visible en la lista durante toda la sesión aunque el usuario alterne hacia una de las 5 frecuentes.
  - `isSubmitting: Boolean` — `true` mientras se persiste la preferencia en DataStore; deshabilita el botón de confirmación.
  - `errorMessage: String?` — Mensaje breve de error en español si falla la persistencia; `null` en operación normal.

- **`Completed`**
  - Emitido cuando `preferencesRepository.baseCurrency` tiene un código no nulo.
  - Dispara navegación única a `NavRoutes.DASHBOARD` con `popUpTo(NavRoutes.ONBOARDING) { inclusive = true }`.

## 3. Transiciones e Invariantes

1. `Loading` → `Completed`: cuando `baseCurrency != null` al iniciar.
2. `Loading` → `SelectCurrency`: cuando `baseCurrency == null`; resuelve `selectedCurrency` mediante `Locale` con fallback a `COP`.
3. `SelectCurrency` → `SelectCurrency`:
   - `selectCurrency(currency)`: actualiza `selectedCurrency`, limpia `errorMessage` y registra `extraCurrency` si `currency` no está en `defaultCurrencies` (conservando cualquier `extraCurrency` previa si se selecciona una de las 5 frecuentes, o reemplazándola si se elige otra externa).
   - `confirmSelection()`: si `isSubmitting` es `true`, ignora la llamada; si es `false`, marca `isSubmitting = true` y `errorMessage = null`.
   - Error de escritura en `UserPreferencesRepository`: restaura `isSubmitting = false` y asigna `errorMessage = "No se pudo guardar tu moneda. Intenta de nuevo."`.
4. `SelectCurrency` → `Completed`: cuando `setBaseCurrency(...)` persiste con éxito y `preferencesRepository.baseCurrency` emite el nuevo valor.

## 4. Regla de Ordenamiento del Catálogo (`filterAndOrderCurrencies`)
- **Entrada:** `currencies: List<Currency>`, `query: String`, `selectedCode: String`.
- **Salida:** Sublista filtrada por `matchesQuery(query)` donde la divisa con `code == selectedCode` ocupa el índice `0` (si pasó el filtro) y el resto se ordena alfabéticamente por `name.unaccent().lowercase()`.
