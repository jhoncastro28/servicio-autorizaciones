package com.amparosalud.autorizaciones.aplicacion;

import java.time.LocalDate;
import java.util.Optional;

public interface Agenda {

	/**
	 * Crea una reserva nueva en cada llamada aceptada, aunque la referencia ya exista.
	 * @throws AgendaNoDisponibleException si no se sabe qué pasó con la reserva
	 */
	ResultadoReserva reservar(SolicitudReserva solicitud);

	/** @throws AgendaNoDisponibleException si la Agenda no responde */
	Optional<String> buscarNumeroReserva(String referencia);

	record SolicitudReserva(String referencia, String codigoServicio, String idAfiliado, LocalDate fechaServicio) {
	}

	class AgendaNoDisponibleException extends RuntimeException {

		public AgendaNoDisponibleException(String mensaje) {
			super(mensaje);
		}

		public AgendaNoDisponibleException(String mensaje, Throwable causa) {
			super(mensaje, causa);
		}

	}

}
