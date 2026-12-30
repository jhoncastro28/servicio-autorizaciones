package com.amparosalud.autorizaciones.api;

import java.time.LocalDate;

import com.amparosalud.autorizaciones.dominio.Autorizacion;
import com.amparosalud.autorizaciones.dominio.EstadoAutorizacion;
import com.amparosalud.autorizaciones.dominio.MotivoRechazo;

public record DetalleAutorizacion(Long id, String idAfiliado, String codigoServicio, LocalDate fechaServicio,
		String diagnostico, EstadoAutorizacion estado, MotivoRechazo motivo) {

	static DetalleAutorizacion de(Autorizacion a) {
		return new DetalleAutorizacion(a.getId(), a.getIdAfiliado(), a.getCodigoServicio(), a.getFechaServicio(),
				a.getDiagnostico().codigo(), a.getEstado(), a.getMotivo());
	}

}
