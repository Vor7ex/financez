# Guía de Verificación Rápida: Registro de Cuenta con Saldo Inicial y Panel Principal

**Feature**: `002-registro-cuenta-patrimonio`  
**Referencias**: [spec.md](spec.md) · [data-model.md](data-model.md) · [account-dashboard-contract.md](contracts/account-dashboard-contract.md)

## Prerrequisitos
- JDK 23, Android SDK 35, repositorio en `C:\Users\Juan\Documents\dev\financez`.
- Haber completado la Historia 001 (moneda base configurada, ej. `COP`).

## 1. Verificación Automatizada (Unit Tests)
Ejecutar desde la raíz del proyecto:
```powershell
.\gradlew.bat testDebugUnitTest
```
Debe finalizar con `BUILD SUCCESSFUL` ejecutando sin fallos todas las suites, incluyendo `AmountValidationTest`, `ThousandSeparatorVisualTransformationTest`, `AccountRepositoryTest`, `CreateAccountViewModelTest` y `DashboardViewModelTest`.

## 2. Escenarios de Verificación Manual (Emulador / Dispositivo)
1. **Estado inicial sin cuentas y botón de Ajustes:**
   - Entrar al panel principal con 0 cuentas; verificar en `Patrimonio` el saldo `$ 0`, el código `COP` separado y el mensaje con el enlace `"agrega una cuenta"`.
   - Verificar que el ícono de engranaje (Ajustes) en la barra superior es visible pero aparece deshabilitado y no responde al toque.
   - Tocar `"agrega una cuenta"` y confirmar que navega a la pestaña `Cuentas` mostrando la tarjeta punteada `"Nueva cuenta"`.
2. **Formulario de nueva cuenta (campos generales y moneda base):**
   - Tocar `"Nueva cuenta"`; verificar que solo muestra Nombre, Tipo (`Bancaria` / `Efectivo`) y Saldo inicial con la etiqueta de moneda base (`COP`) no clickable.
   - Alternar entre `Bancaria` y `Efectivo` y verificar los placeholders (`"Ej. Ahorros Bancolombia"` vs. `"Ej. Billetera o alcancía"`).
   - Comprobar que `"Crear cuenta"` inicia deshabilitado, que al salir del campo Nombre vacío se muestra error y que al escribir un nombre válido se habilita `"Crear cuenta"`.
   - Escribir letras o `-` en el saldo inicial y comprobar que se ignoran en vivo; escribir `1500000.50` y verificar el símbolo `$` y formato visual `1.500.000,50`.
3. **Creación, saldo `$ 0`, nombres repetidos y orden alfabético:**
   - Crear una cuenta con saldo vacío (`$ 0`), regresar al panel principal y confirmar que en `Patrimonio` desaparece el mensaje de ausencia de cuentas.
   - Crear una segunda cuenta con el mismo nombre y verificar que se permite, ordenándose alfabéticamente en `Cuentas` con etiquetas `"BANCARIA"` / `"EFECTIVO"` y código `COP` separado.
4. **Rotación y persistencia:**
   - Rotar el dispositivo en el formulario y en el panel principal (estando en `Cuentas`, tanto con 0 cuentas como con cuentas) y confirmar que se preserva el estado.
   - Cerrar y reabrir la app y verificar que las cuentas y el patrimonio persisten exactamente.
