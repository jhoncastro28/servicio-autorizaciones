package com.amparosalud.autorizaciones.dominio;

import java.time.LocalDate;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Autorizacion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String claveIdempotencia;

	private String idAfiliado;

	private String codigoServicio;

	private LocalDate fechaServicio;

	private Diagnostico diagnostico;

	@Enumerated(EnumType.STRING)
	private EstadoAutorizacion estado;

	@Enumerated(EnumType.STRING)
	private MotivoRechazo motivo;

	private String numeroReserva;

	protected Autorizacion() {
	}

	public Autorizacion(String claveIdempotencia, String idAfiliado, String codigoServicio, LocalDate fechaServicio,
			Diagnostico diagnostico, EstadoAutorizacion estado, MotivoRechazo motivo) {
		this.claveIdempotencia = claveIdempotencia;
		this.idAfiliado = idAfiliado;
		this.codigoServicio = codigoServicio;
		this.fechaServicio = fechaServicio;
		this.diagnostico = diagnostico;
		this.estado = estado;
		this.motivo = motivo;
	}

	public void confirmar(String numeroReserva) {
		exigirPendiente();
		this.estado = EstadoAutorizacion.CONFIRMADA;
		this.numeroReserva = numeroReserva;
	}

	public void rechazar(MotivoRechazo motivo) {
		exigirPendiente();
		this.estado = EstadoAutorizacion.RECHAZADA;
		this.motivo = motivo;
	}

	private void exigirPendiente() {
		if (estado != EstadoAutorizacion.PENDIENTE) {
			throw new IllegalStateException("La autorización %d ya tiene una decisión".formatted(id));
		}
	}

	public Long getId() {
		return id;
	}

	public String getIdAfiliado() {
		return idAfiliado;
	}

	public String getCodigoServicio() {
		return codigoServicio;
	}

	public LocalDate getFechaServicio() {
		return fechaServicio;
	}

	public Diagnostico getDiagnostico() {
		return diagnostico;
	}

	public EstadoAutorizacion getEstado() {
		return estado;
	}

	public MotivoRechazo getMotivo() {
		return motivo;
	}

	public String getNumeroReserva() {
		return numeroReserva;
	}

}
