# Incidente del Validador: 30 de noviembre de 2026

Los números entre paréntesis son las líneas del registro de soporte.

## Resumen

La consulta del historial compara un documento guardado como texto con un parámetro numérico. Por eso Oracle convierte la columna en cada fila, no puede usar el índice y lee la tabla completa. El defecto ya existía; se hizo visible cuando el convenio CONV-0562 multiplicó la tabla por 30.

La versión 3.8.0 y el tamaño del pool no lo causaron. El registro termina sin una corrección: el servicio mejoró a mediodía porque bajó la carga.

## Qué ocurrió

| Momento | Hecho |
|---|---|
| 29 nov, 18:00 a 19:42 | Se carga el convenio: la tabla pasa de 180.000 a 5.400.000 filas (01, 02) |
| 29 nov, 20:10 | Se despliega la versión 3.8.0 (04) |
| 30 nov, 06:00 | Con solo 2 peticiones por segundo, el p95 ya es de 2.110 ms (06) |
| 30 nov, 07:14 | Las 30 conexiones están ocupadas y 12 peticiones esperan (09) |
| 30 nov, 07:15 | El historial empieza a fallar por falta de conexiones (11, 12) |
| 30 nov, 07:18 | También falla `POST /autorizar`, que usa el mismo pool (14) |
| 30 nov, 08:05 a 09:20 | Se reinicia, se amplía el pool a 60 y se vuelve a la 3.7.4, sin mejora (33 a 38) |
| 30 nov, 12:10 | Con 3 peticiones por segundo, el p95 sigue en 2.200 ms (39) |

## Qué hace la función y qué cambió

`f_listar_autorizaciones` recibe un documento y devuelve sus autorizaciones, de la fecha más reciente a la más antigua (29 a 32). El parámetro es `NUMBER` (29), pero la columna es `VARCHAR2` (25).

La función no cambió: el paquete se compiló por última vez el 16 de abril (28). Tampoco cambió el plan, que ya leía la tabla completa (21, 23). Cambió el volumen:

| Medida | 23 nov | 30 nov | Cambio | Líneas |
|---|---|---|---|---|
| Bloques leídos por consulta | 4.230 | 126.900 | × 30 | 20, 22 |
| Tiempo promedio | 62 ms | 3.900 ms | × 63 | 20, 22 |
| Filas devueltas | 12 | 12 | igual | 20, 22 |

Los bloques crecieron en la misma proporción que la tabla: 5.400.000 / 180.000 = 30. El tiempo creció más porque, además, las consultas competían entre sí por la base de datos, con la CPU al 97 % (10).

## ¿Fue la versión 3.8.0?

No.

- Solo cambió textos y el pie de página (04), y el paquete PL/SQL no se recompiló (28).
- Con la 3.7.4 de vuelta, el p95 siguió en 17.100 ms (37, 38).

El ticket la señaló porque se desplegó la misma noche que la carga (16). Fue una coincidencia.

## ¿Fue el tamaño del pool?

No. El pool lleno fue una consecuencia: con 14 peticiones por segundo y 3,9 segundos por consulta se necesitan unas 55 conexiones, y había 30 (05, 10, 20).

Ampliarlo a 60 empeoró el servicio. El p95 pasó de 9.900 a 17.400 ms, porque llegaron más consultas a una base que ya estaba al límite (34 a 36).

## Otras causas descartadas

| Hipótesis | Evidencia en contra |
|---|---|
| Más tráfico | El 23 de noviembre hubo 18 peticiones por segundo con un p95 de 95 ms (24) |
| Memoria o recolector de Java | Pausa de 38 ms y memoria al 41 % (13) |
| Red | 0,6 ms y sin pérdida (15) |
| Bloqueos entre sesiones | Ninguno (18) |
| Estadísticas desactualizadas | Se actualizaron después de la carga (03) |
| Índice dañado u oculto | `IX_AUT_DOCUMENTO` está válido y visible (27) |

## Causa raíz

Al comparar `documento = p_documento`, Oracle convierte el texto a número y aplica `TO_NUMBER(DOCUMENTO) = :B1` (26). El índice guarda `DOCUMENTO`, no `TO_NUMBER(DOCUMENTO)` (27), así que no sirve para esa búsqueda. Cada consulta lee toda la tabla para devolver 12 filas (20, 21), y las sesiones pasan el tiempo esperando esas lecturas (17).

La carga del convenio fue el detonante, no la causa.

## Corrección

En la especificación y en el cuerpo de `PKG_COBERTURAS`, el parámetro toma el tipo de la columna:

```sql
FUNCTION f_listar_autorizaciones(
  p_documento IN autorizacion.documento%TYPE
) RETURN SYS_REFCURSOR
IS
  c SYS_REFCURSOR;
BEGIN
  OPEN c FOR
    SELECT id, servicio, fecha_servicio, estado
    FROM autorizacion
    WHERE documento = p_documento
    ORDER BY fecha_servicio DESC;
  RETURN c;
END f_listar_autorizaciones;
```

La aplicación Java debe enviar el documento como texto, con `setString`. Con `%TYPE`, el parámetro seguirá a la columna si su tipo cambia.

No uso `TO_CHAR(p_documento)` dentro de la función: el índice serviría, pero un documento con ceros a la izquierda ya los habría perdido al llegar como número.

Como mejora adicional, este índice evita el ordenamiento:

```sql
CREATE INDEX ix_aut_documento_fecha ON autorizacion (documento, fecha_servicio DESC) ONLINE;
```

`ONLINE` permite crear el índice sin bloquear las escrituras, pero solo existe en Oracle Enterprise Edition, y el registro no indica qué edición usa el Validador. En Standard Edition lo crearía sin `ONLINE`, en una ventana de mantenimiento.

### Cómo comprobaría que quedó bien

En un ambiente de pruebas con 5.400.000 filas:

1. **Mismo resultado:** comparar la salida de ambas versiones para una muestra de documentos. Incluir documentos con ceros a la izquierda, donde la versión anterior podía mezclar afiliados.
2. **Plan:** con `DBMS_XPLAN.DISPLAY_CURSOR`, debe aparecer `INDEX RANGE SCAN` en lugar de `TABLE ACCESS FULL`, y el filtro no debe incluir `TO_NUMBER`.
3. **Trabajo:** los bloques leídos deben bajar de 126.900 a unas decenas.
4. **Carga:** con 18 peticiones por segundo, el p95 debe volver a cerca de 95 ms y el pool no debe llenarse (24).
5. **Después del despliegue:** vigilar p95, conexiones activas y CPU de la base durante una mañana de lunes.

## Cómo lo evita el servicio nuevo

| Problema del Validador | Prevención |
|---|---|
| Tipos distintos entre la columna y el parámetro | El identificador del afiliado es texto en la tabla, en Java y en la consulta |
| El índice no se usaba | `ix_autorizacion_historial` sigue el filtro y el orden de la consulta; el plan se revisó con 5.400.000 filas |
| El resultado no tenía límite | El historial se pagina, con un máximo de 100 filas |
| Nadie midió con el volumen nuevo | `carga/` genera ese volumen y falla si el p95 llega a 300 ms |
| Un proceso lento agotaba las conexiones | La llamada a la Agenda ocurre sin una conexión a la base ocupada |
