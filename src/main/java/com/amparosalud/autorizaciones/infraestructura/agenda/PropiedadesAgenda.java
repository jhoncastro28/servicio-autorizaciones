package com.amparosalud.autorizaciones.infraestructura.agenda;

import java.net.URI;
import java.time.Duration;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("agenda")
public record PropiedadesAgenda(@NotNull URI url, @NotNull Duration tiempoEspera, boolean simulada) {
}
