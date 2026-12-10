# Investigación Técnica: Registro de Cuenta con Saldo Inicial y Panel Principal

**Feature**: `002-registro-cuenta-patrimonio`  
**Fecha**: 2026-12-09

## 1. Persistencia de cuentas sin institución obligatoria y orden alfabético (`FR-006`, `FR-012`)
- **Decisión:** Mantener intacto el esquema Room (`FinanceZDatabase` `version = 1` sin migración; las columnas `institution_id`, `is_gmf_exempt` y `annual_effective_rate` permanecen disponibles para la Historia #16). Eliminar la validación `require(!account.institutionId.isNullOrBlank())` en `DefaultAccountRepository.createAccount()`. Actualizar `AccountDao.observeAll()` a `ORDER BY name COLLATE NOCASE ASC`. Dejar de invocar `seedInstitutionsIfEmpty()` y `observeInstitutions()` desde `CreateAccountViewModel` mientras los atributos bancarios queden diferidos.
- **Justificación:** Evita excepciones en tiempo de ejecución al crear cuentas de tipo `CUENTA_BANCARIA` sin institución financiera, unifica el comportamiento entre UI, repositorio y pruebas unitarias, y garantiza un orden alfabético natural en la cuadrícula de cuentas sin distinguir mayúsculas/minúsculas.
- **Alternativas evaluadas:**
  - Eliminar las columnas bancarias de `AccountEntity` y migrar la base de datos: descartado porque requeriría migración innecesaria ahora y volver a agregarlas en la Historia #16.

## 2. Consolidación patrimonial filtrada por moneda base y alcance de divisa única (`FR-007`, `FR-008`, `SC-002`)
- **Decisión:** Cambiar `AccountRepository.observeConsolidatedNetWorth(currency: String): Flow<Long>` para sumar únicamente las cuentas cuya moneda coincida con `currency` (`equals(target, ignoreCase = true)`). En `DashboardViewModel`, usar `preferencesRepository.baseCurrency.flatMapLatest` para observar el patrimonio filtrado por la moneda base activa. En `CreateAccountScreen`, mostrar la moneda base con `CurrencyCodeFlag(currencyCode = state.currency, onClick = null)` y retirar la apertura de `CurrencyCatalogSheet` de esa pantalla, conservando `CurrencyCatalogSheet` y `CurrencyCodeFlag` intactos en `ui/components/` para la Historia #1 y la futura Historia #7.
- **Justificación:** Impide cualquier mezcla arbitraria de divisas en el patrimonio consolidado y mantiene el alcance estricto de moneda única sin destruir componentes globales reutilizables.
- **Alternativas evaluadas:**
  - Mantener `CurrencyCatalogSheet` abierto en `CreateAccountScreen`: descartado por decisión explícita de alcance (`Q2: A`) hasta implementar la Historia #7.

## 3. Filtrado en vivo del saldo inicial y renderizado del símbolo de moneda (`FR-003`, `SC-003`)
- **Decisión:** Añadir la función pura `AmountValidators.sanitizeAmountInput(input: String): String` en `core/validations/AmountValidators.kt` para conservar únicamente dígitos ASCII (`0..9`), el primer separador decimal (`.` o `,`) y hasta 2 dígitos decimales (descartando letras, signo negativo, separadores adicionales o un 3.er decimal), manteniendo `validateAndParseToCents(...)` para detectar desbordamientos (`Long.MAX_VALUE / 100 - 100`). En `BigAmountInput`, cambiar `KeyboardType.Number` a `KeyboardType.Decimal`, renderizar `currencySymbol` (resuelto vía `CurrencyLoader.getSymbolForCurrency(state.currency)`) junto al texto en un `Row` centrado dentro de `decorationBox` (con ancho mínimo para el cursor cuando está vacío y enfocado), y respaldar `ThousandSeparatorVisualTransformation` con pruebas unitarias de texto transformado y `OffsetMapping`.
- **Justificación:** Previene entradas inválidas en tiempo real sin corromper la visualización ni desfasar el cursor, y muestra el símbolo de la moneda base de forma clara junto al monto.
- **Alternativas evaluadas:**
  - Permitir texto libre y mostrar error debajo del campo: descartado por decisión explícita (`Q4` en `/speckit-clarify`).

## 4. Validación al perder el foco (`onBlur`), actualización en tiempo real y botón `"Crear cuenta"` deshabilitado (`FR-002`, `FR-004`, `SC-003`)
- **Decisión:** Simplificar `CreateAccountUiState` a los campos de Historia 002 (`name`, `type`, `balanceInput`, `currency`, `nameTouched`, `balanceTouched`, `nameError`, `balanceError`, `submitError`, `isSubmitting`) más propiedades derivadas `isFormValid` y `canSubmit = isFormValid && !isSubmitting`. En `CreateAccountScreen`, rastrear `hasBeenFocused` por campo para evitar disparar errores en la composición inicial al usar `onFocusChanged` (invocando `onNameFocusLost()` / `onBalanceFocusLost()` solo en la transición `focused -> unfocused`). Revalidar `name` en vivo si `nameTouched == true` o si excede 50 caracteres; revalidar `balanceInput` en vivo tras `sanitizeAmountInput` para mostrar o limpiar errores de límite máximo.
- **Justificación:** Cumple la validación al perder el foco sin mostrar errores prematuros al abrir la pantalla, limpia el error de inmediato al corregir y mantiene el botón `"Crear cuenta"` deshabilitado hasta que el formulario sea válido.
- **Alternativas evaluadas:**
  - Validar únicamente al pulsar el botón de envío: descartado por decisión explícita (`Q3` en `/speckit-clarify`).

## 5. Prevención de doble envío, recuperación de errores y navegación de retorno (`FR-004`, `FR-005`)
- **Decisión:** En `CreateAccountViewModel.submit()`, aplicar guardia síncrona `if (_uiState.value.isSubmitting) return false`, envolver `accountRepository.createAccount(entity)` en `try/catch` relanzando `CancellationException` y, ante cualquier otra excepción, restaurar `isSubmitting = false` con `submitError = "No se pudo guardar la cuenta. Intenta de nuevo."`. Añadir `onConfirmClick()` que lance `submit()` en `viewModelScope` (conservando `suspend fun submit(): Boolean` para pruebas unitarias). En `CreateAccountNavGraph`, recolectar `viewModel.dismissEvent` en `LaunchedEffect(viewModel)` para ejecutar `navController.popBackStack()`. En `CreateAccountScreen`, añadir `BottomConfirmationBar` fija con `buttonText = "Crear cuenta"`, `enabled = state.canSubmit`, `errorMessage = state.submitError` y `.imePadding()`.
- **Justificación:** Garantiza una única escritura en SQLite ante toques rápidos, recuperación limpia si falla el guardado y retorno automático al panel principal.
- **Alternativas evaluadas:**
  - Navegar directamente desde el clic sin esperar confirmación de persistencia: descartado por riesgo de perder errores de guardado.

## 6. Distinción entre ausencia de cuentas y saldo `$ 0`, más preservación de pestaña en `Empty` (`FR-009`, `FR-011`, `SC-004`)
- **Decisión:** Añadir `selectedTab: DashboardTab = DashboardTab.PATRIMONIO` a `DashboardUiState.Empty`. En `DashboardScreenHost`, leer `initialTab` tanto de `Success` como de `Empty`, y mostrar `EmptyNetWorthMessage` únicamente cuando `state is DashboardUiState.Empty` (nunca por `netWorth == 0L`). Añadir padding inferior con `navigationBarsPadding()` / `contentPadding` en la cuadrícula de cuentas.
- **Justificación:** Distingue con precisión tener 0 cuentas frente a tener cuentas con saldo `$ 0` y evita que la rotación en estado vacío devuelva al usuario a la pestaña `Patrimonio`.
- **Alternativas evaluadas:**
  - Evaluar `accounts.isEmpty()` solo en la vista sin modelarlo en `Empty`: descartado porque `DashboardUiState.Empty` ya representa el estado sin cuentas.

## 7. Código ISO separado en tarjetas, unificación `"BANCARIA"`/`"EFECTIVO"` y botón Ajustes deshabilitado (`FR-010`, `FR-013`, `FR-014`, Principios IV y V)
- **Decisión:** En `NetWorthHeroCard`, mostrar `baseCurrency` como etiqueta visual separada junto al encabezado `"Patrimonio total"` mientras el monto usa `Long.formatMoney(baseCurrency)` sin sufijo ISO. En `AccountCard`, cambiar `"BANCO"` → `"BANCARIA"`, mostrar `account.currency` en la esquina superior derecha como elemento separado y retirar los distintivos diferidos `4x1000` / `% EA`. En `SettingsGearButton` y `DashboardTopBar`, añadir `enabled: Boolean = false` deshabilitando el `IconButton` con tinte `MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)`.
- **Justificación:** Cumple estrictamente el Principio IV (código ISO separado de `formatMoney()`), unifica la terminología aprobada y deja el ícono de Ajustes visible pero visualmente deshabilitado hasta su historia futura.
- **Alternativas evaluadas:**
  - Ocultar `SettingsGearButton`: descartado por decisión explícita (`Q5` en `/speckit-clarify`).
