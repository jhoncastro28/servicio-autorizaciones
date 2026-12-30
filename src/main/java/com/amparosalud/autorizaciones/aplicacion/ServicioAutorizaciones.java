package com.amparosalud.autorizaciones.aplicacion;

import java.time.LocalDate;

import com.amparosalud.autorizaciones.dominio.Afiliado;
import com.amparosalud.autorizaciones.dominio.Autorizacion;
import com.amparosalud.autorizaciones.dominio.Diagnostico;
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
public class ServicioAutorizaciones {

	private final AfiliadoRepository afiliados;

	private final ServicioRepository servicios;

	private final AutorizacionRepository autorizaciones;

	private final EvaluadorCobertura evaluador;

	public ServicioAutorizaciones(AfiliadoRepository afiliados, ServicioRepository servicios,
			AutorizacionRepository autorizaciones, EvaluadorCobertura evaluador) {
		this.afiliados = afiliados;
		this.servicios = servicios;
		this.autorizaciones = autorizaciones;
		this.evaluador = evaluador;
	}

	@Transactional
	public Autorizacion solicitar(String idAfiliado, String codigoServicio, LocalDate fechaServicio,
			Diagnostico diagnostico) {
		Servicio servicio = servicios.findById(codigoServicio)
			.orElseThrow(() -> new DatoNoValidoException("El servicio no existe"));
		// El bloqueo evita que dos solicitudes simultáneas tomen el último cupo
		Afiliado afiliado = afiliados.buscarYBloquear(idAfiliado)
			.orElseThrow(() -> new DatoNoValidoException("El afiliado no existe"));

		MotivoRechazo motivo = evaluador.evaluar(new SolicitudCobertura(afiliado, servicio, fechaServicio))
			.orElse(null);
		EstadoAutorizacion estado = motivo == null ? EstadoAutorizacion.CONFIRMADA : EstadoAutorizacion.RECHAZADA;
		return autorizaciones
			.save(new Autorizacion(idAfiliado, codigoServicio, fechaServicio, diagnostico, estado, motivo));
	}

}
