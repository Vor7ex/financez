# Investigación Técnica: Selección Inicial de Moneda Base (Onboarding)

**Feature**: `001-onboarding-divisa-base`  
**Fecha**: 2026-12-09

## 1. Moneda inicial por defecto (`FR-006`)
- **Decisión:** Preseleccionar siempre `COP` (Peso colombiano) por defecto en `OnboardingViewModel` (buscando `"COP"` en el catálogo inyectado o tomando `CurrencyLoader.defaultCurrencies.first()`).
- **Justificación:** Evita falsos positivos en dispositivos ubicados en Colombia cuyo idioma de sistema está configurado en inglés (`en_US` → `USD`), y simplifica el arranque de uso personal sin lógica de `Locale`.
- **Alternativas evaluadas:**
  - Resolver `Locale.getDefault()` con `java.util.Currency`: descartado tras probar en dispositivo real que `en_US` preseleccionaba `USD` estando en Colombia.

## 2. Gestión centralizada de estado en `OnboardingViewModel` y eliminación de parpadeo (`FR-001`, `FR-002`, `FR-007`, `FR-011`, `FR-012`)
- **Decisión:** Centralizar `selectedCurrency`, `quickSelectionCurrencies` (incluyendo la 6.ª divisa temporal `extraCurrency`), `isSubmitting` y `errorMessage` dentro de `OnboardingViewModel`. Cambiar `initialValue` del `StateFlow` a `OnboardingUiState.Loading`. Mantener `showFullCatalogSheet` y `searchQuery` como estado efímero de presentación en UI (`rememberSaveable` para visibilidad del modal y `searchQuery` reiniciado al desmontar el modal).
- **Justificación:** Elimina el parpadeo momentáneo en `SelectCurrency` antes de que DataStore emita su primer valor, suprime estado duplicado entre Composable y ViewModel, sobrevive rotaciones de pantalla de forma natural y habilita pruebas unitarias completas de selección, 6.ª divisa, doble envío y errores.
- **Alternativas evaluadas:**
  - Mantener la selección y la 6.ª divisa en `rememberSaveable` dentro de `CurrencySelectionScreen`: descartado porque impide testear unitariamente la lógica de estado y fragmenta la fuente de verdad.

## 3. Prevención de doble envío y manejo de error al guardar (`FR-011`, `Casos Borde`)
- **Decisión:** En `OnboardingViewModel.confirmSelection()`, aplicar guardia síncrona `if (currentState.isSubmitting) return`, marcar `isSubmitting = true` y limpiar `errorMessage` antes de invocar `preferencesRepository.setBaseCurrency(...)` dentro de `try/catch` (relanzando `CancellationException`). Ante cualquier otra excepción, restaurar `isSubmitting = false` y emitir `errorMessage = "No se pudo guardar tu moneda. Intenta de nuevo."` conservando la selección actual.
- **Justificación:** Garantiza una única escritura en DataStore y recuperación limpia ante fallos de almacenamiento sin dejar el botón bloqueado.
- **Alternativas evaluadas:**
  - Debounce temporal solo en la UI: descartado por ser frágil y no cubrir errores de escritura.

## 4. Formato de vista previa en `SelectedCurrencyCard` (`FR-008`, `SC-004`)
- **Decisión:** Reemplazar la cadena hardcodeada `"${currency.code} 1,250,000.00"` por `125_000_000L.formatMoney(currencyCode = currency.code, showDecimalsAlways = true)` reutilizando `core/utils/MoneyFormatter.kt`.
- **Justificación:** Cumple el Principio IV (montos en `Long` centavos + `Long.formatMoney()`), garantiza el formato oficial `$ 1.250.000,00 <CÓDIGO>` siempre con 2 decimales y evita deriva futura si cambia `MoneyFormatter`.
- **Alternativas evaluadas:**
  - Formatear manualmente con otro string literal: descartado por duplicar lógica de formato.

## 5. Ordenamiento del catálogo con divisa seleccionada fijada arriba y estado vacío amigable (`FR-009`, `FR-010`)
- **Decisión:** Añadir la función pura `filterAndOrderCurrencies(currencies: List<Currency>, query: String, selectedCode: String): List<Currency>` en `core/utils/CurrencyCatalog.kt` que filtre con `matchesQuery(query)` y coloque primero la moneda coincidente con `selectedCode`, ordenando el resto alfabéticamente por nombre normalizado (`name.unaccent().lowercase()`). En `CurrencyCatalogSheet`, reemplazar `"404"` por un estado vacío amigable en español cotidiano con ícono de búsqueda, y mostrar el placeholder mientras `searchQuery.isEmpty()`.
- **Justificación:** Lógica pura testeable en JUnit 4; además mejora de forma retrocompatible el componente compartido `CurrencyCatalogSheet` usado también en creación de cuentas.
- **Alternativas evaluadas:**
  - Ordenar inline dentro del Composable: descartado por dificultar pruebas unitarias.

## 6. Gesto pull-down del logo y compatibilidad de `BottomConfirmationBar` (`FR-004`, `FR-011`)
- **Decisión:** Conservar el gesto lúdico pull-down existente en `CurrencySelectionScreen` verificando que no bloquee el scroll normal ni pulsaciones. Extender `BottomConfirmationBar` y `ConfirmButton` con parámetros opcionales retrocompatibles (`enabled: Boolean = true`, `errorMessage: String? = null`) para soportar texto dinámico `"Continuar con <CÓDIGO>"`, estado deshabilitado durante guardado y mensaje breve de error. Limpiar imports sin usar en `SearchTriggerField.kt` y corregir el texto `"Buscar en otra divisa"` → `"Buscar otra divisa"`.
- **Justificación:** Cumple `FR-004`, `FR-009`, `FR-011` y Principio V (tokens Material 3) sin romper futuros usos de `BottomConfirmationBar`.
