package com.amparosalud.autorizaciones.infraestructura.seguridad;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Map;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

class FiltroToken extends OncePerRequestFilter {

	private static final String PREFIJO = "Bearer ";

	private final Map<Perfil, String> tokens;

	FiltroToken(PropiedadesSeguridad propiedades) {
		this.tokens = Map.of(Perfil.CLINICA, propiedades.tokenClinica(), Perfil.ASESOR, propiedades.tokenAsesor());
	}

	@Override
	protected void doFilterInternal(HttpServletRequest peticion, HttpServletResponse respuesta, FilterChain cadena)
			throws ServletException, IOException {
		String encabezado = peticion.getHeader(HttpHeaders.AUTHORIZATION);
		if (encabezado != null && encabezado.startsWith(PREFIJO)) {
			autenticar(encabezado.substring(PREFIJO.length()));
		}
		cadena.doFilter(peticion, respuesta);
	}

	private void autenticar(String recibido) {
		tokens.forEach((perfil, token) -> {
			if (coinciden(token, recibido)) {
				SecurityContext contexto = SecurityContextHolder.createEmptyContext();
				contexto.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(perfil.name(), null,
						List.of(perfil.autoridad())));
				SecurityContextHolder.setContext(contexto);
			}
		});
	}

	// Compara en tiempo constante para que la duración no revele cuántos caracteres coinciden
	private static boolean coinciden(String esperado, String recibido) {
		return MessageDigest.isEqual(esperado.getBytes(StandardCharsets.UTF_8),
				recibido.getBytes(StandardCharsets.UTF_8));
	}

}
