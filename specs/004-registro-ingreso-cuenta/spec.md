# Especificación de Funcionalidad: Registro de Ingreso en una Cuenta

**Directorio de Feature**: `specs/004-registro-ingreso-cuenta`

**Creado**: 2026-12-10

**Estado**: Borrador validado (Listo para aclaración o planificación)

**Entrada**: Historia de usuario #4 del backlog ("Como usuario, quiero registrar un ingreso en una cuenta, para reflejar una entrada de dinero a mi saldo disponible. Requiere: #2").

## Escenarios de Usuario y Pruebas *(obligatorio)*

### Historia de Usuario 1 - Registrar un ingreso y sumarlo al saldo de una cuenta (Prioridad: P1)

Como usuario con al menos una cuenta registrada, quiero registrar un ingreso desde el panel principal indicando el monto, la cuenta de destino, el concepto, la fecha y una nota opcional, para reflejar inmediatamente la entrada real de dinero en mi cuenta sin fricción.

**Por qué esta prioridad**: Es el núcleo del registro diario y mensual de entradas efectivas; permite mantener actualizado el saldo disponible de cada cuenta manteniendo trazabilidad directa con las cuentas creadas por el usuario.

**Prueba independiente**: Con al menos una cuenta registrada con saldo conocido, pulsar el botón circular flotante central `+` en el panel principal, elegir `"Registrar ingreso"`, seleccionar la cuenta de destino, ingresar un monto mayor a cero y un concepto válido, confirmar el guardado y verificar que el ingreso queda persistido y el saldo de esa cuenta aumenta exactamente por el monto registrado (incluyendo la recuperación parcial o total desde un saldo negativo).

**Escenarios de Aceptación**:

1. **Dado** que el usuario tiene al menos una cuenta registrada y se encuentra en el panel principal (`Patrimonio` o `Cuentas`), **Cuando** pulsa el botón circular flotante central `+`, **Entonces** se despliega el menú de acciones rápidas mostrando exactamente dos opciones activas: `"Registrar gasto"` y `"Registrar ingreso"` (sin mostrar opciones futuras deshabilitadas como `"Transferir"`); al tocar fuera del menú, pulsar de nuevo el botón `+`, cambiar de pestaña o usar retroceso, el menú se cierra sin navegar.
2. **Dado** que el usuario selecciona `"Registrar ingreso"` en el menú desplegable, **Cuando** abre el formulario de nuevo ingreso, **Entonces** el menú se cierra y el formulario muestra únicamente: monto en la moneda de la cuenta seleccionada (con su código ISO en elemento visual separado), cuenta de destino (preseleccionada automáticamente si solo existe una cuenta, o pendiente de selección explícita si existen varias, mostrando nombre, tipo `Bancaria` o `Efectivo`, código de divisa y saldo actual formateado), concepto obligatorio, fecha preseleccionada en el día actual (editable para fechas pasadas) y nota adicional sin etiquetas aclaratorias de reglas internas (sin campo de categoría).
3. **Dado** que el usuario selecciona una cuenta, ingresa un monto válido estrictamente mayor a cero, escribe un concepto válido (no vacío tras recortar espacios y de hasta 80 caracteres) y opcionalmente ajusta la fecha (hasta el día actual) o agrega una nota (hasta 200 caracteres), **Cuando** pulsa el botón inferior fijo `"Guardar ingreso"`, **Entonces** el sistema bloquea nuevos toques mientras guarda de forma atómica el ingreso y la suma exacta en el saldo de la cuenta y, al finalizar, regresa de forma silenciosa y automática al panel principal sin avisos temporales emergentes, mostrando los saldos actualizados al instante.
4. **Dado** que el usuario registra un ingreso sobre una cuenta con saldo negativo (por ejemplo, `-$ 30.000`) por un monto menor, igual o mayor al saldo negativo (por ejemplo, `$ 10.000`, `$ 30.000` o `$ 50.000`), **Cuando** confirma el guardado, **Entonces** el sistema suma el monto directamente dejando la cuenta con el saldo resultante exacto (`-$ 20.000`, `$ 0` o `$ 20.000`).
5. **Dado** que el usuario registra un ingreso en una fecha anterior al día actual (por ejemplo, ayer), **Cuando** confirma el guardado, **Entonces** el ingreso conserva la fecha elegida por el usuario y suma igualmente el monto al saldo actual de la cuenta.

---

### Historia de Usuario 2 - Reflejar inmediatamente el impacto del ingreso en el panel principal y su distribución (Prioridad: P1)

Como usuario que acaba de registrar un ingreso, quiero ver reflejado al instante el aumento de mi saldo en el panel principal y el recálculo de mi distribución patrimonial —incluyendo cuando una cuenta pasa de saldo negativo o en cero a saldo positivo—, para confirmar visualmente el estado exacto de mis cuentas registradas.

**Por qué esta prioridad**: Al regresar de forma silenciosa al panel principal sin listado de movimientos todavía, la actualización inmediata de los saldos, totales y barras proporcionales es la confirmación directa de que la entrada de dinero se aplicó con exactitud.

**Prueba independiente**: Tras guardar ingresos sobre cuentas con saldo positivo, en cero y negativo, comprobar en las pestañas `Patrimonio` y `Cuentas` que todos los montos, los totales de `Bancaria` / `Efectivo`, los porcentajes de distribución y las barras proporcionales se actualizan al instante y persisten intactos tras cerrar y reabrir la aplicación.

**Escenarios de Aceptación**:

1. **Dado** que el usuario regresa silenciosamente al panel principal tras registrar un ingreso, **Cuando** observa las pestañas `Patrimonio` y `Cuentas`, **Entonces** el patrimonio total consolidado, los totales de `Bancaria` y `Efectivo`, la lista de distribución por cuenta y la tarjeta de la cuenta afectada reflejan inmediatamente la suma exacta del ingreso sin reiniciar la aplicación ni mostrar avisos emergentes.
2. **Dado** que una cuenta que tenía saldo negativo o en cero pasa a tener saldo positivo tras registrar un ingreso, **Cuando** el usuario consulta la distribución en `Patrimonio`, **Entonces** esa cuenta deja de mostrar `0%` sin barra y se integra de inmediato en los porcentajes y barras proporcionales calculados únicamente sobre la suma de saldos positivos (manteniendo estilo tipográfico neutro en cualquier cuenta que continúe con saldo negativo y sin que la suma de porcentajes supere `100%`).
3. **Dado** que el usuario ha registrado uno o más ingresos y cierra completamente la aplicación, **Cuando** la vuelve a abrir, **Entonces** tanto los ingresos registrados como los saldos resultantes se conservan intactos.

---

### Historia de Usuario 3 - Validar entradas, dar retroalimentación inmediata y prevenir registros inconsistentes (Prioridad: P2)

Como usuario, quiero que el sistema impida registrar montos inválidos, campos obligatorios vacíos, fechas futuras o envíos duplicados, me indique con claridad qué falta si intento guardar incompleto, y oculte el acceso de registro mientras no tenga cuentas creadas, para evitar errores silenciosos o registros huérfanos.

**Por qué esta prioridad**: Protege la integridad numérica de los ingresos, mantiene la trazabilidad 1:1 con cuentas reales y ofrece una experiencia consistente y clara al usuario.

**Prueba independiente**: Verificar que sin cuentas registradas no se crean cuentas automáticas y no aparece el botón flotante `+`; con cuentas registradas, probar monto vacío o cero, caracteres no numéricos, concepto vacío o mayor a 80 caracteres, nota mayor a 200 caracteres, cierre del selector de cuentas sin selección, pulsación del botón `"Guardar ingreso"` con el formulario incompleto, fecha futura y doble pulsación rápida al confirmar.

**Escenarios de Aceptación**:

1. **Dado** que el usuario no tiene ninguna cuenta registrada, **Cuando** visualiza el panel principal (`Patrimonio` o `Cuentas`), **Entonces** el sistema no crea cuentas automáticas ni muestra el botón circular flotante `+`, manteniendo únicamente la guía para crear su primera cuenta.
2. **Dado** que el usuario deja el monto vacío o en cero, excede el límite máximo permitido, deja el concepto vacío o superior a 80 caracteres, excede 200 caracteres en la nota, o cierra el selector de cuentas sin elegir una cuando tiene varias cuentas, **Cuando** sale del campo o cierra el selector, **Entonces** el sistema muestra el mensaje de error en español junto al campo correspondiente y actualiza o limpia el error en tiempo real mientras el usuario corrige.
3. **Dado** que el usuario pulsa el botón `"Guardar ingreso"` mientras el formulario está incompleto o tiene errores, **Cuando** se procesa el toque, **Entonces** el sistema no guarda el registro, ofrece retroalimentación táctil y visual inmediata y revela los mensajes de error en todos los campos obligatorios pendientes o inválidos.
4. **Dado** que el usuario intenta escribir caracteres no numéricos, signos negativos, más de un separador decimal o más de 2 cifras decimales en el campo de monto, **Cuando** escribe, **Entonces** dichos caracteres se descartan en vivo sin corromper la visualización ni desfasar el cursor.

---

### Casos Borde

- **Usuario sin cuentas registradas:** No se crea ninguna cuenta automática por defecto ni se permiten ingresos sin cuenta asociada; el botón flotante `+` permanece oculto hasta que el usuario cree manualmente su primera cuenta.
- **Monto igual a cero o vacío:** Un ingreso vacío o igual a `0` NO es válido; al perder el foco o al intentar guardar debe mostrar un mensaje claro indicando que el monto debe ser mayor a cero.
- **Recuperación parcial o total desde saldo negativo:** Sumar un ingreso a una cuenta negativa actualiza el saldo exacto (pudiendo seguir negativo, quedar en `$ 0` o pasar a positivo) y recalcula de inmediato la distribución porcentual sobre saldos positivos sin generar porcentajes negativos ni superar `100%`.
- **Límite numérico máximo al acumular saldos positivos:** Si sumar un ingreso llevara el saldo resultante de la cuenta por encima del límite numérico máximo soportado, el sistema impide el guardado sin alterar el saldo existente, rehabilita el botón `"Guardar ingreso"` y muestra un mensaje claro en español natural conservando el borrador para reintentar.
- **Menú desplegable del botón central `+`:** En esta historia despliega únicamente las opciones activas `"Registrar gasto"` y `"Registrar ingreso"` (sin botones inactivos). Tocar fuera del menú desplegado, pulsar de nuevo `+`, cambiar de pestaña o usar retroceso cierra el menú sin navegar; el desplazamiento inferior en el panel principal conserva espacio suficiente para que el botón flotante no impida leer el contenido inferior de las pestañas.
- **Retorno silencioso tras guardar:** Al confirmarse el guardado, el formulario regresa directamente al panel principal sin mostrar avisos temporales emergentes ni botón de deshacer; la confirmación visual para el usuario es la actualización inmediata de los saldos.
- **Separadores decimales y de miles en tiempo real:** El usuario puede ingresar decimales usando punto (`.`) o coma (`,`), limitados a un máximo de 2 cifras decimales; visualmente los millares se separan con punto (`.`) y el separador decimal se muestra siempre con coma (`,`) sin desfasar el cursor.
- **Concepto con espacios laterales o solo espacios:** Los espacios iniciales y finales del concepto (y de la nota si existe) se recortan al guardar; un concepto compuesto únicamente por espacios se rechaza como obligatorio; máximo 80 caracteres.
- **Nota vacía o solo espacios:** Al ser opcional, si queda vacía o solo con espacios se guarda como ausente sin bloquear el formulario ni mostrar etiquetas aclaratorias de reglas internas; si supera 200 caracteres muestra error de validación.
- **Fecha futura:** El selector de fecha impide elegir fechas posteriores al día actual del dispositivo; por defecto se inicializa en la fecha actual y las fechas pasadas suman igualmente al saldo actual.
- **Una sola cuenta vs. múltiples cuentas:** Cuando el usuario tiene exactamente una cuenta, esta se preselecciona automáticamente para reducir pasos; cuando tiene varias cuentas, ninguna se preselecciona a ciegas y el selector muestra nombre, tipo (`Bancaria` / `Efectivo`), código de divisa y saldo actual formateado (con signo negativo en estilo neutro si aplica) de cada una para que el usuario elija conscientemente.
- **Atomicidad y fallo inesperado al guardar:** El registro del ingreso y la actualización del saldo de la cuenta deben completarse juntos o no aplicarse ninguno de los dos; ante un fallo inesperado en el almacenamiento local, el saldo no se altera, el botón `"Guardar ingreso"` se rehabilita y se muestra un mensaje breve en lenguaje cotidiano conservando el borrador para reintentar.
- **Doble pulsación rápida al confirmar:** Pulsar repetidamente `"Guardar ingreso"` mientras se procesa el guardado debe ejecutar una única operación, evitando ingresos duplicados y dobles abonos en el saldo.
- **Rotación de pantalla o cambio de configuración:** El formulario conserva la cuenta seleccionada, el monto ingresado, el concepto, la fecha y la nota sin reiniciarse.
- **Retroceso desde el formulario:** Usar la flecha superior de regreso o el botón atrás del sistema descarta el borrador sin registrar ningún ingreso ni alterar saldos, regresando al panel principal.

## Requisitos *(obligatorio)*

### Requisitos Funcionales

- **FR-001**: Cuando exista al menos una cuenta registrada, el panel principal DEBE mostrar un botón circular flotante central (`+`) que, al pulsarse, despliegue un menú extensible de acciones de movimiento mostrando exactamente dos acciones activas: `"Registrar gasto"` y `"Registrar ingreso"` (sin mostrar opciones futuras deshabilitadas como `"Transferir"`, que se incorporará en la Historia #6); tocar fuera, pulsar de nuevo el botón, cambiar de pestaña o usar retroceso DEBE cerrar el menú sin navegar.
- **FR-002**: Todo ingreso DEBE estar asociado obligatoriamente a una cuenta registrada creada explícitamente por el usuario (el sistema NO DEBE crear cuentas automáticas por defecto ni permitir ingresos sin cuenta). Cuando no exista ninguna cuenta registrada, el sistema NO DEBE mostrar el botón circular flotante central `+`.
- **FR-003**: El formulario de registro de ingreso DEBE permitir seleccionar la cuenta de destino entre las cuentas registradas del usuario (mostrando nombre, tipo `Bancaria` / `Efectivo`, código de divisa y saldo actual formateado —incluyendo signo negativo en estilo neutro si corresponde—, preseleccionándola automáticamente si solo existe una cuenta y requiriendo selección explícita cuando existan múltiples cuentas).
- **FR-004**: El campo de monto del ingreso DEBE ser obligatorio, exigir un valor estrictamente mayor a cero (`> 0`), filtrar en vivo la escritura permitiendo únicamente dígitos, un único separador decimal (`.` o `,`) y hasta 2 decimales (sin signos negativos), rechazar montos que excedan el límite máximo permitido, mostrar el símbolo de la moneda de la cuenta seleccionada (con su código ISO en elemento separado) y formatear millares con punto (`.`) y decimales con coma (`,`) en tiempo real sin alterar la posición del cursor.
- **FR-005**: El formulario DEBE solicitar únicamente los campos generales del ingreso: monto, cuenta de destino, concepto obligatorio (no vacío tras recortar espacios, máximo 80 caracteres, con ejemplos cotidianos de ingreso como nómina, venta o reembolso), fecha del ingreso preseleccionada en el día actual y editable únicamente hasta la fecha actual (sin fechas futuras), y nota adicional opcional (máximo 200 caracteres, sin mostrar textos que filtren reglas internas como `"(opcional)"`). El formulario NO DEBE mostrar ni exigir selección de categoría en esta historia (diferida a la Historia #13).
- **FR-006**: El formulario DEBE validar cada campo al perder el foco (o al cerrar el selector de cuentas sin selección cuando hay múltiples cuentas) y actualizar o limpiar el error en tiempo real mientras el usuario corrige; al pulsar el botón inferior fijo `"Guardar ingreso"` con campos incompletos o inválidos, DEBE ofrecer retroalimentación táctil y visual inmediata revelando los errores faltantes sin guardar, y bloquear nuevos toques mientras se procesa un envío válido para prevenir duplicados.
- **FR-007**: Al confirmar un registro válido, el sistema DEBE guardar el ingreso y sumar exactamente ese monto al saldo de la cuenta seleccionada (incluyendo recuperación parcial o total desde saldos negativos) de forma atómica en el almacenamiento local; ante desbordamiento del límite máximo permitido o fallo inesperado, NO DEBE modificar el saldo, DEBE rehabilitar el botón y mostrar un mensaje breve de error en español natural conservando el borrador para reintentar.
- **FR-008**: Tras guardar exitosamente un ingreso, el sistema DEBE regresar de forma silenciosa y automática al panel principal (sin mensajes emergentes temporales ni acción de deshacer) y reflejar de inmediato el nuevo saldo de la cuenta afectada, el patrimonio total consolidado, los totales de `Bancaria` / `Efectivo` y la distribución por cuenta sin reiniciar la aplicación, sin añadir en esta historia una vista o pestaña de historial de movimientos (diferida a la Historia #5).
- **FR-009**: Cuando un ingreso cambie el estado de una cuenta de saldo negativo o en cero a saldo positivo, o modifique las proporciones entre cuentas, el panel principal DEBE recalcular de inmediato los porcentajes y barras proporcionales tomando únicamente los saldos positivos sobre la suma de saldos positivos (sin porcentajes negativos ni superiores al `100%`) y conservar el estilo tipográfico neutro en cualquier cuenta o total que continúe con saldo negativo.
- **FR-010**: Cuando el usuario seleccione una fecha anterior al día actual para el ingreso, el sistema DEBE conservar exactamente la fecha elegida en el registro y sumar igualmente el monto al saldo actual de la cuenta.
- **FR-011**: El sistema DEBE permitir cancelar el formulario mediante la flecha superior de regreso o el botón atrás del sistema sin guardar cambios, y preservar todo el borrador del formulario ante rotaciones de pantalla o cambios de configuración.
- **FR-012**: Todos los montos visibles en el formulario, selector de cuentas y panel principal DEBEN respetar el formato monetario oficial de la aplicación (signo si aplica, símbolo propio de la divisa y monto sin sufijo ISO; código ISO en elemento visual separado), evitar separadores ASCII y etiquetas cápsula coloreadas para metadatos, y presentar todos los textos y mensajes en español natural sin jerga técnica.

### Entidades Clave

- **Ingreso (Movimiento de Cuenta de tipo Entrada)**: Registro financiero individual que representa una entrada efectiva de dinero hacia una cuenta específica registrada por el usuario, compuesto por identificador único, cuenta de destino obligatoria, monto exacto hasta el centavo, concepto descriptivo obligatorio, fecha del ingreso y nota opcional.
- **Cuenta de Dinero**: Depósito bancario o compartimiento de efectivo creado explícitamente por el usuario cuyo saldo actual (positivo, cero o negativo) se incrementa exactamente en el monto de cada ingreso registrado sobre ella.

## Criterios de Éxito *(obligatorio)*

### Resultados Medibles

- **SC-001**: Un usuario con al menos una cuenta registrada puede desplegar el botón flotante central `+`, registrar un ingreso completo y ver su saldo actualizado en el panel principal en menos de 20 segundos.
- **SC-002**: El 100% de los ingresos registrados se persisten con exactitud hasta el centavo asociados a su cuenta de destino y producen un incremento exactamente igual en el saldo de esa cuenta y en el patrimonio consolidado, incluyendo transiciones exactas desde saldo negativo hacia saldo negativo menor, cero o positivo.
- **SC-003**: El 100% de las entradas inválidas se previenen en vivo al escribir el monto (caracteres no numéricos, signos negativos, separadores duplicados o más de 2 decimales) o muestran validación clara en español al perder el foco o al pulsar `"Guardar ingreso"` con campos incompletos/inválidos (monto vacío/cero o fuera de límite, concepto vacío o mayor a 80 caracteres, nota mayor a 200 caracteres, cuenta no seleccionada).
- **SC-004**: El 100% de los ingresos y sus efectos sobre los saldos persisten intactos tras cerrar y volver a abrir la aplicación, sin registros duplicados ante doble pulsación, sin descuadres ante fallos de guardado o desbordamiento numérico y sin mensajes emergentes al regresar exitosamente al panel principal.
- **SC-005**: El 100% de los saldos positivos, cero y negativos mostrados en el flujo de ingreso y en el panel principal siguen el formato monetario oficial con estética neutra para negativos, nunca producen porcentajes negativos ni superiores al `100%` en la distribución, y utilizan español natural sin jerga técnica.

## Supuestos y Límites de Alcance

- **Dependencia previa y convivencia**: Requiere que el usuario haya completado la configuración de moneda base (Historia 001: `001-onboarding-divisa-base`) y haya creado manualmente al menos una cuenta registrada (Historia 002: `002-registro-cuenta-patrimonio`); convive en el menú rápido del botón `+` con el registro de gastos (Historia 003: `003-registro-gasto-cuenta`).
- **Moneda única en esta historia**: Cada ingreso opera automáticamente en la moneda de la cuenta seleccionada (moneda base en esta etapa). Las cuentas en divisas extranjeras y la tasa de cambio manual (TRM) quedan diferidas a las Historias #7 y #8.
- **Solo entradas reales hasta hoy**: Esta historia cubre únicamente ingresos efectivos ocurridos hasta la fecha actual; no incluye ingresos futuros, programados ni recurrentes.
- **Menú extensible del botón flotante central `+`**: En la Historia #4 el menú desplegable expone únicamente las acciones operativas `"Registrar gasto"` y `"Registrar ingreso"` (sin mostrar opciones inactivas/deshabilitadas); la acción `"Transferir"` se añadirá incrementalmente al implementar la Historia #6.
- Aplicación de uso personal, monousuario, 100% offline y en español.
- **Fuera de alcance en esta especificación**: Listado/historial visual de movimientos y filtros por fechas o rangos (Historia #5), transferencias entre cuentas propias (Historia #6), cuentas en divisas extranjeras y tasa de cambio manual TRM (Historias #7 y #8), consumos y pagos de tarjetas de crédito (Historias #9 y #10), cajitas de ahorro y rendimientos (Historias #11 y #12), categorías predefinidas o personalizadas (Historia #13), exportación a CSV (Historia #14), edición/eliminación de cuentas o movimientos registrados (Historia #15 y posteriores), ingresos recurrentes o programados, y confirmación emergente con acción de deshacer.
