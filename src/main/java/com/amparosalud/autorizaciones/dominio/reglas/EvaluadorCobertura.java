package com.amparosalud.autorizaciones.dominio.reglas;

import java.util.List;
import java.util.Optional;

import com.amparosalud.autorizaciones.dominio.MotivoRechazo;
import org.springframework.stereotype.Component;

/** Aplica las reglas según su {@code @Order} y se detiene en la primera que se incumple. */
@Component
public class EvaluadorCobertura {

	private final List<ReglaCobertura> reglas;

	public EvaluadorCobertura(List<ReglaCobertura> reglas) {
		this.reglas = List.copyOf(reglas);
	}

	public Optional<MotivoRechazo> evaluar(SolicitudCobertura solicitud) {
		return reglas.stream()
			.map(regla -> regla.evaluar(solicitud))
			.flatMap(Optional::stream)
			.findFirst();
	}

}
