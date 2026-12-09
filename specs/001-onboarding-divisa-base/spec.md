# Especificación de Funcionalidad: Selección Inicial de Moneda Base (Onboarding)

**Directorio de Feature**: `specs/001-onboarding-divisa-base`

**Creado**: 2026-12-09

**Estado**: Validado (Listo para planificación)

**Entrada**: Auditoría y formalización de la pantalla de bienvenida y selección inicial de moneda base para uso personal directo al grano.

## Clarifications

### Session 2026-12-09

- Q: ¿Cómo debe mostrarse el ejemplo de formato monetario dentro de la tarjeta destacada de moneda seleccionada? → A: Mostrar siempre 2 decimales con el formato oficial de la aplicación usando el símbolo propio de cada divisa y sin repetir el código ISO que ya aparece en la tarjeta (ej. `$ 1.250.000,00`, `€ 1.250.000,00`, `NT$ 1.250.000,00`).
- Q: ¿Qué texto y comportamiento visual debe tener el botón fijo de confirmación inferior? → A: Texto contextual dinámico (`"Continuar con <CÓDIGO>"`, ej. `"Continuar con COP"`) con estado deshabilitado mientras se guarda la preferencia.
- Q: ¿Cómo deben comportarse la moneda seleccionada al abrir el catálogo completo y la 6.ª moneda temporal en la lista rápida? → A: Fijar la moneda activa al inicio del catálogo completo y conservar la 6.ª moneda en la lista rápida durante la sesión de onboarding aunque el usuario alterne hacia una de las 5 frecuentes.
- Q: ¿Cómo debe responder la pantalla si ocurre un fallo inesperado al guardar la moneda base en el almacenamiento local? → A: Rehabilitar el botón de confirmación y mostrar un mensaje breve de error en lenguaje cotidiano permitiendo reintentar sin perder la selección.

## Escenarios de Usuario y Pruebas *(obligatorio)*

### Historia de Usuario 1 - Elegir moneda base en el primer inicio (Prioridad: P1)

Como usuario que abre la aplicación por primera vez, quiero ver directamente una única pantalla para confirmar o cambiar mi moneda principal sin pasos introductorios innecesarios, para comenzar a usar la aplicación en pocos segundos.

**Por qué esta prioridad**: Es la puerta de entrada obligatoria antes de registrar cuentas o ver el patrimonio.

**Prueba independiente**: Abrir la aplicación sin moneda base configurada, confirmar la moneda preseleccionada o seleccionar otra de la lista rápida y verificar que la preferencia se guarda y se navega al panel principal.

**Escenarios de Aceptación**:

1. **Dado** que el usuario abre la aplicación por primera vez (sin moneda base guardada), **Cuando** finaliza la carga inicial, **Entonces** visualiza directamente la pantalla de selección de moneda con una moneda preseleccionada según la configuración regional del dispositivo (o `COP` si no coincide con ninguna divisa disponible), junto a una lista de acceso rápido de monedas frecuentes y un aviso breve indicando que podrá cambiarla luego en Ajustes y usar otras divisas en sus cuentas.
2. **Dado** que el usuario se encuentra en la pantalla de selección de moneda, **Cuando** toca una moneda de la lista de acceso rápido, **Entonces** dicha moneda queda marcada visualmente como la selección activa de inmediato.
3. **Dado** que el usuario ha elegido su moneda principal, **Cuando** pulsa el botón contextual de confirmación (ej. `"Continuar con COP"`), **Entonces** el botón se deshabilita mientras se guarda la preferencia, la moneda queda guardada localmente en el dispositivo y el usuario accede al panel principal sin posibilidad de volver atrás a esta pantalla mediante el botón de retroceso del sistema.

---

### Historia de Usuario 2 - Buscar y elegir una divisa fuera de la lista rápida (Prioridad: P2)

Como usuario que desea una moneda distinta a las frecuentes, quiero explorar y buscar en el catálogo completo de divisas por nombre o código, para configurar cualquier moneda internacional sin fricción.

**Por qué esta prioridad**: Garantiza soporte real multimoneda desde el primer uso sin sobrecargar la pantalla principal con más de cien opciones.

**Prueba independiente**: Abrir el selector de catálogo completo desde la pantalla inicial, buscar una moneda por nombre con o sin tildes o por código ISO, seleccionarla y confirmar que aparece seleccionada en la pantalla principal.

**Escenarios de Aceptación**:

1. **Dado** que el usuario está en la pantalla de selección inicial, **Cuando** pulsa la opción para explorar otras divisas (texto claro en español natural, ej. `"Buscar otra divisa"`), **Entonces** se abre un panel con el catálogo completo de divisas, la búsqueda vacía, la moneda actualmente seleccionada fijada al inicio de la lista y el resto ordenado alfabéticamente.
2. **Dado** que el panel del catálogo está abierto, **Cuando** el usuario escribe un término parcial de código o nombre (sin importar mayúsculas, minúsculas o tildes), **Entonces** la lista se filtra en tiempo real y actualiza el contador de divisas coincidentes.
3. **Dado** que el usuario escribe un término que no coincide con ninguna divisa, **Cuando** la lista queda vacía, **Entonces** se muestra un mensaje claro y amigable en lenguaje cotidiano (sin códigos técnicos como `"404"`) indicando que no hay resultados para esa búsqueda.
4. **Dado** que el usuario selecciona una divisa del catálogo que no estaba entre las 5 frecuentes, **Cuando** se cierra el panel del catálogo, **Entonces** esa divisa queda marcada como activa y visible como 6.ª opción en la lista rápida durante esa sesión de la pantalla (incluso si el usuario alterna luego hacia una de las 5 frecuentes).

---

### Historia de Usuario 3 - Ingreso directo en aperturas posteriores (Prioridad: P1)

Como usuario que ya configuró su moneda base, quiero entrar directamente al panel principal cada vez que abro la aplicación, sin ver ni parpadear la pantalla de selección inicial.

**Por qué esta prioridad**: Evita fricción recurrente en el uso diario.

**Prueba independiente**: Tras confirmar una moneda base, cerrar y reabrir la aplicación y comprobar que muestra únicamente un indicador neutro mientras lee la preferencia y entra directo al panel principal.

**Escenarios de Aceptación**:

1. **Dado** que existe una moneda base guardada previamente, **Cuando** el usuario abre la aplicación, **Entonces** la pantalla de selección de moneda nunca se muestra ni parpadea y la aplicación abre directamente en el panel principal.

---

### Casos Borde

- **Doble pulsación rápida al confirmar:** Al pulsar repetidamente el botón de confirmación mientras se guarda la preferencia, la acción debe ejecutarse una sola vez evitando navegaciones o escrituras duplicadas.
- **Moneda regional desconocida o no soportada:** Si la configuración regional del dispositivo devuelve una divisa ausente en el catálogo o indeterminada, el sistema selecciona `COP` (Peso colombiano) sin error.
- **Rotación de pantalla o cambio de configuración:** La moneda temporalmente seleccionada (incluyendo una elegida desde el catálogo completo) y el texto de búsqueda activo se preservan sin reiniciarse a la moneda por defecto.
- **Búsqueda con espacios o caracteres especiales:** Los espacios iniciales/finales se ignoran al filtrar; limpiar la búsqueda con la acción de borrado restaura de inmediato el listado completo.
- **Fallo al cargar el catálogo extendido:** Si por alguna causa el catálogo completo no estuviera disponible, el panel sigue operativo mostrando al menos las monedas frecuentes predeterminadas.
- **Botón atrás del sistema tras confirmar:** Una vez en el panel principal, retroceder no debe regresar a la pantalla de onboarding.
- **Botón atrás con el catálogo abierto:** Cerrar el panel del catálogo con retroceso o gesto de cierre conserva la moneda que ya estaba seleccionada previamente sin descartar la pantalla de onboarding.
- **Coherencia del formato monetario:** Cualquier muestra de formato de saldo presentada en la tarjeta destacada debe mostrar siempre 2 decimales y coincidir exactamente con el formato numérico oficial de toda la aplicación, usando el símbolo propio de cada divisa sin repetir el código ISO que ya figura en el encabezado de la tarjeta (ej. `$ 1.250.000,00`, `€ 1.250.000,00`, `NT$ 1.250.000,00`), sin solaparse con la etiqueta `"Formato de balance"`.
- **Gesto lúdico de marca:** El gesto de revelación de marca al deslizar hacia abajo desde el tope superior no debe bloquear el desplazamiento vertical normal ni interferir con la selección o confirmación de moneda.
- **Error inesperado al guardar la preferencia:** Si falla la escritura en almacenamiento local, el botón de confirmación se rehabilita y aparece un mensaje breve de error en lenguaje cotidiano (ej. `"No se pudo guardar tu moneda. Intenta de nuevo."`) conservando la selección actual para permitir reintentar.
- **Reapertura del catálogo:** Al cerrar y volver a abrir el catálogo completo, el filtro de búsqueda inicia vacío y la moneda actualmente activa vuelve a mostrarse fijada en primer lugar.

## Requisitos *(obligatorio)*

### Requisitos Funcionales

- **FR-001**: El sistema DEBE mostrar la pantalla de selección de moneda base únicamente cuando no exista una moneda base guardada localmente en el dispositivo.
- **FR-002**: Mientras determina si ya existe una moneda base configurada, el sistema DEBE mostrar un estado neutro de espera sin renderizar momentáneamente la pantalla de selección.
- **FR-003**: El flujo inicial DEBE consistir en una sola pantalla directa al grano (sin pantallas introductorias o carruseles promocionales).
- **FR-004**: La pantalla DEBE mostrar una cabecera sobria enfocada en la selección de moneda y conservar un gesto interactivo lúdico al deslizar hacia abajo desde el tope superior que revele la marca de la aplicación con retroalimentación háptica al alcanzar el umbral, manteniéndose visible hasta que el usuario deslice hacia arriba para ocultarla, sin obstaculizar el desplazamiento vertical normal de la pantalla.
- **FR-005**: La pantalla DEBE informar brevemente al usuario que la moneda principal podrá modificarse posteriormente en Ajustes y que podrá registrar otras monedas en sus cuentas.
- **FR-006**: Al iniciar la selección, el sistema DEBE preseleccionar automáticamente la moneda correspondiente a la configuración regional del dispositivo si existe en el catálogo; en caso contrario, DEBE usar `COP` (Peso colombiano).
- **FR-007**: El sistema DEBE mostrar una lista de acceso rápido con 5 monedas frecuentes (`COP`, `USD`, `EUR`, `MXN`, `ARS`) y, si la moneda preseleccionada por región o elegida desde el catálogo es externa a esa lista, agregarla como 6.ª opción y conservarla visible en la lista rápida durante esa sesión de la pantalla aunque luego el usuario seleccione una de las 5 frecuentes.
- **FR-008**: La pantalla DEBE mostrar una tarjeta destacada superior con la moneda actualmente seleccionada (código ISO, bandera y nombre legible) junto a una vista previa del formato de saldo **siempre con 2 decimales** siguiendo el formato monetario oficial de la aplicación con el símbolo propio de la divisa y sin repetir el código ISO en la vista previa (por ejemplo, `$ 1.250.000,00`, `€ 1.250.000,00`, `NT$ 1.250.000,00`, usando punto para miles y coma para decimales), evitando cualquier solapamiento con la etiqueta `"Formato de balance"`.
- **FR-009**: El sistema DEBE ofrecer un acceso claro en español natural (ej. `"Buscar otra divisa"`) que abra un panel modal con el catálogo completo de divisas, fijando la moneda actualmente seleccionada al principio de la lista (seguida del resto en orden alfabético) cuando coincida con el filtro activo, reiniciando la búsqueda vacía en cada nueva apertura, con búsqueda en tiempo real tolerante a mayúsculas, tildes y espacios, contador de resultados y acción para limpiar la búsqueda.
- **FR-010**: Cuando la búsqueda en el catálogo no arroje coincidencias, el sistema DEBE mostrar un estado vacío claro en lenguaje cotidiano (prohibidos códigos técnicos como `"404"`).
- **FR-011**: El sistema DEBE ofrecer una acción fija en la parte inferior con texto contextual dinámico según la moneda elegida (ej. `"Continuar con COP"`), deshabilitándola mientras persiste la preferencia para evitar envíos duplicados, guardando localmente y navegando al panel principal retirando el onboarding del historial; en caso de error al guardar, DEBE rehabilitar la acción y presentar un mensaje breve de error permitiendo reintentar sin perder la selección.
- **FR-012**: El sistema DEBE conservar el estado de la selección temporal y del buscador ante cambios de orientación de pantalla.

### Entidades Clave

- **Divisa (`Currency`)**: Representa una moneda disponible con código ISO de 3 letras (ej. `COP`, `USD`, `EUR`), nombre legible en español, representación visual de bandera y símbolo monetario propio (ej. `$`, `€`, `£`).
- **Preferencia de Moneda Base**: Configuración local única que almacena el código ISO de la divisa principal elegida por el usuario; su ausencia determina la activación del onboarding.

## Criterios de Éxito *(obligatorio)*

### Resultados Medibles

- **SC-001**: El usuario puede completar la selección y entrar al panel principal en menos de 10 segundos cuando elige una moneda frecuente (máximo 2 toques: elegir moneda y confirmar, o 1 toque si acepta la preseleccionada).
- **SC-002**: El usuario puede localizar y seleccionar cualquier moneda del catálogo completo en menos de 15 segundos escribiendo hasta 3 caracteres de su código o nombre.
- **SC-003**: En el 100% de las aperturas posteriores a la confirmación, la aplicación entra al panel principal sin mostrar ni parpadear la pantalla de selección de moneda.
- **SC-004**: El 100% de los textos visibles y ejemplos de formato numérico en la pantalla y en el catálogo utilizan español natural sin jerga técnica y coinciden con el formato monetario oficial de la aplicación.

## Supuestos y Límites de Alcance

- Aplicación de uso personal, monousuario, 100% offline y en español.
- **Fuera de alcance en esta especificación:** La pantalla de Ajustes donde el usuario podrá cambiar la moneda base posteriormente se definirá en su propia especificación futura; esta feature únicamente establece la configuración inicial y comunica esa posibilidad.
- El catálogo completo de divisas reside localmente en la aplicación sin requerir conexión a internet.
