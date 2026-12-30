package com.amparosalud.autorizaciones.dominio.reglas;

import java.time.LocalDate;

import com.amparosalud.autorizaciones.dominio.Afiliado;
import com.amparosalud.autorizaciones.dominio.EstadoPoliza;
import com.amparosalud.autorizaciones.dominio.Servicio;

final class Solicitudes {

	private Solicitudes() {
	}

	static SolicitudCobertura con(EstadoPoliza estado, String inicioPoliza, int carenciaDias, int cupoAnual,
			String fechaServicio) {
		return new SolicitudCobertura(new Afiliado("AF-1", "123", LocalDate.parse(inicioPoliza), estado),
				new Servicio("SER-1", "Servicio", carenciaDias, cupoAnual), LocalDate.parse(fechaServicio));
	}

}
