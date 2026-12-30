package com.amparosalud.autorizaciones;

import java.io.IOException;

import com.amparosalud.autorizaciones.infraestructura.agenda.AgendaSimulada;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.postgresql.PostgreSQLContainer;

@TestConfiguration(proxyBeanMethods = false)
public class EntornoPrueba {

	@Bean
	@ServiceConnection
	PostgreSQLContainer postgres() {
		return new PostgreSQLContainer("postgres:17-alpine");
	}

	@Bean
	AgendaSimulada agendaDePrueba() throws IOException {
		return new AgendaSimulada(0, false);
	}

	@Bean
	DynamicPropertyRegistrar urlAgenda(AgendaSimulada agenda) {
		return propiedades -> propiedades.add("agenda.url", agenda::url);
	}

}
