package com.amparosalud.autorizaciones.dominio.reglas;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AnualidadTest {

	@ParameterizedTest
	@CsvSource({
			"2025-04-12, 2025-04-12, 2025-04-12, 2026-04-12",
			"2025-04-12, 2026-04-11, 2025-04-12, 2026-04-12",
			"2025-04-12, 2026-04-12, 2026-04-12, 2027-04-12",
			"2024-02-29, 2025-02-27, 2024-02-29, 2025-02-28",
			"2024-02-29, 2025-02-28, 2025-02-28, 2026-02-28",
			"2024-02-29, 2028-02-28, 2027-02-28, 2028-02-29" })
	void seRenuevaEnCadaAniversario(LocalDate inicio, LocalDate fecha, LocalDate desde, LocalDate hasta) {
		assertThat(Anualidad.vigenteEn(inicio, fecha)).isEqualTo(new Anualidad(desde, hasta));
	}

}
