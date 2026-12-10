# Guía de Verificación Rápida: Registro de Ingreso en una Cuenta

**Feature**: `004-registro-ingreso-cuenta`  
**Referencias**: [spec.md](spec.md) · [data-model.md](data-model.md) · [income-registration-contract.md](contracts/income-registration-contract.md)

## Prerrequisitos
- JDK 23, Android SDK 35, repositorio en `C:\Users\Juan\Documents\dev\financez`.
- Haber completado las Historias #1 (moneda base), #2 (creación manual de cuentas) y #3 (registro de gastos).

## 1. Verificación Automatizada (Unit Tests y Build)
Ejecutar desde la raíz del proyecto:
```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```
Debe finalizar con `BUILD SUCCESSFUL` ejecutando sin fallos todas las suites, incluyendo `MovementDateUtilsTest`, `MovementRepositoryTest`, `RegisterIncomeViewModelTest`, `RegisterExpenseViewModelTest`, `DashboardViewModelTest`, `AmountValidationTest` y `ThemeTypographyTest`.

## 2. Escenarios de Verificación Manual (Emulador / Dispositivo)
1. **Estado inicial sin cuentas:**
   - Abrir el panel principal con 0 cuentas registradas y confirmar que no se crea ninguna cuenta automática ni aparece el botón circular flotante central `+`.
2. **Menú rápido `+` ergonómico y diferenciado:**
   - Crear al menos una cuenta y pulsar `+` en `Patrimonio` o `Cuentas`.
   - Verificar que `"Registrar ingreso"` aparece arriba en verde protagonista (`↙`) y `"Registrar gasto"` abajo más cerca del pulgar en ámbar/coral sutil (`↗`), sin opción `"Transferir"`.
   - Comprobar que tocar fuera, pulsar de nuevo `+`, cambiar de pestaña o usar atrás cierra el menú sin navegar.
3. **Diferenciación cromática en formularios:**
   - Abrir `"Registrar ingreso"`: bloque de monto en verde protagonista con prefijo `"+"`.
   - Abrir `"Registrar gasto"`: bloque de monto en ámbar/coral sutil con prefijo `"-"`, claramente distinto de los errores de validación en rojo coral.
   - Abrir `"Nueva cuenta"`: bloque de monto en tinta neutra sin prefijo.
4. **Selección de cuenta (1 cuenta vs. múltiples cuentas):**
   - Con 1 cuenta: preseleccionada automáticamente.
   - Con 2+ cuentas: inicia sin preselección; el selector muestra nombre, tipo (`Bancaria` / `Efectivo`), código ISO y saldo actual formateado (sin vista previa del saldo proyectado).
5. **Validaciones, fecha y retroalimentación:**
   - Verificar que no hay campo de categoría, ni chips de concepto, ni texto `"(opcional)"` en Nota.
   - Verificar fecha inicial en `"Hoy, ..."`, fechas pasadas permitidas y fechas futuras bloqueadas.
   - Pulsar `"Guardar ingreso"` con el formulario incompleto y confirmar háptica, sacudida y revelación de errores en español.
6. **Suma atómica, recuperación desde negativo y retorno silencioso:**
   - Registrar un ingreso sobre una cuenta negativa (ej. `-$ 30.000` + `$ 10.000` → `-$ 20.000`; + `$ 30.000` → `$ 0`; + `$ 50.000` → `$ 20.000`).
   - Confirmar retorno silencioso al panel principal (sin toast, sin deshacer, sin resumen mensual), actualización inmediata de saldos, tinta neutra en negativos remanentes y recálculo de porcentajes/barras entre `0%` y `100%`.
7. **Rotación, cancelación, doble pulsación y persistencia:**
   - Rotar pantalla conservando el borrador; cancelar con retroceso sin alterar saldos; confirmar que doble pulsación no duplica el ingreso y que los datos persisten tras cerrar y reabrir la app.
