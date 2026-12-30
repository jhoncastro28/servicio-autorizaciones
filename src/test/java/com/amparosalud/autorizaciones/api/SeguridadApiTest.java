package com.amparosalud.autorizaciones.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import com.amparosalud.autorizaciones.EntornoPrueba;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(EntornoPrueba.class)
@ExtendWith(OutputCaptureExtension.class)
@Transactional
class SeguridadApiTest {

	private static final String CLINICA = "Bearer clinica-de-prueba";

	private static final String ASESOR = "Bearer asesor-de-prueba";

	@Autowired
	MockMvcTester mvc;

	@Autowired
	JdbcTemplate jdbc;

	@ParameterizedTest
	@ValueSource(strings = { "", "Bearer ", "Bearer otro", "clinica-de-prueba" })
	void exigeUnTokenValido(String encabezado) {
		assertThat(consultar("/v1/autorizaciones/1", encabezado)).hasStatus(401);
		assertThat(crear("I10", encabezado)).hasStatus(401);
	}

	@Test
	void elAsesorNoPuedeCrear() {
		assertThat(crear("I10", ASESOR)).hasStatus(403);
	}

	@ParameterizedTest
	@ValueSource(strings = { "/v1/autorizaciones/1", "/v1/afiliados/AF-11/autorizaciones" })
	void soloLaClinicaVeElDiagnostico(String uri) {
		assertThat(consultar(uri, CLINICA)).hasStatusOk().bodyText().contains("\"diagnostico\":\"K80.2\"");
		assertThat(consultar(uri, ASESOR)).hasStatusOk().bodyText().doesNotContain("diagnostico", "K80.2");
	}

	@Test
	void unaRutaSinReglaQuedaBloqueada() {
		assertThat(consultar("/otra", CLINICA)).hasStatus(403);
	}

	@Test
	void elDiagnosticoSeGuardaCifrado() {
		assertThat(jdbc.queryForObject("SELECT diagnostico FROM autorizacion WHERE id = 1", String.class))
			.doesNotContain("K80");
	}

	@Test
	void elDiagnosticoNoLlegaALosRegistros(CapturedOutput salida) {
		assertThat(crear("Z99.8", CLINICA)).hasStatus(201);
		assertThat(crear("diagnostico-mal-escrito", CLINICA)).hasStatus(400);

		assertThat(salida).doesNotContain("Z99.8", "diagnostico-mal-escrito");
	}

	private MvcTestResult consultar(String uri, String encabezado) {
		return mvc.get().uri(uri).header("Authorization", encabezado).exchange();
	}

	private MvcTestResult crear(String diagnostico, String encabezado) {
		return mvc.post().uri("/v1/autorizaciones").header("Authorization", encabezado)
			.header("Idempotency-Key", UUID.randomUUID().toString())
			.contentType(MediaType.APPLICATION_JSON).content("""
					{"idAfiliado":"AF-14","codigoServicio":"CON-ESP","fechaServicio":"2026-12-30","diagnostico":"%s"}
					""".formatted(diagnostico)).exchange();
	}

}
