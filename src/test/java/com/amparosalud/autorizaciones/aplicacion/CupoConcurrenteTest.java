package com.amparosalud.autorizaciones.aplicacion;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.amparosalud.autorizaciones.EntornoPrueba;
import com.amparosalud.autorizaciones.dominio.Diagnostico;
import com.amparosalud.autorizaciones.dominio.EstadoAutorizacion;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
@Import(EntornoPrueba.class)
class CupoConcurrenteTest {

	private static final int SOLICITUDES = 8;

	@Autowired
	ServicioAutorizaciones servicio;

	@Autowired
	JdbcTemplate jdbc;

	@BeforeEach
	void crearAfiliado() {
		jdbc.update("INSERT INTO afiliado VALUES ('AF-CONC', '999', '2020-01-01', 'ACTIVA')");
	}

	@AfterEach
	void borrarAfiliado() {
		jdbc.update("DELETE FROM autorizacion WHERE id_afiliado = 'AF-CONC'");
		jdbc.update("DELETE FROM afiliado WHERE id = 'AF-CONC'");
	}

	@Test
	void variasSolicitudesSimultaneasNoExcedenElCupo() throws Exception {
		CyclicBarrier salida = new CyclicBarrier(SOLICITUDES);
		Callable<EstadoAutorizacion> solicitud = () -> {
			salida.await();
			return servicio.solicitar(new NuevaSolicitud(UUID.randomUUID().toString(), "AF-CONC", "CIR-CAT",
					LocalDate.of(2026, 12, 30), new Diagnostico("H25.1"))).getEstado();
		};

		List<EstadoAutorizacion> estados = new ArrayList<>();
		try (ExecutorService hilos = Executors.newFixedThreadPool(SOLICITUDES)) {
			for (Future<EstadoAutorizacion> futuro : hilos.invokeAll(Collections.nCopies(SOLICITUDES, solicitud))) {
				estados.add(futuro.get());
			}
		}

		assertThat(estados).hasSize(SOLICITUDES).containsOnlyOnce(EstadoAutorizacion.CONFIRMADA);
	}

}
