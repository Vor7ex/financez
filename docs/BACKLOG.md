# Backlog de Producto — FinanceZ

## Contexto
Aplicación móvil Android nativa, privada y **local-first**, enfocada en llevar el registro diario y mensual de gastos e ingresos reales con baja fricción, complementado con trazabilidad completa del patrimonio registrado (liquidez, tarjetas de crédito, cajitas de ahorro e inversiones en ETFs), sin presupuestos restrictivos ni la obligación de cargar todo el patrimonio previamente (las cuentas admiten saldos negativos de forma transparente cuando las salidas superan el saldo registrado).

- **Stack:** Kotlin 2.0+, Jetpack Compose (Material 3), ViewModel + StateFlow, Room (SQLite), DataStore Preferences, Inyección Manual (`AppContainer`).
- **Arquitectura de navegación (4 secciones principales):** `Patrimonio` (visión consolidada: liquidez + inversiones), `Movimientos` (historial, filtros y registros legacy), `Cuentas` (bancos, efectivo, cajitas, bróker y tarjetas de crédito) e `Inversiones` (portafolio de ETFs).
- **Decisiones caras:**
  - **Privacidad y conectividad:** Monousuario, sin login, sin nube ni telemetría. **100% Offline estricto en los Releases 1, 2 y 3**; a partir del **Release 4 (Inversiones/ETFs)** se habilita conectividad de red **opcional y exclusiva para consultar precios de mercado** vía API pública con caché offline del último cierre (requerirá enmienda `MINOR` a `.specify/memory/constitution.md` al iniciar el Release 4).
  - **Multimoneda:** Moneda base configurable + cuentas en divisas alternativas con TRM manual por movimiento (prerrequisito para consolidar ETFs en USD).
  - **Idioma:** Español.

---

## Release 1 — Núcleo Diario, Control Total y Migración Legacy *(100% Offline)*
**Meta:** Reemplazar por completo una app tradicional de ingresos/gastos con baja fricción diaria, control para corregir errores e importación del historial acumulado sin contaminar el patrimonio inicial.

1. **[Completada]** Como usuario nuevo, quiero elegir mi moneda base al iniciar la app, para definir la divisa principal de mis registros. *(Spec `001-onboarding-divisa-base`)*
2. **[Completada]** Como usuario, quiero registrar una cuenta de dinero con su saldo inicial, para ver mi patrimonio disponible en el panel principal. Requiere: #1 *(Spec `002-registro-cuenta-patrimonio`)*
3. **[Completada]** Como usuario, quiero registrar un gasto en una cuenta, para reflejar una salida de dinero de mi saldo disponible. Requiere: #2 *(Spec `003-registro-gasto-cuenta`)*
4. **[Completada]** Como usuario, quiero registrar un ingreso en una cuenta, para reflejar una entrada de dinero a mi saldo disponible. Requiere: #2 *(Spec `004-registro-ingreso-cuenta`)*
5. **[Completada]** Como usuario, quiero consultar mi historial y filtrar mis movimientos por períodos de tiempo (fecha o rango específico), para analizar mis ingresos y gastos reales en la sección `Movimientos`. Requiere: #3, #4 *(Spec `005-historial-filtro-movimientos`)*
6. Como usuario, quiero transferir dinero entre mis cuentas de liquidez, para trasladar fondos propios sin generar ingresos ni gastos. Requiere: #2
7. Como usuario, quiero editar o eliminar una cuenta existente, para corregir errores de registro o retirar cuentas que ya no utilizo. Requiere: #2
8. Como usuario, quiero editar o eliminar un movimiento registrado, para corregir errores de captura recalculando automáticamente el saldo de la cuenta afectada. Requiere: #5
9. Como usuario, quiero registrar un ajuste de saldo en una cuenta, para cuadrar mi saldo real con precisión sin distorsionar mis ingresos ni gastos mensuales. Requiere: #5
10. Como usuario, quiero crear categorías personalizadas y clasificar mis movimientos, para analizar mis finanzas según mis propios hábitos. Requiere: #5
11. Como usuario, quiero importar mi historial antiguo (legacy) desde un archivo CSV previamente depurado, para conservar años de registros consultables por fecha sin alterar los saldos actuales de mis cuentas. Requiere: #5, #10

---

## Release 2 — Banca Local, Tarjetas de Crédito y Ahorro *(100% Offline)*
**Meta:** Incorporar las condiciones reales de las cuentas bancarias, el manejo fiel de cupo/pagos de tarjetas de crédito y las cajitas de ahorro con rendimientos.

12. Como usuario, quiero asociar una institución financiera, exención de 4x1000 y tasa efectiva anual a mis cuentas bancarias, para reflejar con precisión sus condiciones bancarias. Requiere: #2
13. Como usuario, quiero registrar consumos con tarjeta de crédito, para controlar mi cupo disponible sin generar un gasto inmediato en mis cuentas líquidas. Requiere: #10, #12
14. Como usuario, quiero registrar el pago de mi tarjeta de crédito desde una cuenta líquida, para imputar el gasto efectivo liberando cupo. Requiere: #13
15. Como usuario, quiero crear cajitas de ahorro con su tasa de interés, para apartar fondos que generen rendimientos. Requiere: #2, #12
16. Como usuario, quiero conciliar el abono periódico de rendimientos en una cajita, para sumar las ganancias netas a mi capital. Requiere: #15

---

## Release 3 — Multimoneda *(100% Offline)*
**Meta:** Gestionar liquidez y movimientos en divisas extranjeras con equivalencia controlada en la moneda base, sentando las bases para inversiones en USD.

17. Como usuario, quiero registrar cuentas en divisas extranjeras, para gestionar fondos fuera de mi moneda base. Requiere: #1, #2
18. Como usuario, quiero registrar la tasa de cambio manual (TRM) en transacciones multidivisa, para calcular su equivalencia exacta en la moneda base. Requiere: #17

---

## Release 4 — Inversiones y ETFs en Tiempo Casi Real *(Local-First + API de Precios Opcional)*
**Meta:** Tratar las inversiones como patrimonio productivo (no como gastos) mediante cuentas bróker, posiciones en ETFs y valoración actualizada casi en tiempo real con respaldo offline.

> **Nota de gobernanza:** Antes de iniciar este release se enmendará `.specify/memory/constitution.md` (`MINOR`) para permitir conectividad opcional restringida exclusivamente a la consulta de cotizaciones de mercado.

19. Como usuario, quiero crear una cuenta bróker y fondearla mediante transferencias desde mis cuentas líquidas, para gestionar el efectivo disponible para invertir sin contarlo como gasto. Requiere: #6, #17, #18
20. Como usuario, quiero registrar compras y ventas de ETFs desde mi cuenta bróker (indicando títulos, precio y comisión), para llevar trazabilidad exacta de mis posiciones y capital invertido. Requiere: #19
21. Como usuario, quiero consultar mi portafolio de ETFs en la sección `Inversiones` con precios actualizados casi en tiempo real vía API (con caché offline del último cierre), viendo valor actual total, capital invertido, ganancia/pérdida (`$` y `%`), detalle por ETF (títulos, precio promedio, precio actual y rendimiento) y su consolidación en `Patrimonio`. Requiere: #20

---

## Release 5 — Portabilidad y Salida de Datos
**Meta:** Permitir el análisis externo y respaldo portátil de todo el historial financiero completo.

22. Como usuario, quiero exportar mis movimientos a un archivo CSV, para analizar mis finanzas en herramientas externas. Requiere: #5, #10, #18
