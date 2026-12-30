package com.amparosalud.autorizaciones.dominio;

import java.time.LocalDate;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

@Entity
public class Afiliado {

	@Id
	private String id;

	private String documento;

	private LocalDate inicioPoliza;

	@Enumerated(EnumType.STRING)
	private EstadoPoliza estadoPoliza;

	protected Afiliado() {
	}

	public Afiliado(String id, String documento, LocalDate inicioPoliza, EstadoPoliza estadoPoliza) {
		this.id = id;
		this.documento = documento;
		this.inicioPoliza = inicioPoliza;
		this.estadoPoliza = estadoPoliza;
	}

	public String getId() {
		return id;
	}

	public String getDocumento() {
		return documento;
	}

	public LocalDate getInicioPoliza() {
		return inicioPoliza;
	}

	public EstadoPoliza getEstadoPoliza() {
		return estadoPoliza;
	}

}
