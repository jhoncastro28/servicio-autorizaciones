package com.amparosalud.autorizaciones;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import com.amparosalud.autorizaciones.dominio.Autorizacion;
import com.amparosalud.autorizaciones.dominio.Diagnostico;
import com.amparosalud.autorizaciones.dominio.EstadoAutorizacion;
import com.amparosalud.autorizaciones.dominio.MotivoRechazo;
import com.amparosalud.autorizaciones.dominio.reglas.EvaluadorCobertura;
import com.amparosalud.autorizaciones.dominio.reglas.SolicitudCobertura;
import com.amparosalud.autorizaciones.infraestructura.AfiliadoRepository;
import com.amparosalud.autorizaciones.infraestructura.AutorizacionRepository;
import com.amparosalud.autorizaciones.infraestructura.ServicioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Import(EntornoPrueba.class)
@Transactional
class CoberturaConDatosEjemploTest {

	@Autowired
	EvaluadorCobertura evaluador;

	@Autowired
	AfiliadoRepository afiliados;

	@Autowired
	ServicioRepository servicios;

	@Autowired
	AutorizacionRepository autorizaciones;

	@ParameterizedTest(name = "{0} {1} {2} -> {3}")
	@CsvSource({
			"AF-13, CON-ESP, 2026-12-30, POLIZA_NO_ACTIVA",
			"AF-12, CON-ESP, 2026-12-24, CARENCIA",
			"AF-12, CON-ESP, 2026-12-25,",
			"AF-15, TER-RES, 2026-12-30, CUPO_AGOTADO",
			"AF-15, TER-RES, 2027-09-18,",
			"AF-11, ECO-ABD, 2026-04-11, CUPO_AGOTADO",
			"AF-11, ECO-ABD, 2026-12-30,",
			"AF-14, CIR-CAT, 2026-12-30," })
	void aplicaLasReglasEnOrden(String afiliado, String servicio, LocalDate fecha, MotivoRechazo esperado) {
		assertThat(evaluar(afiliado, servicio, fecha)).isEqualTo(esperado);
	}

	@Test
	void unaAutorizacionPendienteConsumeCupo() {
		LocalDate fecha = LocalDate.of(2026, 12, 30);
		autorizaciones.save(new Autorizacion(null, "AF-14", "CIR-CAT", fecha, new Diagnostico("H25.1"), EstadoAutorizacion.PENDIENTE, null));

		assertThat(evaluar("AF-14", "CIR-CAT", fecha)).isEqualTo(MotivoRechazo.CUPO_AGOTADO);
	}

	private MotivoRechazo evaluar(String afiliado, String servicio, LocalDate fecha) {
		return evaluador.evaluar(new SolicitudCobertura(afiliados.findById(afiliado).orElseThrow(),
				servicios.findById(servicio).orElseThrow(), fecha)).orElse(null);
	}

}
