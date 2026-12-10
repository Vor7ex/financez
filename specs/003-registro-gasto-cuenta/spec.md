# Especificación de Funcionalidad: Registro de Gasto en una Cuenta

**Directorio de Feature**: `specs/003-registro-gasto-cuenta`

**Creado**: 2026-12-09

**Estado**: Borrador (Pendiente de aclaraciones)

**Entrada**: Historia de usuario #3 del backlog ("Como usuario, quiero registrar un gasto en una cuenta, para reflejar una salida de dinero de mi saldo disponible. Requiere: #2").

## Escenarios de Usuario y Pruebas *(obligatorio)*

### Historia de Usuario 1 - Registrar un gasto y descontarlo del saldo de una cuenta (Prioridad: P1)

Como usuario con al menos una cuenta registrada, quiero registrar un gasto indicando la cuenta de origen, el monto, el concepto, la fecha y una nota opcional, para reflejar inmediatamente la salida real de dinero de mi saldo disponible.

**Por qué esta prioridad**: Es el núcleo de la trazabilidad de salidas efectivas; sin registrar gastos, los saldos de las cuentas quedan estáticos en su valor inicial.

**Prueba independiente**: Con al menos una cuenta registrada con saldo conocido, abrir el formulario de registro de gasto, elegir la cuenta de origen, ingresar un monto mayor a cero y un concepto válido, confirmar el guardado y verificar que el gasto queda persistido y el saldo de esa cuenta disminuye exactamente por el monto registrado.

**Escenarios de Aceptación**:

1. **Dado** que el usuario tiene al menos una cuenta registrada y accede al formulario de nuevo gasto, **Cuando** visualiza el formulario, **Entonces** encuentra la selección de cuenta de origen (preseleccionada automáticamente si solo existe una cuenta, mostrando el nombre, tipo y saldo disponible de cada cuenta), el campo de monto en la moneda de la cuenta seleccionada, el campo de concepto, la fecha preseleccionada en el día actual (editable para fechas pasadas) y un campo opcional de nota.
2. **Dado** que el usuario selecciona una cuenta, ingresa un monto válido estrictamente mayor a cero, escribe un concepto válido (no vacío y de hasta 80 caracteres) y opcionalmente ajusta la fecha (hasta el día actual) o agrega una nota (hasta 200 caracteres), **Cuando** pulsa el botón inferior fijo `"Registrar gasto"` (habilitado únicamente cuando los campos obligatorios son válidos y no hay errores), **Entonces** el botón se deshabilita mientras se guarda la operación de forma atómica (registro del gasto y descuento en el saldo de la cuenta) y, al finalizar, el usuario regresa a la vista anterior con el saldo actualizado.
3. **Dado** que el usuario registra un gasto en una fecha anterior al día actual (por ejemplo, ayer), **Cuando** confirma el guardado, **Entonces** el gasto conserva la fecha elegida por el usuario y descuenta igualmente el monto del saldo disponible actual de la cuenta.

---

### Historia de Usuario 2 - Reflejar el impacto del gasto en el panel principal y consultar los gastos registrados (Prioridad: P1)

Como usuario que acaba de registrar un gasto, quiero ver reflejada al instante la disminución de mi saldo disponible en el panel principal y poder verificar el detalle de los gastos registrados, para mantener control real de mis salidas de dinero.

**Por qué esta prioridad**: Confirma visualmente la exactitud de la salida de dinero en el patrimonio y sienta la base visible del historial que luego usarán filtros por fecha y exportación.

**Prueba independiente**: Tras guardar un gasto desde una cuenta, comprobar en el panel principal que el saldo de la cuenta, el patrimonio consolidado, la composición `Bancaria` / `Efectivo` y la distribución por cuenta reflejan la resta exacta de inmediato y tras cerrar y reabrir la aplicación.

**Escenarios de Aceptación**:

1. **Dado** que el usuario regresa al panel principal tras registrar un gasto, **Cuando** observa las pestañas `Patrimonio` y `Cuentas`, **Entonces** el patrimonio total consolidado, la composición por tipo de cuenta, la distribución por cuenta y la tarjeta de la cuenta afectada muestran el nuevo saldo disminuido exactamente en el monto del gasto, sin reiniciar la aplicación.
2. **Dado** que el usuario ha registrado uno o más gastos y cierra completamente la aplicación, **Cuando** la vuelve a abrir, **Entonces** tanto los gastos registrados como los saldos descontados se conservan intactos.

---

### Historia de Usuario 3 - Validar entradas y prevenir gastos inconsistentes o sin cuentas disponibles (Prioridad: P2)

Como usuario, quiero que el formulario me impida ingresar montos inválidos, campos obligatorios vacíos, fechas futuras o envíos duplicados, y me oriente si aún no tengo cuentas registradas, para evitar errores silenciosos en mi trazabilidad financiera.

**Por qué esta prioridad**: Protege la integridad del dinero registrado y mantiene la consistencia de interacción ya establecida en la aplicación.

**Prueba independiente**: Probar el flujo sin cuentas registradas, y con cuentas registradas intentar ingresar monto cero, texto no numérico, concepto vacío o mayor a 80 caracteres, nota mayor a 200 caracteres, fecha futura o doble pulsación rápida al confirmar, verificando que los datos permanecen íntegros.

**Escenarios de Aceptación**:

1. **Dado** que el usuario no tiene ninguna cuenta registrada, **Cuando** se encuentra en el panel principal, **Entonces** la acción para registrar un gasto no permite iniciar un registro huérfano (permanece oculta o informa claramente que primero debe crear una cuenta).
2. **Dado** que el usuario deja el monto vacío o en cero, excede el límite máximo permitido, o deja el concepto vacío o superior a 80 caracteres y sale del campo (pierde el foco), **Cuando** el sistema evalúa la validez del formulario, **Entonces** muestra el mensaje de error en español junto al campo correspondiente, actualiza o limpia el error en tiempo real mientras corrige y mantiene deshabilitado el botón `"Registrar gasto"` hasta que el formulario sea válido.
3. **Dado** que el usuario intenta escribir caracteres no numéricos, signos negativos, más de un separador decimal o más de 2 cifras decimales en el campo de monto, **Cuando** escribe, **Entonces** dichos caracteres se descartan en vivo sin corromper la visualización ni desfasar el cursor.

---

### Casos Borde

- **Monto igual a cero o vacío:** A diferencia del saldo inicial de una cuenta, un gasto vacío o igual a `0` NO es válido; al perder el foco debe mostrar un mensaje claro indicando que el monto debe ser mayor a cero y mantener deshabilitado el guardado.
- **Monto superior al saldo disponible de la cuenta:** Su comportamiento (bloquear, advertir permitiendo saldo negativo, o permitir libremente) queda sujeto a la aclaración definida en FR-006.
- **Separadores decimales y de miles en tiempo real:** El usuario puede ingresar decimales usando punto (`.`) o coma (`,`), limitados a un máximo de 2 cifras decimales; visualmente los millares se separan con punto (`.`) y el separador decimal se muestra siempre con coma (`,`) sin desfasar el cursor.
- **Concepto con espacios laterales o solo espacios:** Los espacios iniciales y finales del concepto (y de la nota si existe) se recortan al guardar; un concepto compuesto únicamente por espacios se rechaza como obligatorio.
- **Nota vacía o solo espacios:** Al ser opcional, si queda vacía o solo con espacios se guarda como ausente sin bloquear el formulario; si supera 200 caracteres muestra error de validación.
- **Fecha futura:** El selector de fecha impide elegir fechas posteriores al día actual del dispositivo; por defecto se inicializa en la fecha actual.
- **Una sola cuenta vs. múltiples cuentas:** Cuando el usuario tiene exactamente una cuenta, esta se preselecciona automáticamente para reducir pasos; cuando tiene varias cuentas, el selector muestra nombre, tipo (`BANCARIA` / `EFECTIVO`) y saldo disponible formateado de cada una.
- **Atomicidad y fallo inesperado al guardar:** El registro del gasto y la actualización del saldo de la cuenta deben completarse juntos o no aplicarse ninguno de los dos; ante un fallo inesperado en el almacenamiento local, el saldo no se altera, el botón `"Registrar gasto"` se rehabilita y se muestra un mensaje breve en lenguaje cotidiano conservando el borrador para reintentar.
- **Doble pulsación rápida al confirmar:** Pulsar repetidamente `"Registrar gasto"` mientras se procesa el guardado debe ejecutar una única operación, evitando gastos duplicados y dobles descuentos en el saldo.
- **Rotación de pantalla o cambio de configuración:** El formulario conserva la cuenta seleccionada, el monto ingresado, el concepto, la fecha y la nota sin reiniciarse.
- **Retroceso desde el formulario:** Usar la flecha superior de regreso o el botón atrás del sistema descarta el borrador sin registrar ningún gasto ni alterar saldos, regresando a la vista anterior.

## Requisitos *(obligatorio)*

### Requisitos Funcionales

- **FR-001**: El sistema DEBE ofrecer un punto de acceso claro para iniciar el registro de un gasto y permitir al usuario verificar sus gastos registrados según lo siguiente: [NEEDS CLARIFICATION: ¿Desde dónde se inicia el registro de gasto y cómo se visualizan los gastos registrados en la Historia #3 — (A) botón de acción flotante en el panel principal + nueva pestaña/sección de historial de Movimientos, (B) botón de acción flotante + sección de gastos recientes dentro de la pestaña Patrimonio, o (C) solo acceso al registro y actualización de saldos sin listado de movimientos hasta la Historia #5?]
- **FR-002**: Cuando no exista ninguna cuenta registrada, el sistema NO DEBE permitir completar ni iniciar un registro de gasto sin cuenta de origen válida.
- **FR-003**: El formulario de registro de gasto DEBE permitir seleccionar la cuenta de origen entre las cuentas registradas del usuario (mostrando nombre, tipo y saldo disponible formateado de cada una, y preseleccionándola automáticamente si solo existe una cuenta).
- **FR-004**: El campo de monto del gasto DEBE ser obligatorio, exigir un valor estrictamente mayor a cero (`> 0`), filtrar en vivo la escritura permitiendo únicamente dígitos, un único separador decimal (`.` o `,`) y hasta 2 decimales (sin signos negativos), rechazar montos que excedan el límite máximo permitido, mostrar el símbolo de la moneda de la cuenta seleccionada (con su código ISO en elemento separado) y formatear millares con punto (`.`) y decimales con coma (`,`) en tiempo real sin alterar la posición del cursor.
- **FR-005**: El formulario DEBE solicitar un concepto obligatorio (no vacío tras recortar espacios, máximo 80 caracteres), una fecha del gasto preseleccionada en el día actual y editable únicamente hasta la fecha actual (sin fechas futuras), una nota adicional opcional (máximo 200 caracteres), y definir el manejo de categorías así: [NEEDS CLARIFICATION: ¿La Historia #3 debe omitir el campo de categoría (diferido completamente a la Historia #13), incluir categorías básicas predefinidas opcionales, o incluir categorías básicas predefinidas obligatorias?]
- **FR-006**: Cuando el monto del gasto ingresado supere el saldo disponible actual de la cuenta seleccionada, el sistema DEBE aplicar la siguiente regla de negocio: [NEEDS CLARIFICATION: ¿Se debe bloquear el registro por saldo insuficiente, permitirlo mostrando una advertencia explícita de saldo negativo/sobregiro, o permitirlo libremente sin restricción?]
- **FR-007**: El formulario DEBE validar cada campo al perder el foco y actualizar o limpiar el error en tiempo real mientras el usuario corrige, manteniendo el botón inferior fijo `"Registrar gasto"` deshabilitado hasta que todos los campos obligatorios sean válidos y sin errores, y deshabilitado durante el guardado para prevenir envíos duplicados.
- **FR-008**: Al confirmar el registro, el sistema DEBE guardar el gasto y descontar exactamente ese monto del saldo de la cuenta seleccionada de forma atómica en el almacenamiento local; ante un fallo inesperado NO DEBE modificar el saldo, DEBE rehabilitar el botón y mostrar un mensaje breve de error en español natural conservando el borrador para reintentar.
- **FR-009**: Tras guardar exitosamente un gasto, el sistema DEBE regresar automáticamente a la vista anterior y reflejar de inmediato el nuevo saldo de la cuenta afectada, el patrimonio total consolidado, la composición `Bancaria` / `Efectivo` y la distribución por cuenta en el panel principal sin reiniciar la aplicación.
- **FR-010**: El sistema DEBE permitir cancelar el formulario mediante la flecha superior de regreso o el botón atrás del sistema sin guardar cambios, y preservar todo el borrador del formulario ante rotaciones de pantalla o cambios de configuración.
- **FR-011**: Todos los montos visibles en el formulario, selector de cuentas y resultados reflejados DEBEN respetar el formato monetario oficial de la aplicación (signo, símbolo propio de la divisa y monto sin sufijo ISO; código ISO en elemento visual separado) y todos los textos y mensajes DEBEN estar redactados en español natural sin jerga técnica.

### Entidades Clave

- **Gasto (Movimiento de Cuenta de tipo Salida)**: Registro financiero individual que representa una salida efectiva de dinero desde una cuenta específica, compuesto por identificador único, cuenta de origen, monto exacto en centavos, concepto descriptivo, fecha del gasto y nota opcional (y categoría solo si así se define tras la aclaración de FR-005).
- **Cuenta de Dinero**: Depósito de liquidez o efectivo existente del usuario cuyo saldo disponible se reduce exactamente en el monto de cada gasto registrado sobre ella.

## Criterios de Éxito *(obligatorio)*

### Resultados Medibles

- **SC-001**: Un usuario con al menos una cuenta registrada puede registrar un gasto completo y ver su saldo actualizado en menos de 20 segundos.
- **SC-002**: El 100% de los gastos registrados se persisten con exactitud hasta el centavo y producen una disminución exactamente igual en el saldo de la cuenta de origen y en el patrimonio consolidado.
- **SC-003**: El 100% de las entradas inválidas se previenen en vivo al escribir el monto (caracteres no numéricos, signos negativos, separadores duplicados o más de 2 decimales) o muestran validación clara en español al perder el foco manteniendo deshabilitado el botón `"Registrar gasto"` hasta su corrección (monto vacío/cero o fuera de límite, concepto vacío o mayor a 80 caracteres, nota mayor a 200 caracteres, cuenta no seleccionada).
- **SC-004**: El 100% de los gastos y sus efectos sobre los saldos persisten intactos tras cerrar y volver a abrir la aplicación, sin registros duplicados ante doble pulsación ni descuadres ante fallos de guardado.
- **SC-005**: El 100% de los montos mostrados en el flujo de gasto y en el panel principal siguen el formato monetario oficial de la aplicación y utilizan español natural sin jerga técnica.

## Supuestos y Límites de Alcance

- **Dependencia previa**: Requiere que el usuario haya completado la configuración de moneda base (Historia 001: `001-onboarding-divisa-base`) y tenga al menos una cuenta registrada (Historia 002: `002-registro-cuenta-patrimonio`).
- **Moneda única en esta historia**: Cada gasto opera automáticamente en la moneda de la cuenta seleccionada (moneda base en esta etapa). Las cuentas en divisas extranjeras y la tasa de cambio manual (TRM) quedan diferidas a las Historias #7 y #8.
- Aplicación de uso personal, monousuario, 100% offline y en español.
- **Fuera de alcance en esta especificación**: Registro de ingresos (Historia #4), filtros de movimientos por fechas o rangos (Historia #5), transferencias entre cuentas propias (Historia #6), cuentas en divisas extranjeras y tasa de cambio manual TRM (Historias #7 y #8), consumos y pagos de tarjetas de crédito (Historias #9 y #10), cajitas de ahorro y rendimientos (Historias #11 y #12), creación/gestión de categorías personalizadas (Historia #13), exportación a CSV (Historia #14), edición y eliminación de cuentas o movimientos registrados (diferido a historias posteriores).
