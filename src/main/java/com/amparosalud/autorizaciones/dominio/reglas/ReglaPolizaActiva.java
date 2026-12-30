package com.amparosalud.autorizaciones.dominio.reglas;

import java.util.Optional;

import com.amparosalud.autorizaciones.dominio.EstadoPoliza;
import com.amparosalud.autorizaciones.dominio.MotivoRechazo;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(10)
public class ReglaPolizaActiva implements ReglaCobertura {

	@Override
	public Optional<MotivoRechazo> evaluar(SolicitudCobertura solicitud) {
		return solicitud.afiliado().getEstadoPoliza() == EstadoPoliza.ACTIVA
				? Optional.empty()
				: Optional.of(MotivoRechazo.POLIZA_NO_ACTIVA);
	}

}
