package com.amparosalud.autorizaciones.api;

import java.util.List;

import com.amparosalud.autorizaciones.dominio.Autorizacion;
import org.springframework.data.domain.Slice;

public record PaginaHistorial(List<DetalleAutorizacion> autorizaciones, int pagina, int tamano, boolean hayMas) {

	static PaginaHistorial de(Slice<Autorizacion> pagina, boolean verDiagnostico) {
		return new PaginaHistorial(pagina.map(a -> DetalleAutorizacion.de(a, verDiagnostico)).getContent(),
				pagina.getNumber(), pagina.getSize(), pagina.hasNext());
	}

}
