package com.amparosalud.autorizaciones.infraestructura.seguridad;

import jakarta.servlet.DispatcherType;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(PropiedadesSeguridad.class)
class ConfiguracionSeguridad {

	@Bean
	SecurityFilterChain cadenaSeguridad(HttpSecurity http, PropiedadesSeguridad propiedades) throws Exception {
		return http
			// La API no usa cookies ni sesión, así que no está expuesta a CSRF
			.csrf(AbstractHttpConfigurer::disable)
			.sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.addFilterBefore(new FiltroToken(propiedades), UsernamePasswordAuthenticationFilter.class)
			.authorizeHttpRequests(peticiones -> peticiones
				.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
				.requestMatchers(HttpMethod.POST, "/v1/autorizaciones").hasRole(Perfil.CLINICA.name())
				.requestMatchers(HttpMethod.GET, "/v1/**").hasAnyRole(Perfil.CLINICA.name(), Perfil.ASESOR.name())
				.anyRequest().denyAll())
			.exceptionHandling(errores -> errores
				.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
			.build();
	}

}
