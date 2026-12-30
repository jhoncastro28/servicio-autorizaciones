package com.amparosalud.autorizaciones.infraestructura.agenda;

import java.io.IOException;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(PropiedadesAgenda.class)
class ConfiguracionAgenda {

	@Bean
	@ConditionalOnBooleanProperty("agenda.simulada")
	AgendaSimulada agendaSimulada(PropiedadesAgenda propiedades) throws IOException {
		return new AgendaSimulada(propiedades.url().getPort(), true);
	}

}
