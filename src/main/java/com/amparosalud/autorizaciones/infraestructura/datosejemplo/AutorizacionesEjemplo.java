package com.amparosalud.autorizaciones.infraestructura.datosejemplo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import com.amparosalud.autorizaciones.dominio.Diagnostico;
import com.amparosalud.autorizaciones.infraestructura.seguridad.CifradorDiagnostico;
import org.flywaydb.core.api.MigrationVersion;
import org.flywaydb.core.api.migration.Context;
import org.flywaydb.core.api.migration.JavaMigration;

/** Está en Java, y no en SQL, porque el diagnóstico se cifra en la aplicación. */
class AutorizacionesEjemplo implements JavaMigration {

	private record Fila(long id, String afiliado, String servicio, String fecha, String diagnostico, String estado,
			String motivo) {
	}

	private static final List<Fila> FILAS = List.of(
			new Fila(1, "AF-11", "ECO-ABD", "2026-01-27", "K80.2", "CONFIRMADA", null),
			new Fila(2, "AF-11", "ECO-ABD", "2026-03-05", "K80.2", "CONFIRMADA", null),
			new Fila(3, "AF-11", "ECO-ABD", "2026-06-17", "K76.0", "CONFIRMADA", null),
			new Fila(4, "AF-15", "TER-RES", "2026-10-06", "J44.9", "CONFIRMADA", null),
			new Fila(5, "AF-15", "TER-RES", "2026-10-29", "J44.9", "CONFIRMADA", null),
			new Fila(6, "AF-15", "TER-RES", "2026-12-03", "J44.9", "CONFIRMADA", null),
			new Fila(7, "AF-14", "CIR-CAT", "2026-09-10", "H25.1", "ANULADA", null),
			new Fila(8, "AF-11", "CON-ESP", "2026-08-21", "F32.0", "CONFIRMADA", null),
			new Fila(9, "AF-13", "CON-ESP", "2025-10-08", "I10", "CONFIRMADA", null),
			new Fila(10, "AF-14", "TER-RES", "2026-07-14", "J45.0", "CONFIRMADA", null),
			new Fila(11, "AF-12", "CON-ESP", "2026-12-04", "L20.9", "RECHAZADA", "CARENCIA"));

	private final CifradorDiagnostico cifrador;

	AutorizacionesEjemplo(CifradorDiagnostico cifrador) {
		this.cifrador = cifrador;
	}

	@Override
	public MigrationVersion getVersion() {
		return null;
	}

	// Flyway ordena por descripción: debe quedar después de "datos ejemplo", que crea los afiliados
	@Override
	public String getDescription() {
		return "datos ejemplo autorizaciones";
	}

	@Override
	public Integer getChecksum() {
		return 1;
	}

	@Override
	public boolean canExecuteInTransaction() {
		return true;
	}

	@Override
	public void migrate(Context contexto) throws SQLException {
		Connection conexion = contexto.getConnection();
		try (PreparedStatement insertar = conexion.prepareStatement("""
				INSERT INTO autorizacion
				    (id, id_afiliado, codigo_servicio, fecha_servicio, diagnostico, estado, motivo)
				VALUES (?, ?, ?, ?, ?, ?, ?) ON CONFLICT DO NOTHING""")) {
			for (Fila fila : FILAS) {
				insertar.setLong(1, fila.id());
				insertar.setString(2, fila.afiliado());
				insertar.setString(3, fila.servicio());
				insertar.setObject(4, LocalDate.parse(fila.fecha()));
				insertar.setString(5, cifrador.convertToDatabaseColumn(new Diagnostico(fila.diagnostico())));
				insertar.setString(6, fila.estado());
				insertar.setString(7, fila.motivo());
				insertar.addBatch();
			}
			insertar.executeBatch();
		}
		// Los ids anteriores son explícitos: la secuencia debe continuar después del mayor
		try (Statement secuencia = conexion.createStatement()) {
			secuencia.execute("""
					SELECT setval(pg_get_serial_sequence('autorizacion', 'id'),
					    (SELECT MAX(id) FROM autorizacion))""");
		}
	}

}
