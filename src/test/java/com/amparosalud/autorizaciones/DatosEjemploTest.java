package com.amparosalud.autorizaciones;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import com.amparosalud.autorizaciones.dominio.Autorizacion;
import com.amparosalud.autorizaciones.dominio.Diagnostico;
import com.amparosalud.autorizaciones.dominio.EstadoAutorizacion;
import com.amparosalud.autorizaciones.dominio.MotivoRechazo;
import com.amparosalud.autorizaciones.infraestructura.AfiliadoRepository;
import com.amparosalud.autorizaciones.infraestructura.AutorizacionRepository;
import com.amparosalud.autorizaciones.infraestructura.ServicioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Import(EntornoPrueba.class)
@Transactional
class DatosEjemploTest {

	@Autowired
	AfiliadoRepository afiliados;

	@Autowired
	ServicioRepository servicios;

	@Autowired
	AutorizacionRepository autorizaciones;

	@Test
	void cargaLosDatosDeEjemploAlIniciar() {
		assertThat(afiliados.count()).isEqualTo(5);
		assertThat(servicios.count()).isEqualTo(4);
		assertThat(autorizaciones.findById(11L)).get()
			.extracting(Autorizacion::getEstado, Autorizacion::getMotivo)
			.containsExactly(EstadoAutorizacion.RECHAZADA, MotivoRechazo.CARENCIA);
	}

	@Test
	void lasAutorizacionesNuevasContinuanLaNumeracion() {
		Autorizacion nueva = autorizaciones.saveAndFlush(new Autorizacion(null, "AF-14", "CON-ESP",
				LocalDate.of(2026, 12, 30), new Diagnostico("I10"), EstadoAutorizacion.CONFIRMADA, null));

		assertThat(nueva.getId()).isGreaterThan(11L);
	}

}
