package com.amparosalud.autorizaciones.dominio.reglas;

import static org.assertj.core.api.Assertions.assertThat;

import com.amparosalud.autorizaciones.dominio.EstadoPoliza;
import com.amparosalud.autorizaciones.dominio.MotivoRechazo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ReglaCarenciaTest {

	private final ReglaCarencia regla = new ReglaCarencia();

	@ParameterizedTest
	@ValueSource(strings = { "2026-11-24", "2026-11-25", "2026-12-24" })
	void rechazaAntesDeCumplirLosDias(String fechaServicio) {
		assertThat(regla.evaluar(Solicitudes.con(EstadoPoliza.ACTIVA, "2026-11-25", 30, 6, fechaServicio)))
			.contains(MotivoRechazo.CARENCIA);
	}

	@Test
	void aceptaDesdeElDiaEnQueSeCumplen() {
		assertThat(regla.evaluar(Solicitudes.con(EstadoPoliza.ACTIVA, "2026-11-25", 30, 6, "2026-12-25"))).isEmpty();
	}

}
