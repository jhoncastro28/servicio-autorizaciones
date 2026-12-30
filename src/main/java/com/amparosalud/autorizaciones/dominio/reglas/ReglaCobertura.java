package com.amparosalud.autorizaciones.dominio.reglas;

import java.util.Optional;

import com.amparosalud.autorizaciones.dominio.MotivoRechazo;

/** Una condición que la solicitud debe cumplir. Devuelve el motivo solo si la incumple. */
public interface ReglaCobertura {

	Optional<MotivoRechazo> evaluar(SolicitudCobertura solicitud);

}
