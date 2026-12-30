package com.amparosalud.autorizaciones.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.amparosalud.autorizaciones.EntornoPrueba;
import com.amparosalud.autorizaciones.infraestructura.agenda.AgendaSimulada;
import com.amparosalud.autorizaciones.infraestructura.agenda.AgendaSimulada.Respuesta;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@SpringBootTest
@AutoConfigureMockMvc
@Import(EntornoPrueba.class)
class ReservaApiTest {

	@Autowired
	MockMvcTester mvc;

	@Autowired
	AgendaSimulada agenda;

	@Autowired
	JdbcTemplate jdbc;

	private final String clave = UUID.randomUUID().toString();

	@BeforeEach
	void crearAfiliado() {
		agenda.reiniciar();
		jdbc.update("INSERT INTO afiliado VALUES ('AF-RES', '998', '2020-01-01', 'ACTIVA')");
	}

	@AfterEach
	void borrarAfiliado() {
		jdbc.update("DELETE FROM autorizacion WHERE id_afiliado = 'AF-RES'");
		jdbc.update("DELETE FROM afiliado WHERE id = 'AF-RES'");
	}

	@Test
	void confirmaConUnaSolaReserva() {
		comprobar(solicitar(clave, "CON-ESP"), "CONFIRMADA", null, 1, 1);
	}

	@Test
	void unaRespuestaLentaNoDuplicaLaReserva() {
		agenda.programar(Respuesta.LENTA);

		comprobar(solicitar(clave, "CON-ESP"), "CONFIRMADA", null, 1, 1);
	}

	@Test
	void reintentaUnaVezSiLaAgendaEstaSaturada() {
		agenda.programar(Respuesta.SATURADA);

		comprobar(solicitar(clave, "CON-ESP"), "CONFIRMADA", null, 2, 1);
	}

	@Test
	void quedaPendienteSiElReintentoTambienFalla() {
		agenda.programar(Respuesta.SATURADA, Respuesta.SATURADA);

		comprobar(solicitar(clave, "CON-ESP"), "PENDIENTE", null, 2, 0);
	}

	@Test
	void sinDisponibilidadSeRechazaYNoConsumeCupo() {
		agenda.programar(Respuesta.SIN_DISPONIBILIDAD);

		comprobar(solicitar(clave, "CIR-CAT"), "RECHAZADA", "SIN_DISPONIBILIDAD", 1, 0);
		comprobar(solicitar(UUID.randomUUID().toString(), "CIR-CAT"), "CONFIRMADA", null, 2, 1);
	}

	@Test
	void noLlamaALaAgendaSiUnaReglaRechaza() {
		solicitar(clave, "CIR-CAT");

		comprobar(solicitar(UUID.randomUUID().toString(), "CIR-CAT"), "RECHAZADA", "CUPO_AGOTADO", 1, 1);
	}

	@Test
	void laMismaClaveConOtroCuerpoEsUnConflicto() {
		solicitar(clave, "CON-ESP");

		assertThat(solicitar(clave, "ECO-ABD")).hasStatus(409);
		assertThat(agenda.reservas()).hasSize(1);
	}

	@Test
	void exigeLaClaveDeIdempotencia() {
		assertThat(solicitar(null, "CON-ESP")).hasStatus(400);
		assertThat(solicitar(" ", "CON-ESP")).hasStatus(400);
	}

	@Test
	void repeticionesSimultaneasDevuelvenLaMismaAutorizacion() throws Exception {
		Callable<MvcTestResult> repeticion = () -> solicitar(clave, "CON-ESP");
		Set<String> ubicaciones = new HashSet<>();
		try (ExecutorService hilos = Executors.newFixedThreadPool(8)) {
			for (Future<MvcTestResult> futuro : hilos.invokeAll(Collections.nCopies(8, repeticion))) {
				ubicaciones.add(futuro.get().getResponse().getHeader("Location"));
			}
		}

		assertThat(ubicaciones).hasSize(1).doesNotContainNull();
		assertThat(agenda.reservas()).hasSize(1);
	}

	private void comprobar(MvcTestResult respuesta, String estado, String motivo, int llamadas, int reservas) {
		assertThat(respuesta).hasStatus(201).bodyJson().extractingPath("$.estado").isEqualTo(estado);
		assertThat(respuesta).bodyJson().extractingPath("$.motivo").isEqualTo(motivo);
		assertThat(agenda.cuerposRecibidos()).hasSize(llamadas);
		assertThat(agenda.reservas()).hasSize(reservas);
	}

	private MvcTestResult solicitar(String clave, String servicio) {
		var peticion = mvc.post().uri("/v1/autorizaciones").header("Authorization", "Bearer clinica-de-prueba")
			.contentType(MediaType.APPLICATION_JSON).content("""
					{"idAfiliado":"AF-RES","codigoServicio":"%s","fechaServicio":"2026-12-30","diagnostico":"I10"}
					""".formatted(servicio));
		return (clave == null ? peticion : peticion.header("Idempotency-Key", clave)).exchange();
	}

}
