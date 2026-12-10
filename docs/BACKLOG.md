# Backlog de Producto — FinanceZ

## Contexto
Aplicación móvil Android 100% manual y privada enfocada principalmente en llevar el registro diario y mensual de gastos e ingresos reales con baja fricción, complementado con visibilidad sobre la distribución del patrimonio registrado (sin presupuestos restrictivos y sin obligar a registrar todo el patrimonio previamente; las cuentas admiten saldos negativos cuando las salidas superan el saldo registrado).
Stack: Kotlin 2.0+, Jetpack Compose (Material 3), ViewModel + StateFlow, Room (SQLite), DataStore Preferences, Inyección Manual (`AppContainer`).  
Decisiones caras: 100% Offline / Local-first estricto (sin sincronización en la nube ni auth); Multi-moneda (moneda base configurable + cuentas en divisas alternativas con TRM manual por movimiento); Monousuario; Monoidioma (español).

## Historias de Usuario
1. Como usuario nuevo, quiero elegir mi moneda base al iniciar la app, para definir la divisa principal de mis registros.
2. Como usuario, quiero registrar una cuenta de dinero con su saldo inicial, para ver mi patrimonio disponible en el panel principal. Requiere: #1
3. Como usuario, quiero registrar un gasto en una cuenta, para reflejar una salida de dinero de mi saldo disponible. Requiere: #2
4. Como usuario, quiero registrar un ingreso en una cuenta, para reflejar una entrada de dinero a mi saldo disponible. Requiere: #2
5. Como usuario, quiero consultar el historial cronológico de mis movimientos (gastos e ingresos) y su detalle, para revisar en qué y cuándo se movió mi dinero. Requiere: #3
6. Como usuario, quiero transferir dinero entre mis cuentas de liquidez, para trasladar fondos propios sin generar ingresos ni gastos. Requiere: #2
7. Como usuario, quiero registrar cuentas en divisas extranjeras, para gestionar fondos fuera de mi moneda base. Requiere: #1
8. Como usuario, quiero registrar la tasa de cambio manual en transacciones multidivisa, para calcular su equivalencia en la moneda base. Requiere: #7
9. Como usuario, quiero registrar consumos con tarjeta de crédito, para controlar mi cupo disponible sin generar un gasto inmediato. Requiere: #1
10. Como usuario, quiero registrar el pago de mi tarjeta de crédito desde una cuenta líquida, para imputar el gasto efectivo liberando cupo. Requiere: #9
11. Como usuario, quiero crear cajitas de ahorro con su tasa de interés, para apartar fondos que generen rendimientos. Requiere: #1
12. Como usuario, quiero conciliar el abono periódico de rendimientos en una cajita, para sumar las ganancias netas a mi capital. Requiere: #11
13. Como usuario, quiero crear categorías personalizadas y asignarlas a mis movimientos, para clasificar mis gastos e ingresos según mis propios hábitos. Requiere: #3
14. Como usuario, quiero exportar mis movimientos a un archivo CSV, para analizar mis finanzas en herramientas externas. Requiere: #3
15. Como usuario, quiero editar los datos generales de una cuenta existente (nombre y tipo), para corregir errores de registro o mantener actualizada su información. Requiere: #2
16. Como usuario, quiero asociar una institución financiera, exención de 4x1000 y tasa efectiva anual a mis cuentas bancarias, para reflejar con precisión sus condiciones bancarias. Requiere: #2
17. Como usuario, quiero filtrar mi historial de movimientos por períodos de tiempo (día, mes o rango de fechas), para analizar mis finanzas en un intervalo específico. Requiere: #5
18. Como usuario, quiero editar un movimiento registrado (monto, cuenta, concepto, fecha o nota), para corregir errores y recalcular automáticamente el saldo de la cuenta afectada. Requiere: #5
19. Como usuario, quiero eliminar un movimiento registrado, para descartar registros duplicados o erróneos y revertir automáticamente su impacto en el saldo de la cuenta. Requiere: #5
20. Como usuario, quiero eliminar una cuenta existente, para retirar cuentas que ya no utilizo preservando la integridad de mis registros y saldos. Requiere: #2
21. Como usuario, quiero acceder a una pantalla de Ajustes para consultar y cambiar mi moneda base, para adaptar la aplicación si cambia mi divisa principal. Requiere: #1
