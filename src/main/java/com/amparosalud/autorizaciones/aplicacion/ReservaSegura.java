package com.amparosalud.autorizaciones.aplicacion;

import java.util.Optional;

import com.amparosalud.autorizaciones.aplicacion.Agenda.AgendaNoDisponibleException;
import com.amparosalud.autorizaciones.aplicacion.Agenda.SolicitudReserva;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Reserva con un reintento, sin crear más de una reserva por referencia. */
@Component
public class ReservaSegura {

	private static final int INTENTOS = 2;

	private static final Logger log = LoggerFactory.getLogger(ReservaSegura.class);

	private final Agenda agenda;

	public ReservaSegura(Agenda agenda) {
		this.agenda = agenda;
	}

	public ResultadoReserva reservar(SolicitudReserva solicitud) {
		try {
			for (int intento = 1; intento <= INTENTOS; intento++) {
				try {
					return agenda.reservar(solicitud);
				}
				catch (AgendaNoDisponibleException error) {
					log.warn("Reserva sin respuesta: referencia={} intento={} causa={}", solicitud.referencia(),
							intento, error.getMessage());
				}
				// La Agenda pudo registrar la reserva aunque no alcanzara a responder
				Optional<String> existente = agenda.buscarNumeroReserva(solicitud.referencia());
				if (existente.isPresent()) {
					return new ResultadoReserva.Reservada(existente.get());
				}
			}
		}
		catch (AgendaNoDisponibleException error) {
			// Sin saber si la reserva existe, reintentar podría duplicarla
			log.warn("No se pudo consultar la reserva: referencia={} causa={}", solicitud.referencia(),
					error.getMessage());
		}
		return new ResultadoReserva.SinRespuesta();
	}

}
