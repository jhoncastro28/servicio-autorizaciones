package com.amparosalud.autorizaciones.dominio.reglas;

import java.util.Optional;

import com.amparosalud.autorizaciones.dominio.MotivoRechazo;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(30)
public class ReglaCupoAnual implements ReglaCobertura {

	private final ConsumoCupo consumoCupo;

	public ReglaCupoAnual(ConsumoCupo consumoCupo) {
		this.consumoCupo = consumoCupo;
	}

	@Override
	public Optional<MotivoRechazo> evaluar(SolicitudCobertura solicitud) {
		Anualidad anualidad = Anualidad.vigenteEn(solicitud.afiliado().getInicioPoliza(), solicitud.fechaServicio());
		long usadas = consumoCupo.contar(solicitud.afiliado().getId(), solicitud.servicio().getCodigo(),
				anualidad.desde(), anualidad.hasta());
		return usadas >= solicitud.servicio().getCupoAnual()
				? Optional.of(MotivoRechazo.CUPO_AGOTADO)
				: Optional.empty();
	}

}
