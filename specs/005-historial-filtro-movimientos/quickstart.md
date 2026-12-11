# Guía de Validación Rápida: Historial y Filtro Temporal de Movimientos

## Prerrequisitos
- Moneda base configurada (Historia #1) y al menos una cuenta registrada (Historia #2).
- Gastos (Historia #3) e ingresos (Historia #4) registrados en distintas fechas.

## Comandos de Verificación
```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

## Escenarios de Validación Manual
1. **Navegación y tarjeta en `Patrimonio`**: Verificar las 3 pestañas `Patrimonio | Movimientos | Cuentas`, tocar la tarjeta `"Resumen del mes"` en `Patrimonio` y confirmar navegación a `Movimientos`.
2. **Resumen y filtro tocable**: Tocar `Ingresos` y `Gastos` en el resumen para aislar cada tipo y volver a tocar para restaurar `Todos`.
3. **Filtro temporal**: Navegar con `< Mes Año >`, abrir la hoja de filtro y probar `Hoy`, `Últimos 7 días`, `Mes anterior`, `Fecha específica` y `Rango personalizado`.
4. **Detalle en solo lectura**: Tocar un movimiento con nota y verificar la hoja modal inferior sin botones de edición/eliminación.
5. **Estados vacíos**: Probar un rango sin movimientos y verificar el resumen en `$ 0` y la acción rápida `"Este mes"`.
