# Guía para extender el servicio

## Dónde va cada cosa

Todo está en `src/main/java/com/amparosalud/autorizaciones`:

| Paquete | Contenido |
|---|---|
| `api` | Endpoints, datos de entrada y salida, y errores HTTP |
| `aplicacion` | Pasos de cada operación y transacciones |
| `dominio` | Entidades y reglas de cobertura |
| `infraestructura` | Base de datos, seguridad y Agenda |

## Agregar un endpoint

Ejemplo: `GET /v1/servicios/{codigo}`, que devuelve el nombre y el cupo de un servicio.

1. **Respuesta.** Crea `api/DetalleServicio.java`. No devuelvas la entidad: si mañana tiene un campo sensible, saldría en la respuesta.

   ```java
   public record DetalleServicio(String codigo, String nombre, int cupoAnual) {
   }
   ```

2. **Consulta.** Crea `aplicacion/ConsultaServicios.java`:

   ```java
   @Service
   @Transactional(readOnly = true)
   public class ConsultaServicios {

   	private final ServicioRepository servicios;

   	public ConsultaServicios(ServicioRepository servicios) {
   		this.servicios = servicios;
   	}

   	public Servicio porCodigo(String codigo) {
   		return servicios.findById(codigo)
   			.orElseThrow(() -> new NoEncontradoException("El servicio no existe"));
   	}

   }
   ```

   `ManejadorErrores` ya convierte `NoEncontradoException` en un 404.

3. **Endpoint.** Crea `api/ServicioController.java`:

   ```java
   @RestController
   public class ServicioController {

   	private final ConsultaServicios consulta;

   	public ServicioController(ConsultaServicios consulta) {
   		this.consulta = consulta;
   	}

   	@GetMapping("/v1/servicios/{codigo}")
   	DetalleServicio detalle(@PathVariable String codigo) {
   		Servicio servicio = consulta.porCodigo(codigo);
   		return new DetalleServicio(servicio.getCodigo(), servicio.getNombre(), servicio.getCupoAnual());
   	}

   }
   ```

4. **Permisos.** Revisa `ConfiguracionSeguridad`. Los `GET` bajo `/v1` ya están abiertos a CLINICA y ASESOR; cualquier otra ruta responde 403 hasta que agregues su regla.
5. **Prueba.** Copia la estructura de `AutorizacionApiTest` y cubre el caso correcto, el 404 y la petición sin token (401). Ejecuta `./mvnw test`.

## Agregar una regla de cobertura

1. Crea en `dominio/reglas` una clase que implemente `ReglaCobertura`, con `@Component` y `@Order`. Las actuales usan 10, 20 y 30; se aplica la primera que rechace.
2. Si necesita un motivo nuevo, agrégalo a `MotivoRechazo` y crea una migración que actualice la restricción `autorizacion_motivo_check`.
3. Agrega su prueba unitaria. `ReglaCarenciaTest` es un buen ejemplo.

## Antes de terminar

- No edites una migración ya aplicada: crea la siguiente, `V5__descripcion.sql`.
- Si agregas una consulta sobre `autorizacion`, revisa su plan con `EXPLAIN`: la tabla tiene millones de filas.
- No escribas el diagnóstico ni el documento en los registros.
- No llames a otro sistema dentro de un método `@Transactional`.
