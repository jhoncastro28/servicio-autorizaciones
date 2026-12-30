package com.amparosalud.autorizaciones.dominio.reglas;

import java.time.LocalDate;
import java.util.Optional;

import com.amparosalud.autorizaciones.dominio.MotivoRechazo;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(20)
public class ReglaCarencia implements ReglaCobertura {

	@Override
	public Optional<MotivoRechazo> evaluar(SolicitudCobertura solicitud) {
		LocalDate primerDiaCubierto = solicitud.afiliado().getInicioPoliza()
			.plusDays(solicitud.servicio().getCarenciaDias());
		return solicitud.fechaServicio().isBefore(primerDiaCubierto)
				? Optional.of(MotivoRechazo.CARENCIA)
				: Optional.empty();
	}

}
