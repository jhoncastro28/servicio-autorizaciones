package com.amparosalud.autorizaciones.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import com.amparosalud.autorizaciones.EntornoPrueba;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(EntornoPrueba.class)
@Transactional
class AutorizacionApiTest {

	private static final String HISTORIAL_AF_11 = "/v1/afiliados/AF-11/autorizaciones";

	@Autowired
	MockMvcTester mvc;

	@Test
	void guardaUnaSolicitudAprobada() {
		MvcTestResult respuesta = solicitar("AF-14", "CIR-CAT", "2026-12-30", "H25.1");

		assertThat(respuesta).hasStatus(201).bodyJson().extractingPath("$.estado").isEqualTo("CONFIRMADA");
		assertThat(consultar(respuesta.getResponse().getHeader("Location"))).hasStatusOk()
			.bodyJson().extractingPath("$.codigoServicio").isEqualTo("CIR-CAT");
	}

	@Test
	void guardaUnaSolicitudRechazadaConSuMotivo() {
		MvcTestResult respuesta = solicitar("AF-15", "TER-RES", "2026-12-30", "J44.9");

		assertThat(respuesta).hasStatus(201).bodyJson().extractingPath("$.motivo").isEqualTo("CUPO_AGOTADO");
		assertThat(consultar(respuesta.getResponse().getHeader("Location"))).hasStatusOk()
			.bodyJson().extractingPath("$.estado").isEqualTo("RECHAZADA");
	}

	@ParameterizedTest
	@CsvSource({ "AF-99, CON-ESP", "AF-14, NO-EXISTE" })
	void responde422SiElAfiliadoOElServicioNoExisten(String afiliado, String servicio) {
		assertThat(solicitar(afiliado, servicio, "2026-12-30", "I10")).hasStatus(422);
	}

	@Test
	void senalaElCampoNoValidoSinDevolverSuValor() {
		MvcTestResult respuesta = solicitar("AF-14", "CON-ESP", "2026-12-30", "gripe-fuerte");

		assertThat(respuesta).hasStatus(400).bodyText().contains("diagnostico").doesNotContain("gripe-fuerte");
	}

	@Test
	void elHistorialVaDeLaFechaMasRecienteALaMasAntigua() {
		assertThat(consultar(HISTORIAL_AF_11)).hasStatusOk()
			.bodyJson().extractingPath("$.autorizaciones[*].id").asArray().containsExactly(8, 3, 2, 1);
	}

	@Test
	void elHistorialSePagina() {
		assertThat(consultar(HISTORIAL_AF_11 + "?pagina=0&tamano=3"))
			.bodyJson().extractingPath("$.hayMas").isEqualTo(true);
		assertThat(consultar(HISTORIAL_AF_11 + "?pagina=1&tamano=3"))
			.bodyJson().isLenientlyEqualTo("{\"autorizaciones\":[{\"id\":1}],\"hayMas\":false}");
	}

	@ParameterizedTest
	@CsvSource({
			"/v1/autorizaciones/999999999, 404",
			"/v1/afiliados/AF-99/autorizaciones, 404",
			"/v1/afiliados/AF-11/autorizaciones?tamano=101, 400",
			"/v1/afiliados/AF-11/autorizaciones?pagina=10001, 400",
			"/v1/afiliados/AF-11/autorizaciones?pagina=-1, 400" })
	void rechazaConsultasNoValidas(String uri, int estado) {
		assertThat(consultar(uri)).hasStatus(estado);
	}

	private MvcTestResult solicitar(String afiliado, String servicio, String fecha, String diagnostico) {
		return mvc.post().uri("/v1/autorizaciones").header("Authorization", "Bearer clinica-de-prueba")
			.header("Idempotency-Key", UUID.randomUUID().toString())
			.contentType(MediaType.APPLICATION_JSON).content("""
				{"idAfiliado":"%s","codigoServicio":"%s","fechaServicio":"%s","diagnostico":"%s"}
				""".formatted(afiliado, servicio, fecha, diagnostico)).exchange();
	}

	private MvcTestResult consultar(String uri) {
		return mvc.get().uri(uri).header("Authorization", "Bearer clinica-de-prueba").exchange();
	}

}
