INSERT INTO afiliado (id, documento, inicio_poliza, estado_poliza) VALUES
    ('AF-11', '1015437892', '2025-04-12', 'ACTIVA'),
    ('AF-12', '52914607',   '2026-11-25', 'ACTIVA'),
    ('AF-13', '80123945',   '2024-06-20', 'SUSPENDIDA'),
    ('AF-14', '1020785316', '2026-02-02', 'ACTIVA'),
    ('AF-15', '39784152',   '2023-09-18', 'ACTIVA')
ON CONFLICT DO NOTHING;

INSERT INTO servicio (codigo, nombre, carencia_dias, cupo_anual) VALUES
    ('CON-ESP', 'Consulta con especialista',       30,  6),
    ('ECO-ABD', 'Ecografía abdominal',             60,  2),
    ('TER-RES', 'Paquete de terapia respiratoria', 30,  3),
    ('CIR-CAT', 'Cirugía de cataratas',            180, 1)
ON CONFLICT DO NOTHING;

INSERT INTO autorizacion (id, id_afiliado, codigo_servicio, fecha_servicio, diagnostico, estado, motivo) VALUES
    (1,  'AF-11', 'ECO-ABD', '2026-01-27', 'K80.2', 'CONFIRMADA', NULL),
    (2,  'AF-11', 'ECO-ABD', '2026-03-05', 'K80.2', 'CONFIRMADA', NULL),
    (3,  'AF-11', 'ECO-ABD', '2026-06-17', 'K76.0', 'CONFIRMADA', NULL),
    (4,  'AF-15', 'TER-RES', '2026-10-06', 'J44.9', 'CONFIRMADA', NULL),
    (5,  'AF-15', 'TER-RES', '2026-10-29', 'J44.9', 'CONFIRMADA', NULL),
    (6,  'AF-15', 'TER-RES', '2026-12-03', 'J44.9', 'CONFIRMADA', NULL),
    (7,  'AF-14', 'CIR-CAT', '2026-09-10', 'H25.1', 'ANULADA',    NULL),
    (8,  'AF-11', 'CON-ESP', '2026-08-21', 'F32.0', 'CONFIRMADA', NULL),
    (9,  'AF-13', 'CON-ESP', '2025-10-08', 'I10',   'CONFIRMADA', NULL),
    (10, 'AF-14', 'TER-RES', '2026-07-14', 'J45.0', 'CONFIRMADA', NULL),
    (11, 'AF-12', 'CON-ESP', '2026-12-04', 'L20.9', 'RECHAZADA',  'CARENCIA')
ON CONFLICT DO NOTHING;

-- Los ids anteriores son explícitos: la secuencia debe continuar después del mayor
SELECT setval(pg_get_serial_sequence('autorizacion', 'id'), (SELECT MAX(id) FROM autorizacion));
