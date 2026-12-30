package com.amparosalud.autorizaciones.api;

import com.amparosalud.autorizaciones.dominio.Autorizacion;
import com.amparosalud.autorizaciones.dominio.EstadoAutorizacion;
import com.amparosalud.autorizaciones.dominio.MotivoRechazo;

public record ResultadoAutorizacion(Long id, EstadoAutorizacion estado, MotivoRechazo motivo) {

	static ResultadoAutorizacion de(Autorizacion autorizacion) {
		return new ResultadoAutorizacion(autorizacion.getId(), autorizacion.getEstado(), autorizacion.getMotivo());
	}

}
