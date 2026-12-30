package com.amparosalud.autorizaciones.infraestructura.seguridad;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("seguridad")
public record PropiedadesSeguridad(@NotBlank String tokenClinica, @NotBlank String tokenAsesor,
		@NotBlank String claveDiagnostico) {

	@Override
	public String toString() {
		return "PropiedadesSeguridad[protegido]";
	}

}
