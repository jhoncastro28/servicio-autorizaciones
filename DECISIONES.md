# Registro de decisiones — DS-BE-20261228-f2nn
Inicio: 2026-12-30 16:51 · Fin de la Parte 1: 2026-12-30 17:26 · Fin: pendiente

## Supuestos
| # | Supuesto | Por qué lo asumí | Qué cambiaría si es falso |
|---|---|---|---|
| S-01 | La autorización 11 se rechazó por CARENCIA. | Los datos no traen el motivo; la póliza llevaba 9 días y el servicio exige 30. | Se corrige el motivo de esa fila en los datos de ejemplo. |
| S-02 | Un servicio anterior al inicio de la póliza se rechaza por CARENCIA. | No han transcurrido los días exigidos y los rechazos deben guardarse. | Se agrega una regla con su propio motivo. |
| S-03 | El servicio queda cubierto el mismo día en que se cumple la carencia. | El glosario habla de días que deben haber transcurrido. | Cambia la comparación en `ReglaCarencia`. |
| S-04 | La primera página del historial es la 0. | El contrato no indica desde dónde se cuenta. | Se resta 1 al recibir `pagina`. |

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
- **Dónde se ve:** `ContenedorPostgres`.

### D-07 Identificador numérico consecutivo
- **Tema:** datos
- **Contexto:** los datos de ejemplo usan ids del 1 al 11 y la tabla tendrá 5,4 millones de filas.
- **Alternativas consideradas:**
  - UUID: no se puede adivinar, pero ocupa el doble y no coincide con los datos de ejemplo.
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
- **Decisión:** patrón Strategy: cada regla implementa `ReglaCobertura`.
- **Por qué:** se agrega una regla sin modificar las demás y cada una se prueba por separado.
- **Consecuencias y trade-offs:** hay más archivos y el orden depende de `@Order`.
- **Dónde se ve:** `dominio/reglas`.

### D-10 Orden de las reglas: póliza, carencia y cupo
- **Tema:** diseño
- **Contexto:** una solicitud puede incumplir varias reglas y la respuesta lleva un solo motivo.
- **Alternativas consideradas:**
  - Cupo primero: consultaría la base de datos aunque la póliza esté suspendida.
- **Decisión:** evaluar de lo general a lo específico y detenerse en el primer rechazo.
- **Por qué:** el cupo, la única regla que consulta la base de datos, se evalúa solo si hace falta.
- **Consecuencias y trade-offs:** el solicitante ve un motivo a la vez.
- **Dónde se ve:** `EvaluadorCobertura` y el `@Order` de cada regla.

### D-11 PENDIENTE consume cupo
- **Tema:** diseño
- **Contexto:** una autorización PENDIENTE puede tener ya una reserva en la Agenda.
- **Alternativas consideradas:**
  - No contarla: libera el cupo, pero se podría exceder si la reserva sí existía.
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
- **Decisión:** 422 al crear y 404 al consultar.
- **Por qué:** al crear, la petición está bien escrita y lo que no es válido es el dato.
- **Consecuencias y trade-offs:** estas solicitudes no se guardan, porque no hay a quién asociarlas.
- **Dónde se ve:** `ManejadorErrores`.

### D-14 Paginación sin total
- **Tema:** rendimiento
- **Contexto:** el historial debe responder en menos de 300 ms con 5,4 millones de autorizaciones.
- **Alternativas consideradas:**
  - Incluir el total: es más completo, pero exige otra consulta para contar.
- **Decisión:** página y tamaño, con un máximo de 100, e indicar si hay más resultados.
- **Por qué:** evita el conteo y limita cuánto puede pedir una sola petición.
- **Consecuencias y trade-offs:** el cliente no sabe cuántas páginas hay en total.
- **Dónde se ve:** `ConsultaAutorizaciones` y `PaginaHistorial`.

### D-15 201 también para las solicitudes rechazadas
- **Tema:** diseño
- **Contexto:** los rechazos también se guardan y tienen id.
- **Alternativas consideradas:**
  - 422 si se rechaza: se nota en el código HTTP, pero parece un error de la petición.
- **Decisión:** responder 201 siempre que se guarde una decisión.
- **Por qué:** el rechazo es un resultado del negocio, no un error.
- **Consecuencias y trade-offs:** el cliente debe leer `estado` para conocer la decisión.
- **Dónde se ve:** `AutorizacionController`.

### D-16 Spring Security para validar los tokens
- **Tema:** seguridad
- **Contexto:** hay dos perfiles, CLINICA y ASESOR, con un token fijo cada uno.
- **Alternativas consideradas:**
  - Filtro propio sin librería: agrega menos dependencias, pero es fácil dejar un endpoint sin proteger.
- **Decisión:** Spring Security con un filtro que convierte el token en un perfil.
- **Por qué:** es una librería probada y toda ruta sin una regla queda bloqueada.
- **Consecuencias y trade-offs:** hay más configuración; los tokens fijos no vencen ni identifican a una persona.
- **Dónde se ve:** `ConfiguracionSeguridad` y `FiltroToken`.

### D-17 Omitir el diagnóstico para ASESOR
- **Tema:** seguridad
- **Contexto:** ASESOR consulta autorizaciones, pero no puede ver el diagnóstico.
- **Alternativas consideradas:**
  - Enmascararlo: mantiene la misma respuesta para todos, pero revela que el dato existe.
- **Decisión:** no incluir el campo en la respuesta.
- **Por qué:** el dato no sale del servicio.
- **Consecuencias y trade-offs:** la forma de la respuesta cambia según el perfil.
- **Dónde se ve:** `DetalleAutorizacion` y `SeguridadApiTest`.

### D-18 Cifrar el diagnóstico en la base de datos
- **Tema:** seguridad
- **Contexto:** el diagnóstico hace parte de la historia clínica.
- **Alternativas consideradas:**
  - No cifrarlo: es más simple, pero lo vería quien acceda a la base o a una copia de seguridad.
- **Decisión:** guardarlo cifrado.
- **Por qué:** quiero protegerlo también fuera de la API.
- **Consecuencias y trade-offs:** no se puede buscar por diagnóstico en SQL y, si se pierde la clave, los datos no se recuperan. La rotación de claves queda pendiente.
- **Dónde se ve:** `CifradorDiagnostico` y `V2__ampliar_diagnostico_cifrado.sql`.

### D-19 Cifrar en la aplicación con AES-GCM
- **Tema:** seguridad
- **Contexto:** hay que elegir dónde se cifra el diagnóstico.
- **Alternativas consideradas:**
  - `pgcrypto`: se resuelve en SQL, pero la clave viaja en las consultas y puede quedar en los registros de la base.
- **Decisión:** AES-GCM con las librerías de Java y la clave en la configuración.
- **Por qué:** la base nunca recibe la clave ni el texto original, y se detecta si alguien altera el dato.
- **Consecuencias y trade-offs:** la aplicación administra la clave; las autorizaciones de ejemplo se cargan con una migración en Java.
- **Dónde se ve:** `CifradorDiagnostico` y `AutorizacionesEjemplo`.

## Lo que dejé fuera y por qué

## Si tuviera más tiempo
