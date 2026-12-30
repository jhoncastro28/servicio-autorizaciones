package com.amparosalud.autorizaciones.dominio.reglas;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Periodo de doce meses que se renueva en cada aniversario de la póliza. {@code hasta} no se incluye. */
public record Anualidad(LocalDate desde, LocalDate hasta) {

	public static Anualidad vigenteEn(LocalDate inicioPoliza, LocalDate fecha) {
		long anios = ChronoUnit.YEARS.between(inicioPoliza, fecha);
		// Una póliza del 29 de febrero cumple aniversario el 28 en los años no bisiestos
		if (!fecha.isBefore(inicioPoliza.plusYears(anios + 1))) {
			anios++;
		}
		return new Anualidad(inicioPoliza.plusYears(anios), inicioPoliza.plusYears(anios + 1));
	}

}
