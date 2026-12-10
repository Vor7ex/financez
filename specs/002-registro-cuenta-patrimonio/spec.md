# Especificación de Funcionalidad: Registro de Cuenta con Saldo Inicial y Panel Principal

**Directorio de Feature**: `specs/002-registro-cuenta-patrimonio`

**Creado**: 2026-12-09

**Estado**: Validado (Listo para planificación)

**Entrada**: Auditoría y formalización de la Historia 002 del backlog ("Como usuario, quiero registrar una cuenta de dinero con su saldo inicial, para ver mi patrimonio disponible en el panel principal").

## Clarifications

### Session 2026-12-09

- Q: ¿Qué atributos bancarios deben incluirse en el formulario de creación de cuenta en la Historia 002? → A: Solo campos generales en Historia 002 (nombre, tipo y saldo inicial); ninguna cuenta requiere institución financiera, contemplando tanto cuentas bancarias como compartimientos físicos de efectivo (billetera, alcancía, etc.). Institución financiera, exención 4x1000 y tasa % E.A. quedan diferidos a la Historia #16.
- Q: ¿La Historia 002 debe restringirse a la moneda base configurada o soportar múltiples divisas desde ya? → A: Historia 002 opera exclusivamente con la moneda base configurada; el formulario muestra la moneda base como referencia informativa no editable y el panel principal consolida únicamente esa moneda. Las cuentas en divisas extranjeras y el patrimonio separado por moneda quedan en la Historia #7.
- Q: ¿El alcance de la Historia 002 se limita a crear y visualizar cuentas, o incluye edición/eliminación? → A: Alcance mínimo funcional de Historia 002 limitado a crear cuentas y visualizarlas junto con el patrimonio en el panel principal; edición y eliminación de cuentas quedan diferidas a la Historia #15.
- Q: ¿Se debe permitir registrar varias cuentas con el mismo nombre o exigir que cada cuenta tenga un nombre único? → A: Permitir nombres repetidos libremente; el usuario decide cómo nombrar sus cuentas.
- Q: ¿Qué etiquetas deben usarse para los dos tipos de cuenta en el formulario y en las tarjetas? → A: Mantener "Bancaria" y "Efectivo" en el formulario, unificar la etiqueta de tarjeta a "BANCARIA" / "EFECTIVO" y usar ejemplos de compartimientos físicos como "Ej. Billetera o alcancía".
- Q: ¿Cómo debe comportarse la validación de campos y el botón inferior de confirmación ("Crear cuenta")? → A: Validar cada campo al perder el foco (y actualizar/limpiar el error en tiempo real al corregir), manteniendo el botón "Crear cuenta" deshabilitado hasta que todos los campos obligatorios estén correctamente diligenciados y sin errores (además de deshabilitado mientras guarda).
- Q: ¿Cómo debe manejar el campo de saldo inicial caracteres no válidos al escribir? → A: Filtrar la escritura en vivo permitiendo únicamente dígitos, un único separador decimal (. o ,) y hasta 2 decimales, manteniendo la validación de límite máximo permitido.
- Q: ¿Qué debe ocurrir con el ícono de engranaje (Ajustes) en la barra superior del panel principal mientras no exista la pantalla de Ajustes? → A: Mantenerlo visible pero visualmente deshabilitado (sin acción al tocarlo) hasta implementar la historia de Ajustes.

## Escenarios de Usuario y Pruebas *(obligatorio)*

### Historia de Usuario 1 - Registrar una cuenta de dinero con su saldo inicial (Prioridad: P1)

Como usuario, quiero registrar una cuenta de dinero indicando su nombre, tipo y saldo inicial, para incorporar mis fondos reales y mantener el control de mi liquidez desde el primer momento.

**Por qué esta prioridad**: Sin cuentas registradas no existe patrimonio que consultar ni origen o destino para futuros movimientos.

**Prueba independiente**: Abrir el formulario de nueva cuenta desde el panel principal, ingresar nombre válido, elegir tipo (`Bancaria` o `Efectivo`) y un saldo inicial, confirmar el guardado y verificar que la cuenta aparece registrada con su saldo exacto al regresar al panel principal.

**Escenarios de Aceptación**:

1. **Dado** que el usuario se encuentra en el panel principal, **Cuando** selecciona la opción `"Nueva cuenta"`, **Entonces** accede al formulario de creación de cuenta con los campos de nombre, tipo de cuenta (`Bancaria` preseleccionada por defecto o `Efectivo`) y saldo inicial.
2. **Dado** que el usuario completa un nombre válido (no vacío y de hasta 50 caracteres), selecciona el tipo de cuenta e ingresa un saldo inicial válido (o lo deja vacío equivalente a cero), **Cuando** pulsa el botón inferior `"Crear cuenta"` (habilitado únicamente cuando no hay errores y los campos obligatorios están completos), **Entonces** la acción se deshabilita mientras se guarda la cuenta localmente y, al finalizar, el usuario regresa automáticamente al panel principal.
3. **Dado** que el usuario deja el nombre en blanco o supera los 50 caracteres y sale del campo (pierde el foco), o ingresa un monto que supera el límite máximo permitido, **Cuando** el sistema evalúa la validez del formulario, **Entonces** muestra el mensaje de error en español junto al campo correspondiente y mantiene deshabilitado el botón `"Crear cuenta"` hasta que se corrija; los caracteres no numéricos, signos negativos, un segundo separador decimal o más de 2 decimales se descartan en vivo al escribir el saldo.

---

### Historia de Usuario 2 - Consultar patrimonio disponible y listado de cuentas en el panel principal (Prioridad: P1)

Como usuario, quiero consultar mi patrimonio disponible y el detalle de mis cuentas en un panel principal organizado, para conocer cuánto dinero tengo y dónde está distribuido en cualquier instante.

**Por qué esta prioridad**: Cumple el propósito central de trazabilidad patrimonial de la historia y refleja de inmediato el resultado de registrar una cuenta.

**Prueba independiente**: Con al menos una cuenta registrada, abrir el panel principal, alternar entre las pestañas `Patrimonio` y `Cuentas` y comprobar que los totales y tarjetas coinciden exactamente con los saldos guardados.

**Escenarios de Aceptación**:

1. **Dado** que el usuario tiene cuentas registradas y se encuentra en la pestaña `Patrimonio`, **Cuando** observa el resumen principal, **Entonces** visualiza el saldo consolidado formateado con el símbolo propio de la divisa (ej. `$ 7.300.000`), el código ISO separado y el conteo de cuentas, seguido de la composición entre `Bancaria` y `Efectivo` (barra proporcional, totales y porcentajes) y la lista de distribución por cuenta ordenada de mayor a menor saldo con enlace directo `Ver cuentas`.
2. **Dado** que el usuario se encuentra en el panel principal, **Cuando** toca la pestaña `Cuentas` en el selector superior o desliza horizontalmente hacia ella, **Entonces** visualiza una cuadrícula de 2 columnas encabezada por la tarjeta punteada `"Nueva cuenta"` seguida de sus cuentas ordenadas alfabéticamente por nombre, mostrando en cada tarjeta la etiqueta de tipo unificada (`"BANCARIA"` o `"EFECTIVO"`), nombre, saldo formateado y código ISO de divisa en un elemento separado.
3. **Dado** que el usuario regresa al panel principal tras crear una nueva cuenta, **Cuando** se actualiza la vista, **Entonces** el patrimonio total y la cuadrícula de cuentas reflejan inmediatamente la nueva cuenta sin necesidad de reiniciar la aplicación.

---

### Historia de Usuario 3 - Experiencia inicial sin cuentas y navegación guiada (Prioridad: P2)

Como usuario que acaba de configurar su moneda base y aún no tiene cuentas, quiero ver un estado inicial claro en el panel principal que me invite a crear mi primera cuenta, sin confundirlo con tener cuentas cuyo saldo sea cero.

**Por qué esta prioridad**: Acompaña al usuario justo después del onboarding y evita pantallas vacías desconcertantes.

**Prueba independiente**: Iniciar con cero cuentas, verificar el mensaje orientativo en `Patrimonio`, tocar el enlace interactivo `"agrega una cuenta"` para ir a `Cuentas`, y luego crear una cuenta con saldo `0` para comprobar que el mensaje de ausencia de cuentas desaparece.

**Escenarios de Aceptación**:

1. **Dado** que el usuario no tiene ninguna cuenta registrada, **Cuando** visualiza la pestaña `Patrimonio`, **Entonces** visualiza `$ 0` en su moneda base con `"Sin cuentas"` y una tarjeta de primer paso con el botón `"Nueva cuenta"` que abre directamente el formulario de registro.
2. **Dado** que el usuario ya tiene al menos una cuenta registrada cuyo saldo es `0`, **Cuando** visualiza la pestaña `Patrimonio`, **Entonces** la tarjeta principal muestra `$ 0` sin mostrar el mensaje de ausencia de cuentas.
3. **Dado** que el usuario no tiene cuentas registradas, **Cuando** visualiza la pestaña `Cuentas`, **Entonces** la cuadrícula muestra la tarjeta punteada `"Nueva cuenta"` lista para iniciar el registro.

---

### Casos Borde

- **Saldo inicial vacío o igual a cero:** Si el usuario deja el campo de saldo inicial vacío o escribe `0`, el sistema lo interpreta válidamente como cero exacto (`0`).
- **Separadores decimales y de miles en tiempo real:** El usuario puede ingresar decimales usando punto (`.`) o coma (`,`), limitados a un máximo de 2 cifras decimales; visualmente los millares se separan con punto (`.`) y el separador decimal se muestra siempre con coma (`,`) sin desfasar el cursor.
- **Entradas numéricas inválidas:** Los caracteres no numéricos, signos negativos, múltiples separadores decimales y más de 2 cifras decimales se ignoran en vivo al escribir sin corromper la visualización del campo; si el valor excede el límite máximo permitido, se muestra un mensaje claro en español y se mantiene deshabilitado el guardado.
- **Nombres de cuenta repetidos:** El sistema permite crear múltiples cuentas con el mismo nombre libremente porque cada cuenta tiene identidad propia.
- **Nombre con espacios laterales o solo espacios:** Los espacios iniciales y finales del nombre se recortan al guardar; un nombre compuesto únicamente por espacios se rechaza como obligatorio, y cualquier nombre que supere 50 caracteres muestra error.
- **Doble pulsación rápida al confirmar:** Pulsar repetidamente el botón de guardar mientras se procesa la creación debe ejecutar una sola operación evitando cuentas duplicadas.
- **Error inesperado al guardar:** Si ocurre un fallo al persistir la cuenta en el almacenamiento local, el botón de confirmación se rehabilita y se muestra un mensaje breve de error en lenguaje cotidiano conservando los datos ingresados para reintentar.
- **Rotación de pantalla o cambio de configuración:** El formulario conserva los valores ingresados y el tipo seleccionado; el panel principal conserva la pestaña activa (`Patrimonio` o `Cuentas`) incluso cuando no hay cuentas registradas.
- **Retroceso desde el formulario:** Usar la flecha superior de regreso o el botón atrás del sistema descarta el borrador sin crear ninguna cuenta y regresa al panel principal.
- **Cambio de tipo de cuenta (`Bancaria` y `Efectivo`):** Alternar entre `Bancaria` y `Efectivo` actualiza el tipo de cuenta y el texto de ayuda contextual (ej. `"Ej. Ahorros Bancolombia"` frente a `"Ej. Billetera o alcancía"`) sin exigir institución financiera.
- **Nombres largos o saldos grandes en cuadrícula:** En tarjetas de 2 columnas, los nombres y montos extensos se truncan limpiamente con puntos suspensivos sin desbordar ni solapar otros elementos de la tarjeta.
- **Acceso a Ajustes en el panel principal:** El ícono de configuración permanece visible en la barra superior, pero visualmente deshabilitado y sin respuesta al toque hasta implementar la historia de Ajustes.

## Requisitos *(obligatorio)*

### Requisitos Funcionales

- **FR-001**: El sistema DEBE permitir iniciar el registro de una nueva cuenta desde la tarjeta `"Nueva cuenta"` en la pestaña `Cuentas` del panel principal.
- **FR-002**: El formulario de creación DEBE solicitar únicamente los campos generales: nombre de la cuenta (obligatorio, no vacío tras recortar espacios y máximo 50 caracteres, permitiendo nombres repetidos), tipo de cuenta (`Bancaria` o `Efectivo`, con ejemplos de ayuda como `"Ej. Ahorros Bancolombia"` y `"Ej. Billetera o alcancía"`) y saldo inicial, validando cada campo al perder el foco y actualizando o limpiando el error en tiempo real mientras se corrige.
- **FR-003**: El campo de saldo inicial DEBE aceptar un valor vacío o cero como `0`, filtrar en vivo la escritura permitiendo únicamente dígitos, un único separador decimal (`.` o `,`) y hasta 2 decimales, rechazar montos que excedan el límite máximo permitido, mostrar el símbolo de la moneda base y formatear millares con punto (`.`) y decimales con coma (`,`) en tiempo real sin alterar la posición del cursor.
- **FR-004**: El sistema DEBE ofrecer una barra inferior fija con el botón `"Crear cuenta"`, el cual DEBE permanecer deshabilitado hasta que los campos obligatorios estén correctamente diligenciados y sin errores de validación, y deshabilitarse mientras guarda para evitar envíos duplicados; al guardar exitosamente DEBE regresar automáticamente al panel principal reflejando la nueva cuenta y, ante un fallo inesperado, rehabilitar el botón mostrando un mensaje breve de error para reintentar sin perder los datos ingresados.
- **FR-005**: El sistema DEBE permitir cancelar y regresar al panel principal desde el botón superior de retroceso o el botón atrás del sistema sin guardar cambios, y preservar el borrador del formulario ante rotaciones de pantalla.
- **FR-006**: Ningún tipo de cuenta (`Bancaria` o `Efectivo`) DEBE exigir ni mostrar en el formulario de la Historia 002 institución financiera, exención 4x1000 ni tasa efectiva anual (`% E.A.`), atributos diferidos a la Historia #16.
- **FR-007**: Toda cuenta creada en la Historia 002 DEBE asociarse automáticamente a la moneda base configurada; el formulario DEBE mostrar la moneda base como referencia informativa no editable (sin abrir el catálogo de selección de divisas en esta historia).
- **FR-008**: El panel principal DEBE consolidar el patrimonio disponible sumando los saldos de las cuentas registradas en la moneda base (el soporte multimoneda queda diferido a la Historia #7).
- **FR-009**: El panel principal DEBE ofrecer dos pestañas navegables mediante toque o deslizamiento horizontal (`Patrimonio` y `Cuentas`), mostrar un estado neutro de carga inicial y conservar la pestaña activa ante rotaciones de pantalla independientemente de si existen cuentas o no.
- **FR-010**: La pestaña `Patrimonio` DEBE mostrar el saldo consolidado formateado según el formato monetario oficial (signo, símbolo propio de la divisa y monto sin sufijo ISO) con el código ISO en un elemento visual separado y el conteo de cuentas, seguido de la composición `Bancaria` / `Efectivo` y la distribución por cuenta ordenada de mayor a menor saldo con enlace `Ver cuentas`.
- **FR-011**: Cuando no existan cuentas registradas, la pestaña `Patrimonio` DEBE mostrar el patrimonio en cero (`"Sin cuentas"`) y una tarjeta de primer paso con el botón `"Nueva cuenta"` que inicie el registro; cuando exista al menos una cuenta, dicha tarjeta NO DEBE mostrarse aunque el patrimonio total sea cero.
- **FR-012**: La pestaña `Cuentas` DEBE mostrar una cuadrícula de 2 columnas con la tarjeta punteada `"Nueva cuenta"` en primer lugar, seguida de las cuentas registradas ordenadas alfabéticamente por nombre.
- **FR-013**: Cada tarjeta de cuenta en la cuadrícula DEBE mostrar la etiqueta unificada de tipo (`"BANCARIA"` o `"EFECTIVO"`), nombre, saldo formateado con el símbolo propio de la moneda base (sin sufijo ISO) y el código ISO en un elemento separado, truncando textos largos limpiamente sin desbordamientos, en modo solo lectura (edición y eliminación diferidas a la Historia #15).
- **FR-014**: El ícono de Ajustes en la barra superior del panel principal DEBE mantenerse visible pero visualmente deshabilitado y sin acción al tocarlo hasta la historia de Ajustes.
- **FR-015**: Todos los textos visibles, ejemplos de ayuda y mensajes de validación DEBEN estar redactados en español natural sin jerga técnica.

### Entidades Clave

- **Cuenta de Dinero**: Representa un depósito de liquidez o compartimiento físico del usuario (ej. cuenta bancaria, billetera, alcancía) con identificador único, nombre, tipo (`Bancaria` o `Efectivo`), saldo exacto en centavos y divisa base asociada.
- **Resumen Patrimonial**: Vista consolidada del saldo disponible en la moneda base calculada a partir de las cuentas registradas del usuario.

## Criterios de Éxito *(obligatorio)*

### Resultados Medibles

- **SC-001**: El usuario puede registrar una cuenta con su saldo inicial y verla reflejada en el panel principal en menos de 20 segundos.
- **SC-002**: El 100% de los saldos iniciales y totales patrimoniales se almacenan y muestran con exactitud hasta el centavo, sin pérdida de precisión ni mezcla arbitraria entre divisas distintas.
- **SC-003**: El 100% de las entradas inválidas se previenen en vivo al escribir el saldo (caracteres no numéricos, signos negativos, separadores duplicados o más de 2 decimales) o muestran validación clara al perder el foco manteniendo deshabilitado el botón `"Crear cuenta"` hasta su corrección (nombre vacío, mayor a 50 caracteres o monto fuera de límite).
- **SC-004**: El 100% de las cuentas creadas persisten tras cerrar y reabrir la aplicación, distinguiendo siempre el estado sin cuentas del estado con cuentas en saldo `$ 0`.
- **SC-005**: El 100% de los montos visibles en el panel principal y tarjetas de cuenta siguen el formato monetario oficial de la aplicación (símbolo propio de divisa y código ISO mostrado como elemento separado).

## Supuestos y Límites de Alcance

- **Dependencia previa**: Requiere que el usuario haya completado la selección de moneda base (Historia 001: `001-onboarding-divisa-base`).
- Aplicación de uso personal, monousuario, 100% offline y en español.
- **Formato de saldos en panel principal**: Los montos enteros exactos omiten `,00` (ej. `$ 1.500.000`) y los montos con centavos muestran siempre 2 decimales con coma (ej. `$ 5.000,50`).
- **Fuera de alcance en esta especificación**: Edición y eliminación de cuentas existentes (Historia #15), atributos bancarios avanzados como institución financiera, exención 4x1000 y tasa % E.A. (Historia #16), cuentas en divisas extranjeras y multimoneda (Historia #7), registro de ingresos, gastos y transferencias (Historias #3, #4 y #6), filtros por fecha (#5), tasa de cambio manual TRM (#8), tarjetas de crédito (#9 y #10), cajitas de ahorro (#11 y #12), categorías (#13), exportación CSV (#14) y pantalla de Ajustes.
