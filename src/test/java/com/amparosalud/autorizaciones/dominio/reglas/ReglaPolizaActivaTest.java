package com.amparosalud.autorizaciones.dominio.reglas;

import static org.assertj.core.api.Assertions.assertThat;

import com.amparosalud.autorizaciones.dominio.EstadoPoliza;
import com.amparosalud.autorizaciones.dominio.MotivoRechazo;
import org.junit.jupiter.api.Test;

class ReglaPolizaActivaTest {

	private final ReglaPolizaActiva regla = new ReglaPolizaActiva();

	@Test
	void aceptaUnaPolizaActiva() {
		assertThat(regla.evaluar(Solicitudes.con(EstadoPoliza.ACTIVA, "2024-06-20", 30, 6, "2026-12-30"))).isEmpty();
	}

	@Test
	void rechazaUnaPolizaSuspendida() {
		assertThat(regla.evaluar(Solicitudes.con(EstadoPoliza.SUSPENDIDA, "2024-06-20", 30, 6, "2026-12-30")))
			.contains(MotivoRechazo.POLIZA_NO_ACTIVA);
	}

}
