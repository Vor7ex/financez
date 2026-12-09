# Guía de Verificación Rápida: Selección Inicial de Moneda Base (Onboarding)

**Feature**: `001-onboarding-divisa-base`  
**Referencias**: [spec.md](spec.md) · [data-model.md](data-model.md) · [onboarding-ui-contract.md](contracts/onboarding-ui-contract.md)

## Prerrequisitos
- JDK 23, Android SDK 35, repositorio en `C:\Users\Juan\Documents\dev\financez`.

## 1. Verificación Automatizada (Unit Tests)
Ejecutar desde la raíz del proyecto:
```powershell
.\gradlew.bat testDebugUnitTest
```
Debe finalizar con `BUILD SUCCESSFUL` ejecutando sin fallos todas las suites, incluyendo `CurrencyCatalogTest`, `MoneyFormatterTest` y `OnboardingViewModelTest`.

## 2. Escenarios de Verificación Manual (Emulador / Dispositivo)
1. **Primer inicio (almacenamiento limpio):**
   - Abrir la app; confirmar que entra directo a la pantalla única de selección sin parpadear ni mostrar pasos introductorios.
   - Verificar que la moneda preseleccionada coincide con el `Locale` del dispositivo (o `COP` si no aplica) y que el subtítulo indica que podrá cambiarse en Ajustes y usar otras divisas en sus cuentas.
   - Verificar en la tarjeta superior el formato sin código ISO repetido (ej. `$ 1.250.000,00` para `COP`, `NT$ 1.250.000,00` para `TWD`, `E£ 1.250.000,00` para `EGP`, sin solaparse con `"Formato de balance"`) y en la barra inferior el botón `"Continuar con <CÓDIGO>"`.
2. **Gesto lúdico de marca:**
   - Deslizar hacia abajo desde el tope superior hasta revelar el logo `FinanceZ` con vibración háptica; deslizar hacia arriba para ocultarlo y comprobar que el scroll vertical normal funciona sin bloqueos.
3. **Catálogo completo y 6.ª moneda:**
   - Pulsar `"Buscar otra divisa"`. Verificar que la moneda activa aparece fijada en la primera posición y el buscador inicia vacío.
   - Escribir `"dolar"` (sin tilde) y confirmar coincidencia con `USD`; escribir `"zzzz"` y confirmar mensaje amigable sin `"404"`.
   - Limpiar búsqueda, elegir una divisa externa (ej. `JPY`) y confirmar que aparece marcada como 6.ª opción en la lista rápida y permanece visible aunque luego se toque `COP` o `USD`.
   - Reabrir el catálogo y confirmar búsqueda vacía y moneda activa fijada arriba.
4. **Rotación de pantalla:**
   - Rotar el dispositivo con una divisa externa seleccionada y confirmar que se conservan la selección y la 6.ª opción; rotar también con el catálogo abierto y texto en el buscador para confirmar que se preserva el filtro activo (`FR-012`).
5. **Confirmación y reapertura:**
   - Pulsar `"Continuar con <CÓDIGO>"`, verificar ingreso al Dashboard, pulsar botón Atrás del sistema (no debe volver al onboarding), cerrar y reabrir la app (debe abrir directo en Dashboard sin parpadeo).
