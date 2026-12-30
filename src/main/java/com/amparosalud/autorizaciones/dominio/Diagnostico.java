package com.amparosalud.autorizaciones.dominio;

public record Diagnostico(String codigo) {

	// Evita que el código llegue a los registros de la aplicación
	@Override
	public String toString() {
		return "Diagnostico[protegido]";
	}

}
