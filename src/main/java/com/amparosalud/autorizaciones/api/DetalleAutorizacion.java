package com.amparosalud.autorizaciones.api;

import java.time.LocalDate;

import com.amparosalud.autorizaciones.dominio.Autorizacion;
import com.amparosalud.autorizaciones.dominio.EstadoAutorizacion;
import com.amparosalud.autorizaciones.dominio.MotivoRechazo;
import com.fasterxml.jackson.annotation.JsonInclude;

public record DetalleAutorizacion(Long id, String idAfiliado, String codigoServicio, LocalDate fechaServicio,
		@JsonInclude(JsonInclude.Include.NON_NULL) String diagnostico, EstadoAutorizacion estado, MotivoRechazo motivo,
		String numeroReserva) {

	static DetalleAutorizacion de(Autorizacion a, boolean verDiagnostico) {
		return new DetalleAutorizacion(a.getId(), a.getIdAfiliado(), a.getCodigoServicio(), a.getFechaServicio(),
				verDiagnostico ? a.getDiagnostico().codigo() : null, a.getEstado(), a.getMotivo(), a.getNumeroReserva());
	}

}
