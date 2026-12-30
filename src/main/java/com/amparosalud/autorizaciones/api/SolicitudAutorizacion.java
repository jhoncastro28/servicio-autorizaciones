package com.amparosalud.autorizaciones.api;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SolicitudAutorizacion(
		@NotBlank @Size(max = 20) String idAfiliado,
		@NotBlank @Size(max = 20) String codigoServicio,
		@NotNull LocalDate fechaServicio,
		@NotNull @Pattern(regexp = "[A-Z][0-9][0-9A-Z](\\.[0-9A-Z]{1,4})?",
				message = "debe ser un código CIE-10") String diagnostico) {

	@Override
	public String toString() {
		return "SolicitudAutorizacion[idAfiliado=%s, codigoServicio=%s]".formatted(idAfiliado, codigoServicio);
	}

}
