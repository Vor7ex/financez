# Especificación de Funcionalidad: Registro de Gasto en una Cuenta

**Directorio de Feature**: `specs/003-registro-gasto-cuenta`

**Creado**: 2026-12-09

**Estado**: Validado (Listo para planificación)

**Entrada**: Historia de usuario #3 del backlog ("Como usuario, quiero registrar un gasto en una cuenta, para reflejar una salida de dinero de mi saldo disponible. Requiere: #2").

## Clarifications

### Session 2026-12-10

- Q: ¿Cómo debe comportarse el registro cuando el monto del gasto supera el saldo disponible actual de la cuenta seleccionada? → A: Permitir libremente sin restricción ni advertencia (Opción C). El sistema descuenta directamente el monto del saldo de la cuenta, permitiendo saldos negativos tanto en la cuenta como en el patrimonio consolidado. Esto responde a la visión del producto: priorizar el registro cotidiano de gastos e ingresos sin obligar al usuario a cargar previamente todo su patrimonio.
- Q: ¿Desde dónde se inicia el registro de gasto y cómo se visualizan los gastos registrados en la Historia #3? → A: Alcance atómico y granular (Opción C): añadir en el panel principal un botón circular flotante (`+`) en la esquina inferior derecha que despliegue un menú de acciones rápidas de movimiento (extensible para futuras acciones como ingresos o transferencias, presentando `"Registrar gasto"` como acción operativa en esta historia) y reflejar el descuento inmediatamente en los saldos y el patrimonio del panel principal, difiriendo la vista de historial/listado de movimientos a la Historia #5.
- Q: ¿El formulario de gasto en la Historia #3 debe incluir selección de categoría? → A: Sin categorías en la Historia #3 (Opción A); el formulario solicita cuenta de origen, monto, concepto, fecha y nota opcional, difiriendo toda la clasificación por categorías a la Historia #13.

## Escenarios de Usuario y Pruebas *(obligatorio)*

### Historia de Usuario 1 - Registrar un gasto y descontarlo del saldo de una cuenta (Prioridad: P1)

Como usuario con al menos una cuenta registrada, quiero registrar un gasto desde el panel principal indicando la cuenta de origen, el monto, el concepto, la fecha y una nota opcional, para reflejar inmediatamente la salida real de dinero en mi cuenta sin fricción.

**Por qué esta prioridad**: Es el núcleo del registro diario de salidas efectivas; permite llevar el control de gastos cotidianos incluso cuando el usuario no ha registrado la totalidad de su patrimonio.

**Prueba independiente**: Con al menos una cuenta registrada con saldo conocido, pulsar el botón circular flotante `+` en el panel principal, elegir la acción de registrar gasto, seleccionar la cuenta de origen, ingresar un monto mayor a cero y un concepto válido, confirmar el guardado y verificar que el gasto queda persistido y el saldo de esa cuenta disminuye exactamente por el monto registrado (incluyendo el paso a saldo negativo si el gasto supera el saldo actual).

**Escenarios de Aceptación**:

1. **Dado** que el usuario tiene al menos una cuenta registrada y se encuentra en el panel principal (`Patrimonio` o `Cuentas`), **Cuando** pulsa el botón circular flotante `+` en la esquina inferior derecha, **Entonces** se despliega el menú de acciones rápidas con la opción `"Registrar gasto"` (y al tocar fuera del menú o pulsar nuevamente el botón, el menú se cierra).
2. **Dado** que el usuario selecciona `"Registrar gasto"` en el menú desplegable, **Cuando** abre el formulario de nuevo gasto, **Entonces** encuentra únicamente los campos de cuenta de origen (preseleccionada automáticamente si solo existe una cuenta, mostrando nombre, tipo y saldo actual de cada cuenta), monto en la moneda de la cuenta seleccionada, concepto, fecha preseleccionada en el día actual (editable para fechas pasadas) y nota opcional, sin campo de categoría.
3. **Dado** que el usuario selecciona una cuenta, ingresa un monto válido estrictamente mayor a cero (sea menor, igual o mayor al saldo actual de la cuenta), escribe un concepto válido (no vacío y de hasta 80 caracteres) y opcionalmente ajusta la fecha (hasta el día actual) o agrega una nota (hasta 200 caracteres), **Cuando** pulsa el botón inferior fijo `"Registrar gasto"` (habilitado únicamente cuando los campos obligatorios son válidos y no hay errores), **Entonces** el botón se deshabilita mientras se guarda la operación de forma atómica (registro del gasto y descuento directo en el saldo de la cuenta) y, al finalizar, el usuario regresa automáticamente al panel principal con el saldo actualizado.
4. **Dado** que el usuario registra un gasto cuyo monto supera el saldo actual de la cuenta seleccionada (por ejemplo, gastar `$ 50.000` desde una cuenta con `$ 20.000` o `$ 0`), **Cuando** confirma el guardado, **Entonces** el sistema guarda el gasto libremente sin bloquear ni exigir confirmación adicional, dejando la cuenta con el saldo negativo resultante (ej. `-$ 30.000` o `-$ 50.000`).
5. **Dado** que el usuario registra un gasto en una fecha anterior al día actual (por ejemplo, ayer), **Cuando** confirma el guardado, **Entonces** el gasto conserva la fecha elegida por el usuario y descuenta igualmente el monto del saldo actual de la cuenta.

---

### Historia de Usuario 2 - Reflejar inmediatamente el impacto del gasto y posibles saldos negativos en el panel principal (Prioridad: P1)

Como usuario que acaba de registrar un gasto, quiero ver reflejada al instante la disminución de mi saldo en el panel principal —incluso si el saldo de una cuenta o mi patrimonio consolidado pasa a ser negativo—, para tener transparencia exacta sobre el estado de mis cuentas registradas.

**Por qué esta prioridad**: Confirma visualmente la exactitud de cada salida de dinero en el panel principal y asegura que la representación patrimonial y de tarjetas funcione con precisión ante saldos positivos, en cero y negativos.

**Prueba independiente**: Tras guardar gastos que dejen cuentas con saldo positivo, en cero y negativo, comprobar en las pestañas `Patrimonio` y `Cuentas` que todos los montos, signos, composición `Bancaria` / `Efectivo` y porcentajes de distribución se actualizan al instante y persisten intactos tras cerrar y reabrir la aplicación.

**Escenarios de Aceptación**:

1. **Dado** que el usuario regresa al panel principal tras registrar un gasto, **Cuando** observa las pestañas `Patrimonio` y `Cuentas`, **Entonces** el patrimonio total consolidado, los totales de `Bancaria` y `Efectivo`, la lista de distribución por cuenta y la tarjeta de la cuenta afectada reflejan inmediatamente la resta exacta del gasto sin reiniciar la aplicación.
2. **Dado** que una o más cuentas quedan con saldo negativo tras registrar gastos, **Cuando** el usuario consulta el panel principal, **Entonces** cada cuenta negativa y los totales negativos muestran explícitamente el signo negativo con el formato monetario oficial (ej. `-$ 30.000`), mientras que los porcentajes de participación y barras proporcionales consideran únicamente las cuentas o grupos con saldo positivo (las cuentas o grupos con saldo menor o igual a cero muestran `0%` sin barra proporcional y la suma de porcentajes nunca supera `100%`).
3. **Dado** que el usuario ha registrado uno o más gastos y cierra completamente la aplicación, **Cuando** la vuelve a abrir, **Entonces** tanto los gastos registrados como los saldos resultantes (positivos, cero o negativos) se conservan intactos.

---

### Historia de Usuario 3 - Validar entradas y prevenir gastos inconsistentes o sin cuentas disponibles (Prioridad: P2)

Como usuario, quiero que el sistema impida registrar montos inválidos, campos obligatorios vacíos, fechas futuras o envíos duplicados, y que no muestre el acceso de registro de gastos mientras no tenga cuentas creadas, para evitar errores silenciosos en mis registros.

**Por qué esta prioridad**: Protege la integridad numérica de los gastos y mantiene la consistencia de interacción ya establecida en la aplicación.

**Prueba independiente**: Verificar que sin cuentas registradas no aparece el botón flotante `+`; con cuentas registradas, probar monto vacío o cero, caracteres no numéricos, concepto vacío o mayor a 80 caracteres, nota mayor a 200 caracteres, fecha futura y doble pulsación rápida al confirmar, verificando que los datos permanecen íntegros.

**Escenarios de Aceptación**:

1. **Dado** que el usuario no tiene ninguna cuenta registrada, **Cuando** visualiza el panel principal (`Patrimonio` o `Cuentas`), **Entonces** el botón circular flotante `+` no se muestra, evitando iniciar un registro de gasto sin cuenta de origen.
2. **Dado** que el usuario deja el monto vacío o en cero, excede el límite máximo permitido, o deja el concepto vacío o superior a 80 caracteres y sale del campo (pierde el foco), **Cuando** el sistema evalúa la validez del formulario, **Entonces** muestra el mensaje de error en español junto al campo correspondiente, actualiza o limpia el error en tiempo real mientras corrige y mantiene deshabilitado el botón `"Registrar gasto"` hasta que el formulario sea válido.
3. **Dado** que el usuario intenta escribir caracteres no numéricos, signos negativos, más de un separador decimal o más de 2 cifras decimales en el campo de monto, **Cuando** escribe, **Entonces** dichos caracteres se descartan en vivo sin corromper la visualización ni desfasar el cursor.

---

### Casos Borde

- **Monto igual a cero o vacío:** A diferencia del saldo inicial de una cuenta, un gasto vacío o igual a `0` NO es válido; al perder el foco debe mostrar un mensaje claro indicando que el monto debe ser mayor a cero y mantener deshabilitado el guardado.
- **Monto superior al saldo disponible de la cuenta (saldo negativo):** Se permite libremente sin restricción ni advertencia; el saldo de la cuenta y el patrimonio consolidado reflejan el valor neto exacto con signo negativo (ej. `-$ 50.000`).
- **Composición y distribución porcentual con saldos mixtos o todos negativos:** Si conviven cuentas con saldo positivo y cuentas con saldo negativo, los montos mostrados en totales y filas reflejan el saldo neto real (positivo, cero o negativo), pero las proporciones porcentuales y barras se calculan exclusivamente sobre la suma de saldos positivos (asignando `0%` y sin barra a cuentas o grupos con saldo `<= 0`) para evitar porcentajes negativos o mayores al `100%`. Si ninguna cuenta tiene saldo positivo, la barra de composición se muestra en estado neutro vacío y todos los porcentajes en `0%`.
- **Menú desplegable del botón flotante `+`:** Tocar fuera del menú desplegado, cambiar de pestaña o pulsar el botón atrás del sistema cierra el menú sin navegar; el desplazamiento inferior en el panel principal conserva espacio suficiente para que el botón flotante no impida leer el contenido inferior de las pestañas.
- **Separadores decimales y de miles en tiempo real:** El usuario puede ingresar decimales usando punto (`.`) o coma (`,`), limitados a un máximo de 2 cifras decimales; visualmente los millares se separan con punto (`.`) y el separador decimal se muestra siempre con coma (`,`) sin desfasar el cursor.
- **Concepto con espacios laterales o solo espacios:** Los espacios iniciales y finales del concepto (y de la nota si existe) se recortan al guardar; un concepto compuesto únicamente por espacios se rechaza como obligatorio.
- **Nota vacía o solo espacios:** Al ser opcional, si queda vacía o solo con espacios se guarda como ausente sin bloquear el formulario; si supera 200 caracteres muestra error de validación.
- **Fecha futura:** El selector de fecha impide elegir fechas posteriores al día actual del dispositivo; por defecto se inicializa en la fecha actual.
- **Una sola cuenta vs. múltiples cuentas:** Cuando el usuario tiene exactamente una cuenta, esta se preselecciona automáticamente para reducir pasos; cuando tiene varias cuentas, el selector muestra nombre, tipo (`BANCARIA` / `EFECTIVO`) y saldo actual formateado (incluyendo signo negativo si aplica) de cada una.
- **Atomicidad y fallo inesperado al guardar:** El registro del gasto y la actualización del saldo de la cuenta deben completarse juntos o no aplicarse ninguno de los dos; ante un fallo inesperado en el almacenamiento local, el saldo no se altera, el botón `"Registrar gasto"` se rehabilita y se muestra un mensaje breve en lenguaje cotidiano conservando el borrador para reintentar.
- **Doble pulsación rápida al confirmar:** Pulsar repetidamente `"Registrar gasto"` mientras se procesa el guardado debe ejecutar una única operación, evitando gastos duplicados y dobles descuentos en el saldo.
- **Rotación de pantalla o cambio de configuración:** El formulario conserva la cuenta seleccionada, el monto ingresado, el concepto, la fecha y la nota sin reiniciarse.
- **Retroceso desde el formulario:** Usar la flecha superior de regreso o el botón atrás del sistema descarta el borrador sin registrar ningún gasto ni alterar saldos, regresando al panel principal.

## Requisitos *(obligatorio)*

### Requisitos Funcionales

- **FR-001**: Cuando exista al menos una cuenta registrada, el panel principal DEBE mostrar un botón circular flotante de acción rápida (`+`) en la esquina inferior derecha que, al pulsarse, despliegue un menú extensible de acciones de movimiento con la opción `"Registrar gasto"` activa en esta historia (listo para incorporar futuras acciones como ingresos o transferencias en historias posteriores); tocar fuera, pulsar de nuevo el botón o usar retroceso DEBE cerrar el menú.
- **FR-002**: Cuando no exista ninguna cuenta registrada, el sistema NO DEBE mostrar el botón circular flotante `+` ni permitir registrar un gasto sin una cuenta de origen válida.
- **FR-003**: El formulario de registro de gasto DEBE permitir seleccionar la cuenta de origen entre las cuentas registradas del usuario (mostrando nombre, tipo y saldo actual formateado de cada una —incluyendo signo negativo si corresponde— y preseleccionándola automáticamente si solo existe una cuenta).
- **FR-004**: El campo de monto del gasto DEBE ser obligatorio, exigir un valor estrictamente mayor a cero (`> 0`), filtrar en vivo la escritura permitiendo únicamente dígitos, un único separador decimal (`.` o `,`) y hasta 2 decimales (sin signos negativos), rechazar montos que excedan el límite máximo permitido, mostrar el símbolo de la moneda de la cuenta seleccionada (con su código ISO en elemento separado) y formatear millares con punto (`.`) y decimales con coma (`,`) en tiempo real sin alterar la posición del cursor.
- **FR-005**: El formulario DEBE solicitar únicamente los campos generales del gasto: cuenta de origen, monto, concepto obligatorio (no vacío tras recortar espacios, máximo 80 caracteres), fecha del gasto preseleccionada en el día actual y editable únicamente hasta la fecha actual (sin fechas futuras), y nota adicional opcional (máximo 200 caracteres). El formulario NO DEBE mostrar ni exigir selección de categoría en esta historia (diferida a la Historia #13).
- **FR-006**: El sistema DEBE permitir registrar gastos cuyo monto supere el saldo actual de la cuenta seleccionada de forma libre, sin bloqueos ni advertencias, descontando el monto directamente y permitiendo que la cuenta y el patrimonio consolidado alcancen saldos negativos.
- **FR-007**: El formulario DEBE validar cada campo al perder el foco y actualizar o limpiar el error en tiempo real mientras el usuario corrige, manteniendo el botón inferior fijo `"Registrar gasto"` deshabilitado hasta que todos los campos obligatorios sean válidos y sin errores, y deshabilitado durante el guardado para prevenir envíos duplicados.
- **FR-008**: Al confirmar el registro, el sistema DEBE guardar el gasto y descontar exactamente ese monto del saldo de la cuenta seleccionada de forma atómica en el almacenamiento local; ante un fallo inesperado NO DEBE modificar el saldo, DEBE rehabilitar el botón y mostrar un mensaje breve de error en español natural conservando el borrador para reintentar.
- **FR-009**: Tras guardar exitosamente un gasto, el sistema DEBE regresar automáticamente al panel principal y reflejar de inmediato el nuevo saldo de la cuenta afectada, el patrimonio total consolidado, los totales de `Bancaria` / `Efectivo` y la distribución por cuenta sin reiniciar la aplicación, sin añadir en esta historia una vista o pestaña de historial de movimientos (diferida a la Historia #5).
- **FR-010**: Cuando existan cuentas con saldo negativo, el panel principal DEBE mostrar los montos negativos con su signo explícito en tarjetas, patrimonio total, composición y filas de distribución, y calcular los porcentajes y barras proporcionales tomando únicamente los saldos positivos sobre la suma de saldos positivos (mostrando `0%` y sin barra en cuentas o grupos con saldo `<= 0`, o barra neutra vacía si no hay saldos positivos).
- **FR-011**: El sistema DEBE permitir cancelar el formulario mediante la flecha superior de regreso o el botón atrás del sistema sin guardar cambios, y preservar todo el borrador del formulario ante rotaciones de pantalla o cambios de configuración.
- **FR-012**: Todos los montos visibles en el formulario, selector de cuentas y panel principal DEBEN respetar el formato monetario oficial de la aplicación (signo, símbolo propio de la divisa y monto sin sufijo ISO; código ISO en elemento visual separado) y todos los textos y mensajes DEBEN estar redactados en español natural sin jerga técnica.

### Entidades Clave

- **Gasto (Movimiento de Cuenta de tipo Salida)**: Registro financiero individual que representa una salida efectiva de dinero desde una cuenta específica, compuesto por identificador único, cuenta de origen, monto exacto en centavos, concepto descriptivo, fecha del gasto y nota opcional.
- **Cuenta de Dinero**: Depósito de liquidez o efectivo existente del usuario cuyo saldo actual (positivo, cero o negativo) se reduce exactamente en el monto de cada gasto registrado sobre ella.

## Criterios de Éxito *(obligatorio)*

### Resultados Medibles

- **SC-001**: Un usuario con al menos una cuenta registrada puede desplegar el botón flotante `+`, registrar un gasto completo y ver su saldo actualizado en el panel principal en menos de 20 segundos.
- **SC-002**: El 100% de los gastos registrados se persisten con exactitud hasta el centavo y producen una disminución exactamente igual en el saldo de la cuenta de origen y en el patrimonio consolidado, incluyendo transiciones exactas a saldo cero o negativo.
- **SC-003**: El 100% de las entradas inválidas se previenen en vivo al escribir el monto (caracteres no numéricos, signos negativos, separadores duplicados o más de 2 decimales) o muestran validación clara en español al perder el foco manteniendo deshabilitado el botón `"Registrar gasto"` hasta su corrección (monto vacío/cero o fuera de límite, concepto vacío o mayor a 80 caracteres, nota mayor a 200 caracteres, cuenta no seleccionada).
- **SC-004**: El 100% de los gastos y sus efectos sobre los saldos persisten intactos tras cerrar y volver a abrir la aplicación, sin registros duplicados ante doble pulsación ni descuadres ante fallos de guardado.
- **SC-005**: El 100% de los saldos positivos, cero y negativos mostrados en el flujo de gasto y en el panel principal siguen el formato monetario oficial de la aplicación, nunca producen porcentajes negativos ni superiores al `100%` en la distribución, y utilizan español natural sin jerga técnica.

## Supuestos y Límites de Alcance

- **Dependencia previa**: Requiere que el usuario haya completado la configuración de moneda base (Historia 001: `001-onboarding-divisa-base`) y tenga al menos una cuenta registrada (Historia 002: `002-registro-cuenta-patrimonio`).
- **Moneda única en esta historia**: Cada gasto opera automáticamente en la moneda de la cuenta seleccionada (moneda base en esta etapa). Las cuentas en divisas extranjeras y la tasa de cambio manual (TRM) quedan diferidas a las Historias #7 y #8.
- **Menú extensible del botón flotante `+`**: En la Historia #3 el menú desplegable expone únicamente la acción operativa `"Registrar gasto"` (sin mostrar opciones inactivas/rotas); las acciones `"Registrar ingreso"` y `"Transferir"` se añadirán incrementalmente al implementar las Historias #4 y #6.
- Aplicación de uso personal, monousuario, 100% offline y en español.
- **Fuera de alcance en esta especificación**: Listado/historial visual de movimientos y filtros por fechas o rangos (Historia #5), registro de ingresos (Historia #4), transferencias entre cuentas propias (Historia #6), cuentas en divisas extranjeras y tasa de cambio manual TRM (Historias #7 y #8), consumos y pagos de tarjetas de crédito (Historias #9 y #10), cajitas de ahorro y rendimientos (Historias #11 y #12), categorías predefinidas o personalizadas (Historia #13), exportación a CSV (Historia #14), edición y eliminación de cuentas o movimientos registrados (diferido a historias posteriores).
