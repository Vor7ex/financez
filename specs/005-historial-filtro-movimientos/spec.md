# Especificación de Funcionalidad: Historial y Filtro Temporal de Movimientos

**Directorio de Feature**: `specs/005-historial-filtro-movimientos`

**Creado**: 2026-12-11

**Estado**: Borrador validado

**Entrada**: Historia de usuario #5 del backlog ("Como usuario, quiero consultar mi historial y filtrar mis movimientos por períodos de tiempo (fecha o rango específico), para analizar mis ingresos y gastos reales en la sección `Movimientos`. Requiere: #3, #4").

## Escenarios de Usuario y Pruebas *(obligatorio)*

### Historia de Usuario 1 - Consultar el historial cronológico y el resumen de ingresos y gastos del período en `Movimientos` (Prioridad: P1)

Como usuario con movimientos registrados, quiero acceder a la sección `Movimientos` para ver por defecto el resumen de mis ingresos, gastos y balance neto del mes actual junto con el listado cronológico de mis movimientos agrupados por día y poder consultar el detalle completo de cualquiera de ellos, para entender rápidamente cómo se movió mi dinero real.

**Por qué esta prioridad**: Es el propósito central de la historia: dar visibilidad inmediata del flujo real diario y mensual que hasta ahora solo modificaba los saldos de las cuentas sin un historial consultable.

**Prueba independiente**: Con al menos una cuenta y varios gastos e ingresos registrados en distintas fechas del mes actual, abrir la sección `Movimientos` desde la navegación principal y verificar que se muestra el resumen exacto del mes actual (`Ingresos`, `Gastos`, `Balance neto`), el listado ordenado del más reciente al más antiguo agrupado por día, el detalle completo en solo lectura al tocar un movimiento, y la actualización inmediata tras registrar un nuevo gasto o ingreso mediante el botón `+`.

**Escenarios de Aceptación**:

1. **Dado** que el usuario se encuentra en la aplicación con al menos una cuenta registrada, **Cuando** selecciona la sección `Movimientos` en la navegación principal (junto a `Patrimonio` y `Cuentas`), **Entonces** se abre la vista `Movimientos` cargada por defecto en el **mes actual**, manteniendo visible el botón circular flotante central `+` para registrar nuevos gastos o ingresos sin abandonar el contexto.
2. **Dado** que existen movimientos registrados en el mes actual, **Cuando** el usuario visualiza la sección `Movimientos`, **Entonces** observa un bloque de resumen del período activo con tres cifras exactas en la moneda base: total de `Ingresos`, total de `Gastos` y `Balance neto` (ingresos menos gastos, presentado en tinta neutra sin color de alarma cuando sea negativo).
3. **Dado** que existen movimientos en múltiples días del período activo, **Cuando** el usuario recorre el listado, **Entonces** los movimientos aparecen ordenados cronológicamente del más reciente al más antiguo y agrupados bajo encabezados de día legibles en español (`Hoy`, `Ayer`, o fecha formateada incluyendo el año cuando corresponda).
4. **Dado** que un movimiento aparece en el listado, **Cuando** el usuario lo observa, **Entonces** identifica claramente su concepto, la cuenta asociada, su dirección y su monto con el formato monetario oficial (acento verde protagonista con signo `+` e ícono direccional de entrada para ingresos; tono coral/ámbar sutil con signo `-` e ícono direccional de salida para gastos; sin separadores ASCII ni cápsulas coloreadas para metadatos).
5. **Dado** que el usuario toca un movimiento del listado, **Cuando** se abre su vista de detalle, **Entonces** visualiza en modo solo lectura toda la información registrada: tipo (`Ingreso` o `Gasto`), monto con su divisa, concepto completo, cuenta asociada, fecha del movimiento y nota adicional si fue registrada (sin acciones de edición ni eliminación en esta historia).
6. **Dado** que el usuario se encuentra en `Movimientos` y registra un nuevo gasto o ingreso mediante el botón `+`, **Cuando** guarda el movimiento y regresa silenciosamente, **Entonces** el resumen del período y el listado se actualizan de inmediato si la fecha del nuevo movimiento pertenece al período activo.

---

### Historia de Usuario 2 - Filtrar movimientos por mes, fecha específica o rango de fechas (Prioridad: P1)

Como usuario, quiero navegar entre meses pasados y filtrar mis movimientos por una fecha específica o un rango de fechas personalizado, para analizar con precisión mis ingresos y gastos reales de cualquier período pasado.

**Por qué esta prioridad**: La historia exige explícitamente filtrar por períodos de tiempo (fecha o rango específico) para analizar ingresos y gastos reales más allá del mes en curso.

**Prueba independiente**: Con movimientos distribuidos en distintos días y meses anteriores, cambiar entre el modo `Mes` (navegando al mes anterior y regresando), `Fecha específica` (eligiendo un día concreto) y `Rango de fechas` (eligiendo fecha inicio y fecha fin inclusivas), verificando que en cada caso el indicador de período activo, los totales del resumen y el listado agrupado reflejan únicamente los movimientos comprendidos en el filtro y que existe una acción rápida para volver al mes actual.

**Escenarios de Aceptación**:

1. **Dado** que el usuario está en `Movimientos` en el modo `Mes` viendo el mes actual, **Cuando** pulsa el control para ir al mes anterior, **Entonces** el período activo cambia al mes calendario inmediatamente anterior, recalculando al instante `Ingresos`, `Gastos`, `Balance neto` y el listado; al estar en el mes actual, el control para avanzar al mes siguiente permanece deshabilitado o bloqueado para impedir navegar a meses futuros.
2. **Dado** que el usuario abre el selector de filtro temporal y elige `Fecha específica`, **Cuando** selecciona un día válido (hasta la fecha actual del dispositivo), **Entonces** el período activo muestra esa fecha exacta y tanto el resumen como el listado presentan únicamente los movimientos registrados en ese día.
3. **Dado** que el usuario elige `Rango de fechas`, **Cuando** selecciona una fecha de inicio y una fecha de fin válidas (ambas hasta hoy, con fecha de inicio menor o igual que fecha de fin) y confirma el filtro, **Entonces** el resumen y el listado muestran todos los movimientos ocurridos desde el inicio del día inicial hasta el final del día final de forma inclusiva.
4. **Dado** que el usuario tiene activo un período distinto al mes actual (un mes anterior, una fecha específica o un rango de fechas), **Cuando** pulsa la acción rápida de restablecer filtro, **Entonces** vuelve de inmediato al mes actual con su resumen y listado completos.

---

### Historia de Usuario 3 - Estados vacíos claros, validación de fechas y preservación de estado (Prioridad: P2)

Como usuario, quiero ver mensajes claros cuando no tengo cuentas, cuando aún no he registrado movimientos o cuando un período filtrado no tiene registros, que el sistema impida elegir fechas futuras o rangos inválidos, y que conserve mi filtro activo si giro la pantalla, para evitar confusiones durante el análisis.

**Por qué esta prioridad**: Garantiza una experiencia robusta y comprensible en todos los escenarios sin registros o con selecciones temporales límite.

**Prueba independiente**: Probar `Movimientos` sin cuentas registradas, con cuentas pero sin movimientos, con un rango sin movimientos, intentando seleccionar fechas futuras o un rango invertido, y rotando la pantalla con un rango activo para comprobar que el filtro y los datos mostrados se conservan intactos.

**Escenarios de Aceptación**:

1. **Dado** que el usuario no tiene ninguna cuenta registrada, **Cuando** abre `Movimientos`, **Entonces** ve un estado vacío informativo en español que lo guía a crear su primera cuenta, sin mostrar el botón flotante `+`.
2. **Dado** que el usuario tiene al menos una cuenta registrada pero ningún movimiento histórico, **Cuando** abre `Movimientos`, **Entonces** ve un estado vacío claro indicando que aún no hay movimientos registrados y cómo registrar el primero desde `+`.
3. **Dado** que el usuario tiene movimientos históricos pero el mes, fecha específica o rango seleccionado no contiene ninguno, **Cuando** consulta el período, **Entonces** el resumen muestra `$ 0` en `Ingresos`, `Gastos` y `Balance neto`, y el listado presenta un mensaje claro indicando que no hay movimientos en ese período junto con una acción rápida para volver al mes actual o cambiar el filtro.
4. **Dado** que el usuario intenta seleccionar una fecha futura en `Fecha específica` o `Rango de fechas`, o intenta confirmar un rango incompleto o con fecha de inicio posterior a la fecha de fin, **Cuando** interactúa con el selector, **Entonces** el sistema impide elegir fechas futuras y muestra un mensaje claro en español si el rango es inválido o incompleto sin aplicar un filtro inconsistente.
5. **Dado** que el usuario tiene un filtro temporal activo (mes anterior, fecha específica o rango), **Cuando** rota la pantalla o cambia la configuración del dispositivo, **Entonces** el período seleccionado, el resumen y el listado se conservan exactamente igual.

---

### Casos Borde

- **Sin cuentas registradas:** Se muestra guía para crear la primera cuenta y el botón flotante `+` permanece oculto.
- **Con cuentas registradas pero cero movimientos:** Se distingue claramente del estado sin resultados por filtro, invitando a registrar el primer gasto o ingreso desde `+`.
- **Período filtrado sin movimientos:** Resumen en `$ 0` para los tres indicadores y mensaje específico del período vacío con acceso rápido para volver al mes actual.
- **Múltiples movimientos en el mismo día:** Se mantienen agrupados bajo un único encabezado de día y ordenados de forma descendente consistente.
- **Límites inclusivos de fecha y zona horaria local:** Tanto en `Mes`, `Fecha específica` como `Rango de fechas`, los límites incluyen el día completo inicial y final según la fecha local del dispositivo.
- **Movimientos de años anteriores:** Los encabezados de día y la vista de detalle incluyen el año cuando el movimiento pertenece a un año distinto al actual (o en cualquier formato de fecha completa) para evitar ambigüedad.
- **Balance neto negativo:** Cuando `Gastos > Ingresos` en el período, el `Balance neto` muestra el signo `-` con el formato monetario oficial en tinta neutra (sin color rojo de alarma).
- **Textos largos en concepto y nota:** Conceptos de hasta 80 caracteres en la fila del listado se truncan limpiamente con puntos suspensivos sin romper la alineación del monto; en el detalle de solo lectura se muestran completos tanto el concepto como la nota de hasta 200 caracteres.
- **Rango de un solo día y fecha igual a hoy:** Un rango donde fecha inicio = fecha fin funciona de forma equivalente a consultar ese único día inclusivo; tanto `Fecha específica` como `Rango de fechas` permiten seleccionar el día actual.
- **Fechas futuras y rangos invertidos:** El selector bloquea fechas posteriores al día actual; si por interacción del usuario la fecha de inicio supera a la de fin o falta una fecha del rango, se impide aplicar el filtro y se informa en español.
- **Nuevo movimiento registrado desde `Movimientos`:** Si su fecha cae dentro del filtro activo aparece de inmediato y actualiza el resumen; si su fecha cae fuera del filtro activo (por ejemplo, el usuario filtra un mes pasado y registra un gasto de hoy), el filtro activo se respeta sin saltar inesperadamente de período.
- **Volumen alto de movimientos:** El listado desplazable mantiene fluidez con cientos de movimientos acumulados.
- **Rotación de pantalla:** Se preserva el modo de filtro y las fechas seleccionadas.

## Requisitos *(obligatorio)*

### Requisitos Funcionales

- **FR-001**: La aplicación DEBE incluir la sección `Movimientos` en la navegación principal del panel junto a `Patrimonio` y `Cuentas`, manteniendo visible el botón circular flotante central `+` siempre que exista al menos una cuenta registrada.
- **FR-002**: Al abrir `Movimientos`, el período activo por defecto DEBE ser el **mes calendario actual** según la fecha local del dispositivo.
- **FR-003**: La pantalla `Movimientos` DEBE mostrar un resumen consolidado calculado exclusivamente sobre los movimientos del período activo con tres valores en formato monetario oficial: total de `Ingresos`, total de `Gastos` y `Balance neto` (`Ingresos - Gastos`), presentando el balance negativo en tinta neutra sin color de alarma.
- **FR-004**: La pantalla `Movimientos` DEBE mostrar el listado de movimientos del período activo ordenado cronológicamente del más reciente al más antiguo y agrupado por día con encabezados legibles en español (`Hoy`, `Ayer` o fecha formateada incluyendo año cuando corresponda).
- **FR-005**: Cada fila del listado DEBE mostrar el concepto, la cuenta asociada, el indicador direccional y el monto formateado según la convención oficial (acento verde protagonista con `+` para ingresos; tono coral/ámbar sutil con `-` para gastos), sin separadores ASCII ni etiquetas cápsula coloreadas para metadatos.
- **FR-006**: Al pulsar cualquier movimiento del listado, el sistema DEBE abrir una vista de detalle en modo solo lectura con tipo (`Ingreso` o `Gasto`), monto y divisa, concepto completo, cuenta asociada, fecha del movimiento y nota adicional si existe, sin acciones de edición ni eliminación en esta historia.
- **FR-007**: En el modo `Mes`, el usuario DEBE poder navegar hacia meses anteriores y posteriores mediante controles directos, bloqueando el avance más allá del mes actual.
- **FR-008**: El usuario DEBE poder cambiar el filtro temporal a `Fecha específica` (seleccionando un único día hasta la fecha actual) o `Rango de fechas` (seleccionando fecha de inicio y fecha de fin inclusivas, ambas hasta la fecha actual y con `inicio <= fin`), recalculando inmediatamente el resumen y el listado al confirmar el filtro.
- **FR-009**: La pantalla DEBE mostrar de forma clara el período activo actual y ofrecer una acción rápida visible para restablecer el filtro al mes actual cuando el período activo sea distinto al mes en curso.
- **FR-010**: Cuando el usuario registre un nuevo gasto o ingreso desde el botón `+` estando en `Movimientos`, el resumen y el listado DEBEN actualizarse de inmediato si el nuevo movimiento pertenece al período activo, respetando el filtro activo si pertenece a otro período.
- **FR-011**: El sistema DEBE presentar estados vacíos diferenciados en español para: usuario sin cuentas registradas (botón `+` oculto), usuario con cuentas pero sin movimientos históricos, y período filtrado sin movimientos (resumen en `$ 0` y acción rápida para volver al mes actual).
- **FR-012**: El sistema DEBE preservar el filtro temporal activo ante rotaciones de pantalla o cambios de configuración, y presentar el 100% de textos, fechas y mensajes de validación en español natural sin jerga técnica.

### Entidades Clave

- **Movimiento de Cuenta**: Registro financiero individual de tipo `Gasto` o `Ingreso` asociado a una cuenta registrada, con monto exacto hasta el centavo, concepto obligatorio, fecha del movimiento y nota opcional.
- **Período de Consulta**: Criterio temporal activo que delimita los movimientos visibles en `Movimientos`, expresado como mes calendario, fecha específica o rango inclusivo de fechas.
- **Resumen de Período**: Consolidado calculado dinámicamente sobre los movimientos incluidos en el período de consulta activo, compuesto por total de ingresos, total de gastos y balance neto.

## Criterios de Éxito *(obligatorio)*

### Resultados Medibles

- **SC-001**: Un usuario puede abrir `Movimientos`, navegar a un mes anterior o aplicar un filtro de fecha específica o rango de fechas y visualizar el resumen y listado actualizados en menos de 10 segundos.
- **SC-002**: El 100% de los totales mostrados en el resumen (`Ingresos`, `Gastos` y `Balance neto`) coinciden exactamente hasta el centavo con la suma y diferencia de los movimientos visibles en el período activo.
- **SC-003**: El 100% de los movimientos mostrados corresponden exactamente a los límites inclusivos del período seleccionado (mes, día específico o rango de fechas) y aparecen ordenados cronológicamente de más reciente a más antiguo.
- **SC-004**: El 100% de las selecciones temporales inválidas (fechas futuras, rangos incompletos o con inicio posterior al fin) son prevenidas o informadas claramente en español sin alterar el historial, y los tres estados vacíos se muestran correctamente según corresponda.
- **SC-005**: El 100% de la interfaz de `Movimientos` (resumen, encabezados de día, filas de movimientos, detalle y controles de filtro) cumple el formato monetario oficial con tinta neutra para balances negativos, diferenciación cromática ingreso/gasto y español natural sin jerga técnica ni separadores ASCII.

## Supuestos y Límites de Alcance

- **Dependencia previa**: Requiere que el usuario haya completado la configuración de moneda base (Historia #1) y haya registrado cuentas, gastos e ingresos (Historias #2, #3 y #4).
- **Moneda única en esta historia**: Todos los movimientos y totales del resumen operan en la moneda base configurada; el soporte multimoneda y tasa de cambio manual (TRM) queda diferido a las Historias #17 y #18.
- **Zona horaria local**: Los límites de día, mes y rango se evalúan en la fecha y zona horaria local del dispositivo.
- **Fuera de alcance en esta especificación**: Edición o eliminación de movimientos registrados (Historia #8), transferencias entre cuentas (Historia #6), ajustes de saldo (Historia #9), categorías y filtros por categoría (Historia #10), importación de historial legacy CSV (Historia #11), exportación a CSV (Historia #22), búsqueda por texto libre o filtro por cuenta específica, y bloque de movimientos recientes dentro de `Patrimonio`.
