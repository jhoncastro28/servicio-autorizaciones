package com.amparosalud.autorizaciones.dominio.reglas;

import static org.assertj.core.api.Assertions.assertThat;

import com.amparosalud.autorizaciones.dominio.EstadoPoliza;
import com.amparosalud.autorizaciones.dominio.MotivoRechazo;
import org.junit.jupiter.api.Test;

class ReglaCupoAnualTest {

	private final SolicitudCobertura solicitud = Solicitudes.con(EstadoPoliza.ACTIVA, "2025-04-12", 60, 2,
			"2026-12-30");

	@Test
	void aceptaSiQuedaCupo() {
		assertThat(new ReglaCupoAnual((afiliado, servicio, desde, hasta) -> 1).evaluar(solicitud)).isEmpty();
	}

	@Test
	void rechazaSiElCupoYaSeUso() {
		assertThat(new ReglaCupoAnual((afiliado, servicio, desde, hasta) -> 2).evaluar(solicitud))
			.contains(MotivoRechazo.CUPO_AGOTADO);
	}

}
