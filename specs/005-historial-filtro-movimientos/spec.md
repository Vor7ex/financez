# Especificación de Funcionalidad: Historial y Filtro Temporal de Movimientos

**Directorio de Feature**: `specs/005-historial-filtro-movimientos`

**Creado**: 2026-12-11

**Estado**: Validado (Aclarado y listo para planificación)

**Entrada**: Historia de usuario #5 del backlog ("Como usuario, quiero consultar mi historial y filtrar mis movimientos por períodos de tiempo (fecha o rango específico), para analizar mis ingresos y gastos reales en la sección `Movimientos`. Requiere: #3, #4").

## Clarifications

### Session 2026-12-11

- Q: ¿Cómo debe integrarse la sección `Movimientos` en la navegación principal, considerando que luego llegará `Inversiones` como cuarta sección? → A: Ampliar el selector segmentado superior a 3 pestañas en orden `Patrimonio | Movimientos | Cuentas` sincronizadas con deslizamiento horizontal, manteniendo el botón circular flotante central `+`.
- Q: ¿Cómo debe funcionar el control de filtro temporal en `Movimientos` para equilibrar consulta mensual rápida y filtros por fecha o rango? → A: Cabecera compacta con flechas `< Mes Año >` para navegar mes a mes y botón de filtro que abre una hoja con atajos rápidos (`Hoy`, `Últimos 7 días`, `Este mes`, `Mes anterior`), `Fecha específica` y `Rango personalizado`.
- Q: Al analizar los movimientos del período, ¿debería existir filtro por tipo (`Gastos`/`Ingresos`) o por cuenta además del filtro temporal? → A: Hacer tocables las cifras de `Ingresos` y `Gastos` dentro del resumen del período para aislar solo ingresos o solo gastos en el listado (volver a tocar restaura `Todos`, manteniendo siempre visibles los totales del período), sin añadir controles extra ni filtro por cuenta.
- Q: ¿Cómo debe presentarse el detalle completo de un movimiento (incluyendo su nota) cuando el usuario toca un registro del historial? → A: Hoja modal inferior de solo lectura al tocar una fila; la fila se mantiene limpia con un indicador sutil solo si tiene nota, dejando la hoja preparada para sumar acciones de edición y eliminación en la Historia #8.
- Q: ¿La pestaña `Patrimonio` debe mantenerse enfocada únicamente en el patrimonio actual o incluir también un adelanto del mes/últimos movimientos? → A: Agregar en `Patrimonio` (cuando existen cuentas registradas) una tarjeta compacta de resumen del mes actual (`Ingresos`, `Gastos`, `Balance neto`) que al tocarla navega directamente a `Movimientos`, sin incluir listado de últimos movimientos en `Patrimonio`.

## Escenarios de Usuario y Pruebas *(obligatorio)*

### Historia de Usuario 1 - Consultar el historial cronológico, el resumen del período y el acceso desde `Patrimonio` (Prioridad: P1)

Como usuario con movimientos registrados, quiero acceder a la sección `Movimientos` (y ver un resumen compacto del mes actual en `Patrimonio`) para consultar mis ingresos, gastos y balance neto del mes actual, aislar ingresos o gastos tocando sus totales en el resumen, recorrer el listado cronológico agrupado por día y abrir el detalle completo de cualquier movimiento en una hoja inferior de solo lectura.

**Por qué esta prioridad**: Es el propósito central de la historia: dar visibilidad inmediata del flujo real diario y mensual que hasta ahora solo modificaba los saldos de las cuentas, conectándolo limpiamente desde `Patrimonio`.

**Prueba independiente**: Con al menos una cuenta y varios gastos e ingresos registrados en distintas fechas del mes actual, verificar la tarjeta compacta del mes actual en `Patrimonio` (y que al tocarla navega a `Movimientos`), comprobar las 3 pestañas `Patrimonio | Movimientos | Cuentas` con deslizamiento horizontal, validar el resumen exacto del mes actual (`Ingresos`, `Gastos`, `Balance neto`), tocar `Ingresos` y `Gastos` para filtrar y restaurar el listado, abrir la hoja modal de detalle en solo lectura de un movimiento con nota y registrar un nuevo gasto/ingreso desde `+`.

**Escenarios de Aceptación**:

1. **Dado** que el usuario se encuentra en la aplicación con al menos una cuenta registrada, **Cuando** observa la navegación principal, **Entonces** el selector segmentado superior muestra tres pestañas en orden `Patrimonio | Movimientos | Cuentas` sincronizadas con deslizamiento horizontal y mantiene visible el botón circular flotante central `+`.
2. **Dado** que el usuario tiene al menos una cuenta registrada y se encuentra en `Patrimonio`, **Cuando** observa el panel, **Entonces** visualiza una tarjeta compacta de resumen del mes actual con `Ingresos`, `Gastos` y `Balance neto` (en tinta neutra si es negativo), y al tocarla navega directamente a la sección `Movimientos` (sin mostrar listado de últimos movimientos en `Patrimonio`).
3. **Dado** que existen movimientos registrados en el mes actual, **Cuando** el usuario abre `Movimientos`, **Entonces** la pantalla carga por defecto en el **mes actual** mostrando el resumen del período activo (`Ingresos`, `Gastos` y `Balance neto`, en tinta neutra cuando es negativo) y el listado ordenado del más reciente al más antiguo agrupado bajo encabezados de día legibles en español (`Hoy`, `Ayer` o fecha formateada incluyendo el año cuando corresponda).
4. **Dado** que el usuario observa el resumen del período en `Movimientos`, **Cuando** toca la cifra de `Ingresos` o la cifra de `Gastos`, **Entonces** el listado se filtra inmediatamente para mostrar solo los movimientos de ese tipo manteniendo visibles las cifras del resumen para conservar el contexto; al volver a tocar la cifra activa, se restaura la vista de `Todos` los movimientos del período.
5. **Dado** que un movimiento aparece en el listado, **Cuando** el usuario lo observa, **Entonces** ve una fila limpia con concepto, cuenta asociada, indicador direccional y monto en formato monetario oficial (acento verde protagonista con `+` para ingresos; tono coral/ámbar sutil con `-` para gastos; sin separadores ASCII ni cápsulas coloreadas para metadatos) y un indicador sutil únicamente si el movimiento tiene nota registrada.
6. **Dado** que el usuario toca una fila del listado, **Cuando** se abre el detalle, **Entonces** se despliega una hoja modal inferior en modo solo lectura con tipo (`Ingreso` o `Gasto`), monto con su divisa, concepto completo, cuenta asociada, fecha del movimiento y nota adicional si fue registrada (sin acciones de edición ni eliminación en esta historia).
7. **Dado** que el usuario se encuentra en `Movimientos` y registra un nuevo gasto o ingreso mediante el botón `+`, **Cuando** guarda el movimiento y regresa silenciosamente, **Entonces** el resumen del período y el listado se actualizan de inmediato si la fecha del nuevo movimiento pertenece al período activo.

---

### Historia de Usuario 2 - Filtrar movimientos por mes, atajos rápidos, fecha específica o rango personalizado (Prioridad: P1)

Como usuario, quiero navegar mes a mes desde la cabecera y abrir la hoja de filtros para elegir atajos rápidos (`Hoy`, `Últimos 7 días`, `Este mes`, `Mes anterior`), una fecha específica o un rango de fechas personalizado, para analizar con precisión mis ingresos y gastos reales de cualquier período.

**Por qué esta prioridad**: La historia exige filtrar por períodos de tiempo (fecha o rango específico) combinando agilidad para consultas frecuentes con precisión para rangos arbitrarios.

**Prueba independiente**: Con movimientos distribuidos en distintos días y meses anteriores, navegar con `< Mes Año >`, abrir la hoja de filtro desde el botón de filtro y probar los cuatro atajos rápidos (`Hoy`, `Últimos 7 días`, `Este mes`, `Mes anterior`), `Fecha específica` y `Rango personalizado`, verificando que el indicador del período activo, los totales del resumen y el listado se actualizan exactamente y que existe acción rápida para volver al mes actual.

**Escenarios de Aceptación**:

1. **Dado** que el usuario está en `Movimientos` viendo un mes calendario, **Cuando** pulsa la flecha `<` en la cabecera `< Mes Año >`, **Entonces** cambia al mes inmediatamente anterior recalculando al instante `Ingresos`, `Gastos`, `Balance neto` y el listado; al estar en el mes actual, la flecha `>` permanece deshabilitada para impedir avanzar a meses futuros.
2. **Dado** que el usuario pulsa el botón de filtro en la cabecera, **Cuando** se abre la hoja de filtro temporal, **Entonces** dispone de atajos rápidos (`Hoy`, `Últimos 7 días`, `Este mes`, `Mes anterior`) y de las opciones `Fecha específica` y `Rango personalizado`.
3. **Dado** que el usuario selecciona un atajo rápido o confirma una `Fecha específica` (hasta hoy) o un `Rango personalizado` (fecha inicio y fecha fin inclusivas hasta hoy, con `inicio <= fin`), **Cuando** se aplica el filtro, **Entonces** la hoja se cierra, el indicador de período activo refleja la selección y tanto el resumen como el listado muestran únicamente los movimientos comprendidos en ese período.
4. **Dado** que el usuario tiene activo un período distinto al mes actual, **Cuando** pulsa la acción rápida para restablecer el filtro (o selecciona `Este mes`), **Entonces** vuelve de inmediato al mes actual con su resumen y listado completos.

---

### Historia de Usuario 3 - Estados vacíos claros, validación de fechas y preservación de estado (Prioridad: P2)

Como usuario, quiero ver mensajes claros cuando no tengo cuentas, cuando aún no he registrado movimientos o cuando un período o tipo filtrado no tiene registros, que el sistema impida elegir fechas futuras o rangos inválidos, y que conserve mi filtro activo si giro la pantalla, para evitar confusiones durante el análisis.

**Por qué esta prioridad**: Garantiza una experiencia robusta y comprensible en todos los escenarios sin registros o con selecciones temporales límite.

**Prueba independiente**: Probar `Movimientos` sin cuentas registradas, con cuentas pero sin movimientos, con un rango sin movimientos, con filtro de tipo (`Ingresos` o `Gastos`) sin coincidencias en un período con movimientos del otro tipo, intentando seleccionar fechas futuras o un rango invertido, y rotando la pantalla con un filtro activo para comprobar que todo se conserva intacto.

**Escenarios de Aceptación**:

1. **Dado** que el usuario no tiene ninguna cuenta registrada, **Cuando** abre `Movimientos`, **Entonces** ve un estado vacío informativo en español que lo guía a crear su primera cuenta, sin mostrar el botón flotante `+` (y `Patrimonio` tampoco muestra la tarjeta de resumen mensual).
2. **Dado** que el usuario tiene al menos una cuenta registrada pero ningún movimiento histórico, **Cuando** abre `Movimientos`, **Entonces** ve un estado vacío claro indicando que aún no hay movimientos registrados y cómo registrar el primero desde `+`.
3. **Dado** que el usuario tiene movimientos históricos pero el período seleccionado no contiene ninguno (o el filtro tocable de `Ingresos`/`Gastos` no tiene coincidencias en ese período), **Cuando** consulta la vista, **Entonces** el listado presenta un mensaje claro acorde al caso junto con una acción rápida para restablecer el filtro o volver al mes actual.
4. **Dado** que el usuario intenta seleccionar una fecha futura en `Fecha específica` o `Rango personalizado`, o intenta confirmar un rango incompleto o con fecha de inicio posterior a la fecha de fin, **Cuando** interactúa con la hoja de filtro, **Entonces** el sistema impide elegir fechas futuras y muestra un mensaje claro en español si el rango es inválido o incompleto sin aplicar un filtro inconsistente.
5. **Dado** que el usuario tiene un filtro temporal y/o de tipo (`Ingresos` o `Gastos`) activo, **Cuando** rota la pantalla o cambia la configuración del dispositivo, **Entonces** el período seleccionado, el filtro de tipo, el resumen y el listado se conservan exactamente igual.

---

### Casos Borde

- **Sin cuentas registradas:** `Movimientos` guía a crear la primera cuenta, el botón flotante `+` permanece oculto y `Patrimonio` no muestra tarjeta de resumen mensual.
- **Con cuentas registradas pero cero movimientos:** En `Movimientos` se invita a registrar el primer gasto o ingreso desde `+`; en `Patrimonio` la tarjeta compacta del mes actual muestra `$ 0` en `Ingresos`, `Gastos` y `Balance neto`.
- **Período filtrado sin movimientos:** Resumen en `$ 0` para los tres indicadores y mensaje específico del período vacío con acceso rápido para volver al mes actual.
- **Filtro de tipo sin coincidencias dentro de un período con movimientos:** Si un período tiene solo gastos y el usuario toca `Ingresos` en el resumen, el resumen conserva las cifras del período y el listado muestra un estado vacío específico indicando que no hay ingresos en ese período (con toque en `Ingresos` o acción rápida para volver a `Todos`).
- **Movimiento con o sin nota:** La fila del listado solo muestra el indicador sutil cuando existe nota; en la hoja modal inferior de solo lectura, la sección de nota solo se muestra si el movimiento tiene nota registrada.
- **Múltiples movimientos en el mismo día:** Se mantienen agrupados bajo un único encabezado de día y ordenados de forma descendente consistente.
- **Límites inclusivos de fecha y zona horaria local:** En `Mes`, atajos rápidos (`Hoy`, `Últimos 7 días`, `Este mes`, `Mes anterior`), `Fecha específica` y `Rango personalizado`, los límites incluyen el día completo inicial y final según la fecha local del dispositivo.
- **Movimientos de años anteriores:** Los encabezados de día y la hoja modal de detalle incluyen el año cuando el movimiento pertenece a un año distinto al actual (o en cualquier fecha completa) para evitar ambigüedad.
- **Balance neto negativo:** Cuando `Gastos > Ingresos` en el período (tanto en `Movimientos` como en la tarjeta compacta de `Patrimonio`), el `Balance neto` muestra el signo `-` con el formato monetario oficial en tinta neutra (sin color de alarma).
- **Textos largos en concepto y nota:** Conceptos de hasta 80 caracteres en la fila del listado se truncan limpiamente con puntos suspensivos sin romper la alineación del monto; en la hoja modal de solo lectura se muestran completos tanto el concepto como la nota de hasta 200 caracteres.
- **Rango de un solo día y fecha igual a hoy:** Un rango donde fecha inicio = fecha fin funciona de forma equivalente a consultar ese único día inclusivo; tanto `Fecha específica` como `Rango personalizado` permiten seleccionar el día actual.
- **Fechas futuras y rangos invertidos:** El selector bloquea fechas posteriores al día actual; si la fecha de inicio supera a la de fin o falta una fecha del rango, se impide aplicar el filtro y se informa en español.
- **Nuevo movimiento registrado desde `Movimientos`:** Si su fecha cae dentro del filtro activo aparece de inmediato y actualiza el resumen; si su fecha cae fuera del filtro activo, el filtro activo se respeta sin saltar inesperadamente de período.
- **Volumen alto de movimientos:** El listado desplazable mantiene fluidez con cientos de movimientos acumulados.
- **Rotación de pantalla:** Se preserva el período temporal activo y el filtro de tipo (`Todos`, `Ingresos` o `Gastos`).

## Requisitos *(obligatorio)*

### Requisitos Funcionales

- **FR-001**: La aplicación DEBE ampliar el selector segmentado superior de la navegación principal a tres pestañas en orden `Patrimonio | Movimientos | Cuentas` sincronizadas con deslizamiento horizontal, manteniendo visible el botón circular flotante central `+` siempre que exista al menos una cuenta registrada.
- **FR-002**: Al abrir `Movimientos`, el período activo por defecto DEBE ser el **mes calendario actual** según la fecha local del dispositivo.
- **FR-003**: La pantalla `Movimientos` DEBE mostrar un resumen consolidado calculado exclusivamente sobre los movimientos del período activo con tres valores en formato monetario oficial: total de `Ingresos`, total de `Gastos` y `Balance neto` (`Ingresos - Gastos`), presentando el balance negativo en tinta neutra sin color de alarma.
- **FR-004**: La pantalla `Movimientos` DEBE mostrar el listado de movimientos del período activo ordenado cronológicamente del más reciente al más antiguo y agrupado por día con encabezados legibles en español (`Hoy`, `Ayer` o fecha formateada incluyendo año cuando corresponda).
- **FR-005**: Cada fila del listado DEBE mantenerse visualmente limpia mostrando concepto, cuenta asociada, indicador direccional, monto en formato monetario oficial (acento verde protagonista con `+` para ingresos; tono coral/ámbar sutil con `-` para gastos) y un indicador sutil únicamente si el movimiento tiene nota, sin separadores ASCII ni etiquetas cápsula coloreadas para metadatos.
- **FR-006**: Al pulsar cualquier movimiento del listado, el sistema DEBE abrir una hoja modal inferior en modo solo lectura con tipo (`Ingreso` o `Gasto`), monto y divisa, concepto completo, cuenta asociada, fecha del movimiento y nota adicional si existe, sin acciones de edición ni eliminación en esta historia.
- **FR-007**: La cabecera de `Movimientos` DEBE incluir controles directos `< Mes Año >` para navegar mes a mes (bloqueando el avance más allá del mes actual) y un botón de filtro que abra una hoja de selección temporal.
- **FR-008**: La hoja de filtro temporal DEBE ofrecer atajos rápidos (`Hoy`, `Últimos 7 días`, `Este mes`, `Mes anterior`), `Fecha específica` (un único día hasta hoy) y `Rango personalizado` (fecha inicio y fecha fin inclusivas hasta hoy, con `inicio <= fin`), recalculando inmediatamente el resumen y el listado al confirmar.
- **FR-009**: La pantalla DEBE mostrar de forma clara el período activo actual y ofrecer una acción rápida visible para restablecer el filtro al mes actual cuando el período activo sea distinto al mes en curso.
- **FR-010**: Cuando el usuario registre un nuevo gasto o ingreso desde el botón `+` estando en `Movimientos`, el resumen y el listado DEBEN actualizarse de inmediato si el nuevo movimiento pertenece al período activo, respetando el filtro activo si pertenece a otro período.
- **FR-011**: El sistema DEBE presentar estados vacíos diferenciados en español para: usuario sin cuentas registradas (botón `+` oculto), usuario con cuentas pero sin movimientos históricos, período filtrado sin movimientos (resumen en `$ 0` y acción rápida para volver al mes actual) y filtro de tipo (`Ingresos`/`Gastos`) sin coincidencias dentro de un período con movimientos del otro tipo.
- **FR-012**: El sistema DEBE preservar el período temporal y el filtro de tipo activos ante rotaciones de pantalla o cambios de configuración, y presentar el 100% de textos, fechas y mensajes de validación en español natural sin jerga técnica.
- **FR-013**: Las cifras de `Ingresos` y `Gastos` dentro del resumen del período en `Movimientos` DEBEN ser tocables para filtrar el listado mostrando únicamente ingresos o únicamente gastos (manteniendo visibles los totales del período para conservar el contexto), y volver a tocar la cifra activa DEBE restaurar `Todos` los movimientos del período, sin añadir barras de filtros extra ni filtro por cuenta en esta historia.
- **FR-014**: Cuando exista al menos una cuenta registrada, la pestaña `Patrimonio` DEBE mostrar una tarjeta compacta de resumen del mes actual (`Ingresos`, `Gastos` y `Balance neto` en tinta neutra si es negativo) que al tocarla navegue directamente a la sección `Movimientos`, sin incluir listado de últimos movimientos en `Patrimonio`.

### Entidades Clave

- **Movimiento de Cuenta**: Registro financiero individual de tipo `Gasto` o `Ingreso` asociado a una cuenta registrada, con monto exacto hasta el centavo, concepto obligatorio, fecha del movimiento y nota opcional.
- **Período de Consulta**: Criterio temporal activo que delimita los movimientos visibles en `Movimientos` (mes calendario, atajo rápido, fecha específica o rango inclusivo de fechas) junto con el filtro opcional de dirección (`Todos`, `Ingresos` o `Gastos`).
- **Resumen de Período**: Consolidado calculado dinámicamente sobre los movimientos incluidos en el período de consulta activo, compuesto por total de ingresos, total de gastos y balance neto.

## Criterios de Éxito *(obligatorio)*

### Resultados Medibles

- **SC-001**: Un usuario puede abrir `Movimientos` (directamente o tocando la tarjeta mensual en `Patrimonio`), navegar a un mes anterior o aplicar un atajo rápido, fecha específica o rango personalizado y visualizar el resumen y listado actualizados en menos de 10 segundos.
- **SC-002**: El 100% de los totales mostrados en el resumen (`Ingresos`, `Gastos` y `Balance neto`, tanto en `Movimientos` como en la tarjeta mensual de `Patrimonio`) coinciden exactamente hasta el centavo con la suma y diferencia de los movimientos del período activo.
- **SC-003**: El 100% de los movimientos mostrados corresponden exactamente a los límites inclusivos del período seleccionado y al filtro de tipo activo (`Todos`, `Ingresos` o `Gastos`), ordenados cronológicamente de más reciente a más antiguo.
- **SC-004**: El 100% de las selecciones temporales inválidas (fechas futuras, rangos incompletos o con inicio posterior al fin) son prevenidas o informadas claramente en español sin alterar el historial, y todos los estados vacíos se muestran correctamente según corresponda.
- **SC-005**: El 100% de la interfaz (`Patrimonio` con su tarjeta mensual, `Movimientos`, encabezados de día, filas limpias, hoja modal inferior de solo lectura y controles de filtro) cumple el formato monetario oficial con tinta neutra para balances negativos, diferenciación cromática ingreso/gasto y español natural sin jerga técnica ni separadores ASCII.

## Supuestos y Límites de Alcance

- **Dependencia previa**: Requiere que el usuario haya completado la configuración de moneda base (Historia #1) y haya registrado cuentas, gastos e ingresos (Historias #2, #3 y #4).
- **Moneda única en esta historia**: Todos los movimientos y totales del resumen operan en la moneda base configurada; el soporte multimoneda y tasa de cambio manual (TRM) queda diferido a las Historias #17 y #18.
- **Zona horaria local**: Los límites de día, mes, atajos rápidos y rango se evalúan en la fecha y zona horaria local del dispositivo.
- **Fuera de alcance en esta especificación**: Edición o eliminación de movimientos registrados (Historia #8), transferencias entre cuentas (Historia #6), ajustes de saldo (Historia #9), categorías y filtros por categoría (Historia #10), importación de historial legacy CSV (Historia #11), exportación a CSV (Historia #22), búsqueda por texto libre o filtro por cuenta específica, y bloque de listado de últimos movimientos dentro de `Patrimonio`.
