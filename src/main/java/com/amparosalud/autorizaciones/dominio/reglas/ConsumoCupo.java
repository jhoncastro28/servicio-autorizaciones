package com.amparosalud.autorizaciones.dominio.reglas;

import java.time.LocalDate;

/** Cuenta las autorizaciones que ocupan cupo desde {@code desde} y antes de {@code hasta}. */
@FunctionalInterface
public interface ConsumoCupo {

	long contar(String idAfiliado, String codigoServicio, LocalDate desde, LocalDate hasta);

}
