package com.amparosalud.autorizaciones.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Servicio {

	@Id
	private String codigo;

	private String nombre;

	private int carenciaDias;

	private int cupoAnual;

	protected Servicio() {
	}

	public Servicio(String codigo, String nombre, int carenciaDias, int cupoAnual) {
		this.codigo = codigo;
		this.nombre = nombre;
		this.carenciaDias = carenciaDias;
		this.cupoAnual = cupoAnual;
	}

	public String getCodigo() {
		return codigo;
	}

	public String getNombre() {
		return nombre;
	}

	public int getCarenciaDias() {
		return carenciaDias;
	}

	public int getCupoAnual() {
		return cupoAnual;
	}

}
