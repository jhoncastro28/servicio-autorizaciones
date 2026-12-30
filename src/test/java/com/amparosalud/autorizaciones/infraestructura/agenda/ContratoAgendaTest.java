package com.amparosalud.autorizaciones.infraestructura.agenda;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;

import com.amparosalud.autorizaciones.aplicacion.Agenda.AgendaNoDisponibleException;
import com.amparosalud.autorizaciones.aplicacion.Agenda.SolicitudReserva;
import com.amparosalud.autorizaciones.aplicacion.ResultadoReserva;
import com.amparosalud.autorizaciones.infraestructura.agenda.AgendaSimulada.Respuesta;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.json.JsonAssert;
import org.springframework.test.json.JsonCompareMode;

class ContratoAgendaTest {

	private static final SolicitudReserva SOLICITUD = new SolicitudReserva("AUT-25", "CIR-CAT", "AF-14",
			LocalDate.of(2026, 12, 30));

	private AgendaSimulada agenda;

	private ClienteAgenda cliente;

	@BeforeEach
	void iniciar() throws IOException {
		agenda = new AgendaSimulada(0, false);
		cliente = new ClienteAgenda(new PropiedadesAgenda(agenda.url(), Duration.ofMillis(500), false));
	}

	@AfterEach
	void detener() {
		agenda.close();
	}

	@Test
	void enviaSoloLosCamposDelContrato() {
		cliente.reservar(SOLICITUD);

		assertThat(agenda.cuerposRecibidos()).singleElement()
			.satisfies(cuerpo -> JsonAssert.comparator(JsonCompareMode.STRICT)
				.assertIsMatch("""
						{"referencia":"AUT-25","codigoServicio":"CIR-CAT","idAfiliado":"AF-14","fechaServicio":"2026-12-30"}
						""", cuerpo));
	}

	@Test
	void un201DevuelveElNumeroDeReserva() {
		assertThat(cliente.reservar(SOLICITUD)).isEqualTo(new ResultadoReserva.Reservada("RES-1"));
	}

	@Test
	void un422SignificaSinDisponibilidad() {
		agenda.programar(Respuesta.SIN_DISPONIBILIDAD);

		assertThat(cliente.reservar(SOLICITUD)).isEqualTo(new ResultadoReserva.SinDisponibilidad());
	}

	@Test
	void un503SignificaAgendaNoDisponible() {
		agenda.programar(Respuesta.SATURADA);

		assertThatThrownBy(() -> cliente.reservar(SOLICITUD)).isInstanceOf(AgendaNoDisponibleException.class);
	}

	@Test
	void dejaDeEsperarUnaRespuestaLenta() {
		agenda.programar(Respuesta.LENTA);

		long inicio = System.nanoTime();
		assertThatThrownBy(() -> cliente.reservar(SOLICITUD)).isInstanceOf(AgendaNoDisponibleException.class);
		assertThat(Duration.ofNanos(System.nanoTime() - inicio)).isLessThan(Duration.ofSeconds(3));
	}

	@Test
	void buscaLaReservaPorReferencia() {
		cliente.reservar(SOLICITUD);

		assertThat(cliente.buscarNumeroReserva("AUT-25")).contains("RES-1");
		assertThat(cliente.buscarNumeroReserva("AUT-99")).isEmpty();
	}

}
