package com.amparosalud.autorizaciones.aplicacion;

import com.amparosalud.autorizaciones.aplicacion.Agenda.SolicitudReserva;
import com.amparosalud.autorizaciones.aplicacion.RegistroAutorizaciones.Registro;
import com.amparosalud.autorizaciones.dominio.Autorizacion;
import com.amparosalud.autorizaciones.dominio.EstadoAutorizacion;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

/**
 * No es transaccional a propósito: mientras se espera a la Agenda no debe haber una conexión a la base ocupada.
 */
@Service
public class ServicioAutorizaciones {

	private final RegistroAutorizaciones registro;

	private final ReservaSegura reserva;

	ServicioAutorizaciones(RegistroAutorizaciones registro, ReservaSegura reserva) {
		this.registro = registro;
		this.reserva = reserva;
	}

	public Autorizacion solicitar(NuevaSolicitud solicitud) {
		Registro registrada = registrar(solicitud);
		Autorizacion autorizacion = registrada.autorizacion();
		if (!registrada.nueva() || autorizacion.getEstado() != EstadoAutorizacion.PENDIENTE) {
			return autorizacion;
		}
		ResultadoReserva resultado = reserva.reservar(new SolicitudReserva("AUT-" + autorizacion.getId(),
				autorizacion.getCodigoServicio(), autorizacion.getIdAfiliado(), autorizacion.getFechaServicio()));
		return registro.aplicar(autorizacion.getId(), resultado);
	}

	private Registro registrar(NuevaSolicitud solicitud) {
		try {
			return registro.registrar(solicitud);
		}
		catch (DataIntegrityViolationException error) {
			// El bloqueo es por afiliado: solo otro afiliado pudo guardar la misma clave a la vez
			throw new ClaveReutilizadaException();
		}
	}

}
