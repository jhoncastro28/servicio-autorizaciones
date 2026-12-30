package com.amparosalud.autorizaciones.infraestructura.seguridad;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public enum Perfil {

	CLINICA, ASESOR;

	GrantedAuthority autoridad() {
		return new SimpleGrantedAuthority("ROLE_" + name());
	}

	public boolean corresponde(Authentication autenticacion) {
		return autenticacion.getAuthorities().contains(autoridad());
	}

}
