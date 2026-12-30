package com.amparosalud.autorizaciones.aplicacion;

public class ClaveReutilizadaException extends RuntimeException {

	public ClaveReutilizadaException() {
		super("El Idempotency-Key ya se usó con otra solicitud");
	}

}
