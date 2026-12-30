# Guía para extender el servicio

En `src/main/java/com/amparosalud/autorizaciones`: `api` (endpoints y errores HTTP), `aplicacion` (pasos y transacciones), `dominio` (entidades y reglas) e `infraestructura` (base de datos, seguridad y Agenda).

## Agregar un endpoint

Ejemplo: `GET /v1/servicios/{codigo}`. El IDE completa los `import`.

1. **Respuesta**, en `api/DetalleServicio.java`. No devuelvas la entidad: podría exponer un campo sensible.

   ```java
   public record DetalleServicio(String codigo, String nombre, int cupoAnual) { }
   ```

2. **Consulta**, en `aplicacion/ConsultaServicios.java`. `ManejadorErrores` convierte `NoEncontradoException` en un 404.

   ```java
   @Service
   public class ConsultaServicios {
     private final ServicioRepository servicios;
     public ConsultaServicios(ServicioRepository servicios) { this.servicios = servicios; }

     @Transactional(readOnly = true)
     public Servicio porCodigo(String codigo) {
       return servicios.findById(codigo).orElseThrow(() -> new NoEncontradoException("El servicio no existe"));
     }
   }
   ```

3. **Endpoint**, en `api/ServicioController.java`:

   ```java
   @RestController
   public class ServicioController {
     private final ConsultaServicios consulta;
     public ServicioController(ConsultaServicios consulta) { this.consulta = consulta; }

     @GetMapping("/v1/servicios/{codigo}")
     DetalleServicio detalle(@PathVariable String codigo) {
       Servicio s = consulta.porCodigo(codigo);
       return new DetalleServicio(s.getCodigo(), s.getNombre(), s.getCupoAnual());
     }
   }
   ```

4. **Permisos**, en `ConfiguracionSeguridad`. Los `GET` bajo `/v1` ya están abiertos a CLINICA y ASESOR; las demás rutas responden 403 hasta que agregues su regla.
5. **Prueba**: copia la estructura de `AutorizacionApiTest` y cubre el caso correcto, el 404 y el 401 sin token. Ejecuta `./mvnw test`.

## Agregar una regla de cobertura

1. Crea en `dominio/reglas` una clase con `@Component` y `@Order` que implemente `ReglaCobertura`. Se usan 10, 20 y 30, y gana la primera que rechace. `ReglaCarencia` es un buen modelo.
2. Si el motivo es nuevo, agrégalo a `MotivoRechazo` y crea `db/migration/V5__agregar_motivo.sql` con la lista completa de motivos:

   ```sql
   ALTER TABLE autorizacion DROP CONSTRAINT autorizacion_motivo_check;
   ALTER TABLE autorizacion ADD CONSTRAINT autorizacion_motivo_check CHECK (motivo IN
     ('POLIZA_NO_ACTIVA', 'CARENCIA', 'CUPO_AGOTADO', 'SIN_DISPONIBILIDAD', 'MOTIVO_NUEVO'));
   ```

3. Agrega su prueba, como `ReglaCarenciaTest`.

## Antes de terminar

- No edites una migración ya aplicada: crea la siguiente (`V5__descripcion.sql`).
- Revisa con `EXPLAIN` toda consulta nueva sobre `autorizacion`: tiene millones de filas.
- No escribas el diagnóstico ni el documento en los registros.
- No llames a otro sistema dentro de un método `@Transactional`.
