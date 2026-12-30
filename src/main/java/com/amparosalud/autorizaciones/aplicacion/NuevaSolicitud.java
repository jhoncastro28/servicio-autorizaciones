package com.amparosalud.autorizaciones.aplicacion;

import java.time.LocalDate;

import com.amparosalud.autorizaciones.dominio.Autorizacion;
import com.amparosalud.autorizaciones.dominio.Diagnostico;

public record NuevaSolicitud(String claveIdempotencia, String idAfiliado, String codigoServicio,
		LocalDate fechaServicio, Diagnostico diagnostico) {

	boolean coincideCon(Autorizacion autorizacion) {
		return idAfiliado.equals(autorizacion.getIdAfiliado())
				&& codigoServicio.equals(autorizacion.getCodigoServicio())
				&& fechaServicio.equals(autorizacion.getFechaServicio())
				&& diagnostico.equals(autorizacion.getDiagnostico());
	}

}
