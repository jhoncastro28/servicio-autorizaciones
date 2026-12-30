# Registro de decisiones - DS-BE-20261228-f2nn
Inicio: 2026-12-30 16:51 · Fin de la Parte 1: 2026-12-30 17:26 · Fin: 2026-12-30 18:41

## Supuestos
| # | Supuesto | Por qué lo asumí | Qué cambiaría si es falso |
|---|---|---|---|
| S-01 | La autorización 11 se rechazó por CARENCIA. | Los datos no traen el motivo; la póliza llevaba 9 días y el servicio exige 30. | Se corrige el motivo de esa fila en los datos de ejemplo. |
| S-02 | Un servicio anterior al inicio de la póliza se rechaza por CARENCIA. | No han transcurrido los días exigidos y los rechazos deben guardarse. | Se agrega una regla con su propio motivo. |
| S-03 | El servicio queda cubierto el mismo día en que se cumple la carencia. | El glosario habla de días que deben haber transcurrido. | Cambia la comparación en `ReglaCarencia`. |
| S-04 | La primera página del historial es la 0. | El contrato no indica desde dónde se cuenta. | Se resta 1 al recibir `pagina`. |
| S-05 | Repetir una clave mientras la primera solicitud sigue en curso devuelve la autorización PENDIENTE. | Es la misma autorización y evita que el cliente espere. | La repetición tendría que esperar el resultado de la Agenda. |
| S-06 | Después de un 503 también se consulta la referencia. | El contrato no aclara si la Agenda pudo registrar la reserva. | Se puede reintentar sin consultar. |
| S-07 | Se aceptan fechas de servicio pasadas y futuras, sin límite. Para una fecha futura se supone que la póliza seguirá en su estado actual. | Las reglas se evalúan a la fecha de servicio, los datos de ejemplo tienen fechas pasadas y el contrato no define un motivo de rechazo por fecha. | Si producto fija un plazo, se agrega una regla con su propio motivo. Si solo se prohíben fechas pasadas, basta con validar el campo `fechaServicio`. |

## Decisiones
### D-01 Capas por paquete
- **Tema:** arquitectura
- **Contexto:** producto agrega o ajusta reglas casi todos los meses y el equipo de soporte mantendrá el servicio.
- **Alternativas consideradas:**
  - Hexagonal completa: aísla mejor el dominio, pero agrega interfaces y conversiones para solo 3 entidades.
  - Controller-Service-Repository: es la más rápida, pero las reglas tienden a acumularse en un solo servicio.
- **Decisión:** separar en `api`, `aplicacion`, `dominio` e `infraestructura`.
- **Por qué:** mantiene las reglas aisladas y el código fácil de recorrer, sin una estructura mayor que el problema.
- **Consecuencias y trade-offs:** gano claridad; la separación depende de la disciplina del equipo.
- **Dónde se ve:** paquetes de `com.amparosalud.autorizaciones`.

### D-02 PostgreSQL con Docker
- **Tema:** stack
- **Contexto:** el servicio empieza con 5,4 millones de autorizaciones y el historial debe responder en menos de 300 ms.
- **Alternativas consideradas:**
  - H2 en archivo: no requiere instalación, pero no es un motor de producción.
  - H2 en memoria: es la más simple, pero pierde los datos al reiniciar y consume mucha RAM con ese volumen.
- **Decisión:** PostgreSQL en un contenedor de Docker.
- **Por qué:** simula un escenario más realista y tengo conocimientos en Docker, un ambiente en el que me siento cómodo.
- **Consecuencias y trade-offs:** las mediciones son más representativas; quien ejecute el proyecto necesita Docker.
- **Dónde se ve:** `compose.yaml` y `application.properties`.

### D-03 Esquema versionado con Flyway
- **Tema:** datos
- **Contexto:** los datos se conservan entre reinicios y otro equipo mantendrá la base.
- **Alternativas consideradas:**
  - `schema.sql`: es más simple, pero no registra qué cambios se aplicaron.
  - Hibernate automático: evita escribir SQL, pero da menos control sobre tipos e índices.
- **Decisión:** migraciones SQL numeradas con Flyway.
- **Por qué:** se sabe qué estructura tiene cada base y cómo llegó ahí; los tipos y los índices quedan a la vista.
- **Consecuencias y trade-offs:** agrego una dependencia y cada corrección a algo ya aplicado necesita otra migración.
- **Dónde se ve:** `src/main/resources/db/migration`.

### D-04 Maven Wrapper
- **Tema:** operación
- **Contexto:** el proyecto debe instalarse, ejecutarse y probarse con comandos simples en cualquier equipo.
- **Alternativas consideradas:**
  - Maven instalado: deja el repositorio más limpio, pero cada persona debe instalarlo y las versiones pueden diferir.
  - Gradle: compila más rápido en proyectos grandes, pero aquí la diferencia casi no se notaría.
  - Compilar dentro de Docker: no exige Java, pero es más lento y complica las pruebas con contenedores.
- **Decisión:** usar el wrapper `mvnw`.
- **Por qué:** es lo más práctico para este ejercicio y para quien lo evalúa: no hay que instalar Maven.
- **Consecuencias y trade-offs:** agrego tres archivos al repositorio y la primera ejecución necesita internet.
- **Dónde se ve:** `mvnw`, `mvnw.cmd` y `.mvn/wrapper`.

### D-05 Spring Data JPA
- **Tema:** stack
- **Contexto:** hay 3 entidades con operaciones sencillas, un historial paginado y un cupo que necesita bloqueo.
- **Alternativas consideradas:**
  - JdbcClient: da control total del SQL, pero obliga a escribir a mano consultas, conversiones y paginación.
  - Hibernate sin Spring Data: da más control sobre la sesión, pero obliga a escribir los repositorios.
- **Decisión:** Spring Data JPA, con el esquema a cargo de Flyway.
- **Por qué:** evita código repetitivo e incluye paginación y bloqueos.
- **Consecuencias y trade-offs:** el SQL queda menos visible, así que hay que revisar el plan de la consulta del historial.
- **Dónde se ve:** `pom.xml` y `application.properties`.

### D-06 Testcontainers para las pruebas de integración
- **Tema:** pruebas
- **Contexto:** el bloqueo del cupo y las restricciones únicas dependen del motor de base de datos.
- **Alternativas consideradas:**
  - H2 en pruebas: es rápida, pero se comporta distinto a PostgreSQL y puede ocultar errores.
  - PostgreSQL de desarrollo: no agrega nada, pero las pruebas ensuciarían los datos.
- **Decisión:** un PostgreSQL desechable con Testcontainers.
- **Por qué:** las pruebas usan el mismo motor que el servicio y validan también las migraciones.
- **Consecuencias y trade-offs:** las pruebas necesitan Docker y tardan más en arrancar.
- **Dónde se ve:** `EntornoPrueba`.

### D-07 Identificador numérico consecutivo
- **Tema:** datos
- **Contexto:** los datos de ejemplo usan ids del 1 al 11 y la tabla tendrá 5,4 millones de filas.
- **Alternativas consideradas:**
  - UUID: no se puede adivinar, pero ocupa el doble y no coincide con los datos de ejemplo.
  - Id compuesto por afiliado y número: agrupa por afiliado, pero complica la URL `/autorizaciones/{id}` del contrato.
- **Decisión:** `BIGINT` generado por la base de datos.
- **Por qué:** encaja con los datos existentes y mantiene pequeño el índice.
- **Consecuencias y trade-offs:** el id es predecible, así que el acceso depende del token y no de ocultar el id.
- **Dónde se ve:** `V1__crear_tablas.sql` y `Autorizacion`.

### D-08 Datos de ejemplo separados del esquema
- **Tema:** datos
- **Contexto:** los datos de ejemplo se cargan al iniciar, pero no deben llegar a producción.
- **Alternativas consideradas:**
  - Junto al esquema: es lo más simple, pero llegarían a todos los ambientes.
  - Clase Java al iniciar: es flexible, pero agrega código y debe evitar duplicados.
- **Decisión:** un script de Flyway en una carpeta aparte.
- **Por qué:** se cargan solos y se pueden desactivar por configuración.
- **Consecuencias y trade-offs:** en producción hay que definir `DATOS_EJEMPLO=false`.
- **Dónde se ve:** `db/datos-ejemplo` y `ConfiguracionDatosEjemplo`.

### D-09 Una clase por regla de cobertura
- **Tema:** patrón
- **Contexto:** producto agrega o ajusta reglas casi todos los meses.
- **Alternativas consideradas:**
  - Un método con condicionales: es más corto, pero crece y se enreda con cada regla.
  - Motor de reglas como Drools: permite cambiar reglas sin tocar Java, pero agrega un lenguaje y una herramienta que soporte tendría que aprender para solo tres reglas.
- **Decisión:** patrón Strategy: cada regla implementa `ReglaCobertura`.
- **Por qué:** se agrega una regla sin modificar las demás y cada una se prueba por separado.
- **Consecuencias y trade-offs:** hay más archivos y el orden depende de `@Order`.
- **Dónde se ve:** `dominio/reglas`.

### D-10 Orden de las reglas: póliza, carencia y cupo
- **Tema:** diseño
- **Contexto:** una solicitud puede incumplir varias reglas y la respuesta lleva un solo motivo.
- **Alternativas consideradas:**
  - Cupo primero: consultaría la base de datos aunque la póliza esté suspendida.
  - Evaluar todas y devolver la lista de motivos: informa más, pero el contrato define un solo motivo.
- **Decisión:** evaluar de lo general a lo específico y detenerse en el primer rechazo.
- **Por qué:** el cupo, la única regla que consulta la base de datos, se evalúa solo si hace falta.
- **Consecuencias y trade-offs:** el solicitante ve un motivo a la vez.
- **Dónde se ve:** `EvaluadorCobertura` y el `@Order` de cada regla.

### D-11 PENDIENTE consume cupo
- **Tema:** diseño
- **Contexto:** una autorización PENDIENTE puede tener ya una reserva en la Agenda.
- **Alternativas consideradas:**
  - No contarla: libera el cupo, pero se podría exceder si la reserva sí existía.
  - Contarla solo durante un tiempo: libera el cupo después, pero hay que definir ese plazo y aún podría existir la reserva.
- **Decisión:** CONFIRMADA y PENDIENTE consumen cupo; ANULADA y RECHAZADA no.
- **Por qué:** garantiza que nunca se exceda el cupo anual.
- **Consecuencias y trade-offs:** una PENDIENTE sin resolver retiene el cupo.
- **Dónde se ve:** `AutorizacionRepository.contar`.

### D-12 Bloqueo del afiliado para respetar el cupo
- **Tema:** datos
- **Contexto:** dos solicitudes simultáneas podrían tomar el último cupo.
- **Alternativas consideradas:**
  - Transacción serializable: evita el bloqueo explícito, pero obliga a reintentar los conflictos.
  - No controlarlo: es más simple, pero permite exceder el cupo.
- **Decisión:** bloquear la fila del afiliado mientras se evalúa y se guarda la solicitud.
- **Por qué:** es simple y solo hace esperar a las solicitudes del mismo afiliado.
- **Consecuencias y trade-offs:** las solicitudes de un afiliado se atienden de a una.
- **Dónde se ve:** `AfiliadoRepository.buscarYBloquear` y `CupoConcurrenteTest`.

### D-13 422 si el afiliado o el servicio no existen
- **Tema:** diseño
- **Contexto:** la solicitud puede referirse a un afiliado o servicio que no está registrado.
- **Alternativas consideradas:**
  - 404: es conocido, pero parece que no existe la URL.
  - 400: es el error más general, pero no distingue una petición mal escrita de un dato que no existe.
- **Decisión:** 422 al crear y 404 al consultar.
- **Por qué:** al crear, la petición está bien escrita y lo que no es válido es el dato.
- **Consecuencias y trade-offs:** estas solicitudes no se guardan, porque no hay a quién asociarlas.
- **Dónde se ve:** `ManejadorErrores`.

### D-14 Paginación sin total
- **Tema:** rendimiento
- **Contexto:** el historial debe responder en menos de 300 ms con 5,4 millones de autorizaciones.
- **Alternativas consideradas:**
  - Incluir el total: es más completo, pero exige otra consulta para contar.
  - Paginación por cursor: es más rápida en páginas lejanas, pero no usa los parámetros `pagina` y `tamano` del contrato.
- **Decisión:** página y tamaño, con un máximo de 100, e indicar si hay más resultados. La página llega hasta 10.000.
- **Por qué:** evita el conteo y limita cuánto puede pedir una sola petición.
- **Consecuencias y trade-offs:** el cliente no sabe cuántas páginas hay en total.
- **Dónde se ve:** `ConsultaAutorizaciones` y `PaginaHistorial`.

### D-15 201 también para las solicitudes rechazadas
- **Tema:** diseño
- **Contexto:** los rechazos también se guardan y tienen id.
- **Alternativas consideradas:**
  - 422 si se rechaza: se nota en el código HTTP, pero parece un error de la petición.
  - 200 siempre: evita que un rechazo parezca una creación, pero no indica que se guardó un registro nuevo.
- **Decisión:** responder 201 siempre que se guarde una decisión.
- **Por qué:** el rechazo es un resultado del negocio, no un error.
- **Consecuencias y trade-offs:** el cliente debe leer `estado` para conocer la decisión.
- **Dónde se ve:** `AutorizacionController`.

### D-16 Spring Security para validar los tokens
- **Tema:** seguridad
- **Contexto:** hay dos perfiles, CLINICA y ASESOR, con un token fijo cada uno.
- **Alternativas consideradas:**
  - Filtro propio sin librería: agrega menos dependencias, pero es fácil dejar un endpoint sin proteger.
  - OAuth2 con un proveedor de identidad: identifica a cada persona y los tokens vencen, pero el enunciado pide no integrar proveedores reales.
- **Decisión:** Spring Security con un filtro que convierte el token en un perfil.
- **Por qué:** es una librería probada y toda ruta sin una regla queda bloqueada.
- **Consecuencias y trade-offs:** hay más configuración; los tokens fijos no vencen ni identifican a una persona.
- **Dónde se ve:** `ConfiguracionSeguridad` y `FiltroToken`.

### D-17 Omitir el diagnóstico para ASESOR
- **Tema:** seguridad
- **Contexto:** ASESOR consulta autorizaciones, pero no puede ver el diagnóstico.
- **Alternativas consideradas:**
  - Enmascararlo: mantiene la misma respuesta para todos, pero revela que el dato existe.
  - Crear un endpoint por perfil: separa por completo las respuestas, pero duplica código y se sale de los tres endpoints pedidos.
- **Decisión:** no incluir el campo en la respuesta.
- **Por qué:** el dato no sale del servicio.
- **Consecuencias y trade-offs:** la forma de la respuesta cambia según el perfil.
- **Dónde se ve:** `DetalleAutorizacion` y `SeguridadApiTest`.

### D-18 Cifrar el diagnóstico en la base de datos
- **Tema:** seguridad
- **Contexto:** el diagnóstico hace parte de la historia clínica.
- **Alternativas consideradas:**
  - No cifrarlo: es más simple, pero lo vería quien acceda a la base o a una copia de seguridad.
  - Cifrar solo el disco de la base: no cambia el código, pero no protege de quien consulta las tablas.
- **Decisión:** guardarlo cifrado.
- **Por qué:** quiero protegerlo también fuera de la API.
- **Consecuencias y trade-offs:** no se puede buscar por diagnóstico en SQL y, si se pierde la clave, los datos no se recuperan. La rotación de claves queda pendiente.
- **Dónde se ve:** `CifradorDiagnostico` y `V2__ampliar_diagnostico_cifrado.sql`.

### D-19 Cifrar en la aplicación con AES-GCM
- **Tema:** seguridad
- **Contexto:** hay que elegir dónde se cifra el diagnóstico.
- **Alternativas consideradas:**
  - `pgcrypto`: se resuelve en SQL, pero la clave viaja en las consultas y puede quedar en los registros de la base.
  - AES-CBC en la aplicación: es conocido, pero no detecta alteraciones sin agregar otra verificación.
- **Decisión:** AES-GCM con las librerías de Java y la clave en la configuración.
- **Por qué:** la base nunca recibe la clave ni el texto original, y se detecta si alguien altera el dato.
- **Consecuencias y trade-offs:** la aplicación administra la clave; las autorizaciones de ejemplo se cargan con una migración en Java.
- **Dónde se ve:** `CifradorDiagnostico` y `AutorizacionesEjemplo`.

### D-20 409 si la clave de idempotencia se repite con otro cuerpo
- **Tema:** diseño
- **Contexto:** dos solicitudes con el mismo `Idempotency-Key` devuelven la misma autorización, pero no se indica qué pasa si el cuerpo cambia.
- **Alternativas consideradas:**
  - Devolver la autorización original: es la lectura literal, pero el cliente creería que se procesó la solicitud nueva.
  - Procesar la solicitud como nueva: atiende el cuerpo recibido, pero incumple que una clave devuelva la misma autorización.
- **Decisión:** con el mismo cuerpo se devuelve la original; con otro cuerpo, 409.
- **Por qué:** reutilizar una clave para otra solicitud es un error del cliente y conviene avisarlo.
- **Consecuencias y trade-offs:** hay que comparar la solicitud con la autorización guardada.
- **Dónde se ve:** `RegistroAutorizaciones` y la restricción única de `V3__agregar_idempotencia_y_reserva.sql`.

### D-21 Llamar a la Agenda sin una transacción abierta
- **Tema:** arquitectura
- **Contexto:** la Agenda puede tardar varios segundos. En el incidente del Validador se agotó el pool de conexiones.
- **Alternativas consideradas:**
  - Una sola transacción: es más simple, pero retiene una conexión mientras responde la Agenda.
  - Reservar en segundo plano con una cola: la petición responde de inmediato, pero el enunciado pide reservar durante la misma petición.
- **Decisión:** guardar como PENDIENTE, llamar a la Agenda y actualizar en otra transacción.
- **Por qué:** una Agenda lenta no deja sin conexiones a las consultas.
- **Consecuencias y trade-offs:** son dos escrituras; si el servicio se detiene en medio, la autorización queda PENDIENTE.
- **Dónde se ve:** `ServicioAutorizaciones` y `RegistroAutorizaciones`.

### D-22 Consultar por referencia antes de reintentar
- **Tema:** patrón
- **Contexto:** la Agenda registra la reserva al recibir la llamada, aunque responda tarde, y no reconoce referencias repetidas.
- **Alternativas consideradas:**
  - Repetir la llamada directamente: es más rápido, pero puede crear dos reservas.
  - No reintentar nunca: elimina el riesgo de duplicar, pero deja más autorizaciones PENDIENTE e incumple el reintento pedido.
- **Decisión:** consultar la referencia después de cada intento sin respuesta. Si la consulta falla, no se reintenta.
- **Por qué:** una autorización puede tener como máximo una reserva.
- **Consecuencias y trade-offs:** hay más llamadas y, en el peor caso, la petición tarda cerca de 8 segundos. Queda un caso límite: si una llamada se retrasa en la red y llega después de la consulta, la Agenda podría crear dos reservas. Evitarlo del todo exige que la Agenda rechace referencias repetidas.
- **Dónde se ve:** `ReservaSegura` y `ReservaApiTest`.

### D-23 Reintento con código propio
- **Tema:** diseño
- **Contexto:** solo hay un reintento, con una consulta en medio.
- **Alternativas consideradas:**
  - Resilience4j: ofrece más funciones, pero agrega una dependencia y su configuración.
  - Spring Retry: reintenta con una anotación, pero la consulta entre intentos quedaría escondida en su configuración.
- **Decisión:** un ciclo de dos intentos.
- **Por qué:** el flujo completo se lee en una sola clase.
- **Consecuencias y trade-offs:** no hay cortacircuitos si la Agenda falla durante mucho tiempo.
- **Dónde se ve:** `ReservaSegura`.

### D-24 Agenda simulada sobre HTTP
- **Tema:** pruebas
- **Contexto:** la Agenda es de un tercero y debe simularse con una clase del proyecto.
- **Alternativas consideradas:**
  - Una clase en memoria: es más corta, pero no prueba la comunicación ni los tiempos de espera.
  - WireMock: simula HTTP con poco código, pero agrega una dependencia y el enunciado pide una clase del proyecto.
- **Decisión:** una clase que atiende peticiones HTTP reales.
- **Por qué:** permite comprobar el contrato y los tiempos de espera con el mismo cliente que usa el servicio.
- **Consecuencias y trade-offs:** es más código y ocupa un puerto; el simulador refleja mi lectura del contrato, no a la Agenda real.
- **Dónde se ve:** `AgendaSimulada` y `ContratoAgendaTest`.

### D-25 No resolver las PENDIENTE automáticamente
- **Tema:** operación
- **Contexto:** si la Agenda no responde, la autorización queda PENDIENTE y retiene cupo.
- **Alternativas consideradas:**
  - Tarea periódica: las corrige sola, pero debe evitar duplicar reservas de solicitudes en curso.
  - Resolverla al repetir la clave: requiere poco código, pero depende de que el cliente insista.
- **Decisión:** dejarlo fuera del alcance.
- **Por qué:** el enunciado termina el flujo en PENDIENTE, y automatizarlo con prisa arriesga la regla de una sola reserva.
- **Consecuencias y trade-offs:** soporte debe revisarlas a mano.
- **Dónde se ve:** `ReservaSegura` devuelve `SinRespuesta`.

### D-26 Índice por afiliado, fecha e id
- **Tema:** rendimiento
- **Contexto:** el historial busca por afiliado y ordena por fecha entre 5,4 millones de autorizaciones.
- **Alternativas consideradas:**
  - Índice solo por afiliado: ocupa menos, pero obliga a ordenar en cada consulta.
  - Índice por afiliado y fecha, sin id: casi igual de bueno, pero la base debe ordenar las fechas repetidas.
- **Decisión:** un índice con las mismas columnas y el mismo orden de la consulta.
- **Por qué:** la base lee solo las filas de la página. En la consulta de prueba, el tiempo bajó de 1.060 ms sin índice a 0,5 ms.
- **Consecuencias y trade-offs:** ocupa 235 MB con ese volumen y cada inserción debe actualizarlo.
- **Dónde se ve:** `V4__agregar_indice_historial.sql`.

### D-27 k6 para la prueba de carga
- **Tema:** pruebas
- **Contexto:** hay que medir el endpoint más exigido y demostrar que responde en menos de 300 ms.
- **Alternativas consideradas:**
  - Script propio: no necesita herramientas, pero habría que calcular y validar los percentiles a mano.
  - JMeter: es muy completo, pero su configuración en XML es difícil de leer y revisar en el repositorio.
- **Decisión:** k6 en Docker, con las metas dentro del script.
- **Por qué:** mantiene una carga constante, calcula percentiles y falla si no se cumple la meta.
- **Consecuencias y trade-offs:** la primera vez descarga una imagen.
- **Dónde se ve:** `carga/historial.js`.

### D-28 Datos de carga con un afiliado muy grande
- **Tema:** pruebas
- **Contexto:** el servicio empieza con todas las autorizaciones del Validador.
- **Alternativas consideradas:**
  - Repartirlas por igual: es más simple, pero oculta el caso de un afiliado con mucho historial.
  - Usar solo unos miles de filas: es inmediato, pero no mostraría un problema de volumen como el del incidente.
- **Decisión:** 5,4 millones de filas, con 5.000 de un solo afiliado, en una base aparte.
- **Por qué:** mide el volumen real y también un caso extremo.
- **Consecuencias y trade-offs:** la generación tarda unos 4 minutos y ocupa más de 1 GB.
- **Dónde se ve:** `carga/generar_autorizaciones.sql`.

### D-29 Medir con 50 peticiones por segundo
- **Tema:** rendimiento
- **Contexto:** el Validador atendía 18 peticiones por segundo en un día normal.
- **Alternativas consideradas:**
  - 18 por segundo: representa la carga actual, pero no muestra si hay margen.
  - Aumentar la carga hasta que falle: encuentra el límite, pero toma más tiempo y en un portátil el resultado dice poco de producción.
- **Decisión:** 50 por segundo, con un p95 menor a 300 ms.
- **Por qué:** es casi el triple de la carga conocida.
- **Consecuencias y trade-offs:** se mide después de un calentamiento de 40 segundos: recién iniciado, el servicio responde más lento y no cumple la meta.
- **Dónde se ve:** `carga/historial.js` y el README.

### D-30 Java 21 con Spring Boot 4.2
- **Tema:** stack
- **Contexto:** el enunciado exige Java con Spring Boot, pero no indica versiones.
- **Alternativas consideradas:**
  - Java 25: es la versión LTS más reciente, pero es menos probable que quien evalúa la tenga instalada.
  - Java 17: está muy extendida, pero no incluye los hilos virtuales ni la comparación de patrones en `switch` que usa el proyecto.
- **Decisión:** Java 21 y la versión actual de Spring Boot.
- **Por qué:** es una versión LTS, y las dos funciones que uso simplifican el simulador y el resultado de la reserva.
- **Consecuencias y trade-offs:** habrá que pasar a Java 25 más adelante para extender el soporte.
- **Dónde se ve:** `pom.xml`, `AgendaSimulada` y `RegistroAutorizaciones`.

### D-31 Git flow con commits convencionales
- **Tema:** proceso
- **Contexto:** la historia de commits se revisa y debe mostrar el avance paso a paso.
- **Alternativas consideradas:**
  - Trabajar solo en `main`: es más rápido, pero mezcla avances sin terminar con la versión entregada.
  - GitHub flow: usa menos ramas, pero no separa la integración de la publicación.
- **Decisión:** `main`, `develop`, una rama `feature/*` por tema y una rama `release/*`, con mensajes `tipo: descripción`.
- **Por qué:** cada parte se puede revisar por separado y `main` solo recibe una versión comprobada.
- **Consecuencias y trade-offs:** hay más ramas y uniones de las que necesita una sola persona.
- **Dónde se ve:** la historia del repositorio.

### D-32 Errores con formato Problem Details
- **Tema:** diseño
- **Contexto:** el contrato define las respuestas correctas, pero no la forma de los errores.
- **Alternativas consideradas:**
  - Formato propio: se adapta a gusto, pero cada cliente tendría que aprenderlo.
  - Respuesta por defecto de Spring Boot: no requiere código, pero no indica qué campo falló.
- **Decisión:** el estándar RFC 9457, con la lista de campos no válidos.
- **Por qué:** Spring lo incluye y permite explicar el error sin devolver el valor recibido, que podría ser el diagnóstico.
- **Consecuencias y trade-offs:** los 401 y 403 los responde Spring Security y no usan este formato.
- **Dónde se ve:** `ManejadorErrores`.

## Pruebas

### Qué probé
| Qué | Cómo |
|---|---|
| Reglas de cobertura, anualidad y cifrado | Pruebas unitarias, con los días límite y una póliza del 29 de febrero |
| Endpoints, errores y permisos por perfil | Pruebas de integración con PostgreSQL real |
| El diagnóstico no llega a los registros ni queda legible en la base | Prueba de integración que revisa la salida y la tabla |
| Último cupo con 8 solicitudes simultáneas | Prueba de concurrencia; comprobé que falla si se quita el bloqueo |
| Una sola reserva ante respuestas lentas, 503 y claves repetidas | Pruebas de integración con la Agenda simulada |
| Lo que se envía a la Agenda y el manejo de 201, 422 y 503 | Prueba de contrato |
| Historial con 5,4 millones de filas | Prueba de carga con k6 y revisión del plan de la consulta |

### Qué no probé y por qué
- **La Agenda real:** no está disponible; el simulador refleja el contrato del enunciado.
- **La corrección en Oracle:** no tengo una base Oracle con esos datos. `INCIDENTE.md` explica cómo comprobarla.
- **La creación de autorizaciones bajo carga:** prioricé el historial, que es el endpoint más exigido.
- **Una detención del servicio durante la reserva:** la autorización quedaría PENDIENTE, un caso descrito en `RIESGOS.md`.

## Uso de IA

Durante las dos horas de la prueba usé Claude como herramienta de apoyo. Yo definí la forma de trabajo, tomé las decisiones y autoricé los commits.

### Qué hice yo
- Definí la metodología: git flow, commits convencionales, pequeños, y mi autorización antes de guardar cada avance.
- Elegí entre las alternativas de arquitectura, datos, seguridad, integración y pruebas.
- Pedí una revisión completa antes de publicar e indiqué qué corregir.

### Para qué usé Claude
- Escribir el código, las pruebas y los documentos según esas decisiones.
- Organizar las ramas y los commits con las reglas que definí.
- Ejecutar las pruebas y las mediciones.

### Qué incorporé y cómo se validó
Incorporé el código, las pruebas y los documentos generados, después de estas comprobaciones:
- 68 pruebas automatizadas y una ejecución desde un clon limpio.
- Peticiones al servicio en ejecución.
- `EXPLAIN` y una prueba de carga con 5,4 millones de filas.
- Los pasos de la guía de extensión, ejecutados en una copia.

La corrección de Oracle no se ejecutó, porque no tengo una base con esos datos.

### Qué corregí, adapté o descarté
| Propuesta de Claude o resultado | Qué pasó |
|---|---|
| Base de datos H2 | La descarté y elegí PostgreSQL con Docker (D-02) |
| No cifrar el diagnóstico | La descarté y pedí cifrarlo (D-18) |
| Primera prueba de carga | No cumplió la meta porque Java recién iniciaba; se agregó un calentamiento y se documentó |
| Error 500 con una página muy grande | Apareció en la revisión final y pedí corregirlo |
| Decisiones con una sola alternativa | Pedí completarlas en la revisión final |

No usé datos reales. Las credenciales locales se generaron al azar y no están en el repositorio.

## Lo que dejé fuera y por qué
- **Resolver las PENDIENTE automáticamente:** ver D-25.
- **Rotar la clave de cifrado:** exige guardar la versión de la clave con cada dato; no alcanzaba el tiempo.
- **Migrar los datos del Validador:** el enunciado no la pide. Habría que cifrar los diagnósticos al cargarlos.

## Si tuviera más tiempo
- Una tarea que consulte por referencia las PENDIENTE con varios minutos de antigüedad: si la reserva existe, las confirma; si no, las deja para revisión.
- Un cortacircuitos para no esperar a la Agenda cuando esté caída.
- Tokens con vencimiento emitidos por un proveedor de identidad.
