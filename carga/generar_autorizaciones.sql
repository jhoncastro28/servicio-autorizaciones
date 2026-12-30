-- Genera 5.400.000 autorizaciones: 5.000 de un solo afiliado y el resto entre 100.000 afiliados.
-- Usa una base exclusiva para la medición, creada antes por el servicio.
\set ON_ERROR_STOP on
BEGIN;

INSERT INTO afiliado (id, documento, inicio_poliza, estado_poliza)
SELECT 'CARGA-' || n, 'CARGA-' || n, DATE '2020-01-01', 'ACTIVA'
FROM generate_series(0, 100000) AS n;

-- Los datos son coherentes por construcción: omitir las llaves foráneas acelera la carga
SET LOCAL session_replication_role = replica;

INSERT INTO autorizacion (id_afiliado, codigo_servicio, fecha_servicio, diagnostico, estado)
SELECT 'CARGA-' || CASE WHEN n <= 5000 THEN 0 ELSE 1 + n % 100000 END,
       (ARRAY['CON-ESP', 'ECO-ABD', 'TER-RES', 'CIR-CAT'])[1 + n % 4],
       DATE '2026-12-30' - (random() * 1800)::int,
       -- Reutiliza un diagnóstico cifrado con la clave actual para que el servicio pueda leerlo
       (SELECT diagnostico FROM autorizacion WHERE id = 1),
       'CONFIRMADA'
FROM generate_series(1, 5400000) AS n;

COMMIT;
VACUUM ANALYZE autorizacion;
