package com.amparosalud.autorizaciones.aplicacion;

public sealed interface ResultadoReserva {

	record Reservada(String numeroReserva) implements ResultadoReserva {
	}

	record SinDisponibilidad() implements ResultadoReserva {
	}

	record SinRespuesta() implements ResultadoReserva {
	}

}
