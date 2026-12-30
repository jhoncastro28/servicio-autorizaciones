# Registro de decisiones — DS-BE-20261228-f2nn
Inicio: 2026-12-30 16:51 · Fin de la Parte 1: pendiente · Fin: pendiente

## Supuestos
| # | Supuesto | Por qué lo asumí | Qué cambiaría si es falso |
|---|---|---|---|
| S-01 | La autorización 11 se rechazó por CARENCIA. | Los datos no traen el motivo; la póliza llevaba 9 días y el servicio exige 30. | Se corrige el motivo de esa fila en los datos de ejemplo. |
| S-02 | Un servicio anterior al inicio de la póliza se rechaza por CARENCIA. | No han transcurrido los días exigidos y los rechazos deben guardarse. | Se agrega una regla con su propio motivo. |
| S-03 | El servicio queda cubierto el mismo día en que se cumple la carencia. | El glosario habla de días que deben haber transcurrido. | Cambia la comparación en `ReglaCarencia`. |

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
- **Consecuencias y trade-offs:** hay que configurar `spring.flyway.locations` en producción.
- **Dónde se ve:** `db/datos-ejemplo` y `application.properties`.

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

## Lo que dejé fuera y por qué

## Si tuviera más tiempo
