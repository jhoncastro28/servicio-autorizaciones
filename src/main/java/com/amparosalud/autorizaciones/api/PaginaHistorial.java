package com.amparosalud.autorizaciones.api;

import java.util.List;

import com.amparosalud.autorizaciones.dominio.Autorizacion;
import org.springframework.data.domain.Slice;

public record PaginaHistorial(List<DetalleAutorizacion> autorizaciones, int pagina, int tamano, boolean hayMas) {

	static PaginaHistorial de(Slice<Autorizacion> pagina) {
		return new PaginaHistorial(pagina.map(DetalleAutorizacion::de).getContent(), pagina.getNumber(),
				pagina.getSize(), pagina.hasNext());
	}

}
