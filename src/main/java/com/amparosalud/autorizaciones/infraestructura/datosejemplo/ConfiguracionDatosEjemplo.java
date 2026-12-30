package com.amparosalud.autorizaciones.infraestructura.datosejemplo;

import com.amparosalud.autorizaciones.infraestructura.seguridad.CifradorDiagnostico;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.flyway.autoconfigure.FlywayConfigurationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ConditionalOnBooleanProperty("datos-ejemplo.habilitados")
class ConfiguracionDatosEjemplo {

	@Bean
	FlywayConfigurationCustomizer cargarDatosEjemplo(CifradorDiagnostico cifrador) {
		return flyway -> flyway.locations("classpath:db/migration", "classpath:db/datos-ejemplo")
			.javaMigrations(new AutorizacionesEjemplo(cifrador));
	}

}
