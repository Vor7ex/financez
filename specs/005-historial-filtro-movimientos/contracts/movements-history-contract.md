# Contrato UI: Historial y Filtro Temporal de Movimientos

## 1. Navegación Principal (`DashboardTopBar`)
- Selector segmentado superior con 3 pestañas en orden: `Patrimonio | Movimientos | Cuentas`, sincronizado con `HorizontalPager`.
- Botón circular flotante central `+` visible siempre que exista al menos una cuenta registrada.

## 2. Tarjeta Mensual en `Patrimonio` (`MonthlyFlowSummaryCard`)
- Visible solo cuando existe al menos una cuenta registrada.
- Muestra título `"Resumen del mes"`, el mes actual y las tres cifras (`Ingresos`, `Gastos`, `Balance neto` en tinta neutra si es negativo).
- Al tocarla, navega directamente a la pestaña `Movimientos`.

## 3. Pestaña `Movimientos` (`MovementsTabContent`)
- **Cabecera de período**:
  - En modo `Month`: `< Mes Año >` con flecha `>` deshabilitada en el mes actual, más botón de filtro.
  - En otros modos: etiqueta del período activo, botón de filtro y acción rápida `"Este mes"` para restablecer.
- **Resumen del período**:
  - Cifras de `Ingresos` (acento verde `primary`), `Gastos` (tono `tertiary`) y `Balance neto` (tinta neutra si es negativo).
  - `Ingresos` y `Gastos` son tocables para alternar `MovementDirectionFilter` (`INCOME` / `EXPENSE` / `ALL`).
- **Listado agrupado por día**:
  - Encabezados `Hoy`, `Ayer` o fecha en español.
  - Filas limpias: ícono direccional, concepto, cuenta asociada, indicador sutil si tiene nota y monto formateado (`+` / `-`), sin separadores ASCII ni cápsulas coloreadas.
- **Estados vacíos**:
  - Sin cuentas: guía para crear la primera cuenta (sin `+`).
  - Con cuentas pero 0 movimientos históricos: invitación a registrar desde `+`.
  - Período sin movimientos: resumen en `$ 0` y acción rápida `"Este mes"`.
  - Filtro de tipo sin coincidencias: mensaje específico con acción para volver a `"Todos"`.

## 4. Hojas Modales
- **Hoja de Filtro (`MovementFilterSheet`)**: atajos rápidos (`Hoy`, `Últimos 7 días`, `Este mes`, `Mes anterior`), `Fecha específica` y `Rango personalizado` (`Desde` / `Hasta` con validación).
- **Hoja de Detalle (`MovementDetailSheet`)**: solo lectura con tipo, monto y divisa, concepto completo, cuenta asociada, fecha y nota (solo si existe).
