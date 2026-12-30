package com.amparosalud.autorizaciones.api;

import java.net.URI;

import com.amparosalud.autorizaciones.aplicacion.ConsultaAutorizaciones;
import com.amparosalud.autorizaciones.aplicacion.ServicioAutorizaciones;
import com.amparosalud.autorizaciones.dominio.Autorizacion;
import com.amparosalud.autorizaciones.dominio.Diagnostico;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1")
public class AutorizacionController {

	private final ServicioAutorizaciones servicio;

	private final ConsultaAutorizaciones consulta;

	public AutorizacionController(ServicioAutorizaciones servicio, ConsultaAutorizaciones consulta) {
		this.servicio = servicio;
		this.consulta = consulta;
	}

	@PostMapping("/autorizaciones")
	ResponseEntity<ResultadoAutorizacion> solicitar(@Valid @RequestBody SolicitudAutorizacion solicitud) {
		Autorizacion autorizacion = servicio.solicitar(solicitud.idAfiliado(), solicitud.codigoServicio(),
				solicitud.fechaServicio(), new Diagnostico(solicitud.diagnostico()));
		return ResponseEntity.created(URI.create("/v1/autorizaciones/" + autorizacion.getId()))
			.body(ResultadoAutorizacion.de(autorizacion));
	}

	@GetMapping("/autorizaciones/{id}")
	DetalleAutorizacion detalle(@PathVariable long id) {
		return DetalleAutorizacion.de(consulta.porId(id));
	}

	@GetMapping("/afiliados/{idAfiliado}/autorizaciones")
	PaginaHistorial historial(@PathVariable String idAfiliado,
			@RequestParam(defaultValue = "0") @Min(0) int pagina,
			@RequestParam(defaultValue = "20") @Min(1) @Max(100) int tamano) {
		return PaginaHistorial.de(consulta.historial(idAfiliado, pagina, tamano));
	}

}
