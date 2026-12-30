package com.amparosalud.autorizaciones.aplicacion;

import java.util.Optional;

import com.amparosalud.autorizaciones.dominio.Afiliado;
import com.amparosalud.autorizaciones.dominio.Autorizacion;
import com.amparosalud.autorizaciones.dominio.EstadoAutorizacion;
import com.amparosalud.autorizaciones.dominio.MotivoRechazo;
import com.amparosalud.autorizaciones.dominio.Servicio;
import com.amparosalud.autorizaciones.dominio.reglas.EvaluadorCobertura;
import com.amparosalud.autorizaciones.dominio.reglas.SolicitudCobertura;
import com.amparosalud.autorizaciones.infraestructura.AfiliadoRepository;
import com.amparosalud.autorizaciones.infraestructura.AutorizacionRepository;
import com.amparosalud.autorizaciones.infraestructura.ServicioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class RegistroAutorizaciones {

	record Registro(Autorizacion autorizacion, boolean nueva) {
	}

	private final AfiliadoRepository afiliados;

	private final ServicioRepository servicios;

	private final AutorizacionRepository autorizaciones;

	private final EvaluadorCobertura evaluador;

	RegistroAutorizaciones(AfiliadoRepository afiliados, ServicioRepository servicios,
			AutorizacionRepository autorizaciones, EvaluadorCobertura evaluador) {
		this.afiliados = afiliados;
		this.servicios = servicios;
		this.autorizaciones = autorizaciones;
		this.evaluador = evaluador;
	}

	@Transactional
	public Registro registrar(NuevaSolicitud solicitud) {
		Servicio servicio = servicios.findById(solicitud.codigoServicio())
			.orElseThrow(() -> new DatoNoValidoException("El servicio no existe"));
		// El bloqueo evita que dos solicitudes simultáneas tomen el último cupo o repitan la clave
		Afiliado afiliado = afiliados.buscarYBloquear(solicitud.idAfiliado())
			.orElseThrow(() -> new DatoNoValidoException("El afiliado no existe"));

		Optional<Autorizacion> existente = autorizaciones.findByClaveIdempotencia(solicitud.claveIdempotencia());
		if (existente.isPresent()) {
			if (!solicitud.coincideCon(existente.get())) {
				throw new ClaveReutilizadaException();
			}
			return new Registro(existente.get(), false);
		}

		MotivoRechazo motivo = evaluador
			.evaluar(new SolicitudCobertura(afiliado, servicio, solicitud.fechaServicio()))
			.orElse(null);
		EstadoAutorizacion estado = motivo == null ? EstadoAutorizacion.PENDIENTE : EstadoAutorizacion.RECHAZADA;
		return new Registro(autorizaciones.save(new Autorizacion(solicitud.claveIdempotencia(), solicitud.idAfiliado(),
				solicitud.codigoServicio(), solicitud.fechaServicio(), solicitud.diagnostico(), estado, motivo)), true);
	}

	@Transactional
	public Autorizacion aplicar(long id, ResultadoReserva resultado) {
		Autorizacion autorizacion = autorizaciones.findById(id).orElseThrow();
		switch (resultado) {
			case ResultadoReserva.Reservada reservada -> autorizacion.confirmar(reservada.numeroReserva());
			case ResultadoReserva.SinDisponibilidad sinCupo -> autorizacion.rechazar(MotivoRechazo.SIN_DISPONIBILIDAD);
			case ResultadoReserva.SinRespuesta siguePendiente -> {
			}
		}
		return autorizacion;
	}

}
