package com.amparosalud.autorizaciones.dominio.reglas;

import java.time.LocalDate;

import com.amparosalud.autorizaciones.dominio.Afiliado;
import com.amparosalud.autorizaciones.dominio.Servicio;

public record SolicitudCobertura(Afiliado afiliado, Servicio servicio, LocalDate fechaServicio) {
}
