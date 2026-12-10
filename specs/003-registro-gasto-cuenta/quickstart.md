# Guía de Verificación Rápida: Registro de Gasto en una Cuenta

**Feature**: `003-registro-gasto-cuenta`  
**Referencias**: [spec.md](spec.md) · [data-model.md](data-model.md) · [expense-registration-contract.md](contracts/expense-registration-contract.md)

## Prerrequisitos
- JDK 23, Android SDK 35, repositorio en `C:\Users\Juan\Documents\dev\financez`.
- Haber completado la Historia #1 (moneda base configurada) y la Historia #2 (creación manual de cuentas).

## 1. Verificación Automatizada (Unit Tests)
Ejecutar desde la raíz del proyecto:
```powershell
.\gradlew.bat testDebugUnitTest
```
Debe finalizar con `BUILD SUCCESSFUL` ejecutando sin fallos todas las suites, incluyendo `AmountValidationTest`, `ExpenseDateUtilsTest`, `MovementRepositoryTest`, `RegisterExpenseViewModelTest`, `DashboardViewModelTest` y `ThousandSeparatorVisualTransformationTest`.

## 2. Escenarios de Verificación Manual (Emulador / Dispositivo)
1. **Estado inicial sin cuentas:**
   - Abrir el panel principal con 0 cuentas registradas y confirmar que no se crea ninguna cuenta automática ni aparece el botón circular flotante `+`.
2. **Botón circular flotante `+` desplegable:**
   - Crear al menos una cuenta y verificar que aparece el botón `+` en la esquina inferior derecha en `Patrimonio` y `Cuentas`.
   - Pulsarlo para desplegar el menú con únicamente la opción `"Registrar gasto"`.
   - Comprobar que el menú se cierra al tocar fuera, pulsar de nuevo `+`, cambiar de pestaña o usar el botón atrás del sistema, y que el contenido inferior desplazable no queda tapado.
3. **Selección de cuenta (1 cuenta vs. múltiples cuentas):**
   - Con 1 cuenta: verificar que entra al formulario con esa cuenta preseleccionada.
   - Con 2+ cuentas: verificar que inicia sin cuenta seleccionada y que al abrir el selector modal muestra nombre, tipo (`BANCARIA` / `EFECTIVO`), saldo actual e ISO separado.
4. **Validaciones y campos del formulario:**
   - Comprobar que no existe campo de categoría y que la fecha inicia en `"Hoy, ..."`.
   - Verificar que el selector de fecha bloquea días futuros y permite fechas pasadas.
   - Probar monto vacío/`0`/letras/negativos, concepto vacío/`>80` caracteres y nota opcional/`>200` caracteres, confirmando los errores al perder el foco y el botón `"Registrar gasto"` deshabilitado hasta que el formulario sea válido.
5. **Descuento atómico, saldos negativos neutros y retorno silencioso:**
   - Registrar un gasto menor al saldo y verificar el retorno silencioso (sin avisos emergentes) y el descuento inmediato en `Patrimonio` y `Cuentas`.
   - Registrar un gasto mayor al saldo actual y verificar que se guarda libremente dejando la cuenta en negativo con estilo tipográfico neutro (ej. `-$ 30.000`, sin color de alarma).
   - Con saldos mixtos (una cuenta positiva y otra negativa), comprobar que los porcentajes y barras no son negativos ni superan `100%`.
6. **Rotación, cancelación y persistencia:**
   - Rotar la pantalla en el formulario conservando los datos ingresados; cancelar con retroceso sin alterar saldos; cerrar y reabrir la app confirmando que los gastos y saldos persisten intactos.
