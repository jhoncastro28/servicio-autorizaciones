package com.amparosalud.autorizaciones.api;

import java.net.URI;

import com.amparosalud.autorizaciones.aplicacion.ConsultaAutorizaciones;
import com.amparosalud.autorizaciones.aplicacion.NuevaSolicitud;
import com.amparosalud.autorizaciones.aplicacion.ServicioAutorizaciones;
import com.amparosalud.autorizaciones.dominio.Autorizacion;
import com.amparosalud.autorizaciones.dominio.Diagnostico;
import com.amparosalud.autorizaciones.infraestructura.seguridad.Perfil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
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
	ResponseEntity<ResultadoAutorizacion> solicitar(
			@RequestHeader("Idempotency-Key") @NotBlank @Size(max = 100) String claveIdempotencia,
			@Valid @RequestBody SolicitudAutorizacion solicitud) {
		Autorizacion autorizacion = servicio.solicitar(new NuevaSolicitud(claveIdempotencia, solicitud.idAfiliado(),
				solicitud.codigoServicio(), solicitud.fechaServicio(), new Diagnostico(solicitud.diagnostico())));
		return ResponseEntity.created(URI.create("/v1/autorizaciones/" + autorizacion.getId()))
			.body(ResultadoAutorizacion.de(autorizacion));
	}

	@GetMapping("/autorizaciones/{id}")
	DetalleAutorizacion detalle(@PathVariable long id, Authentication autenticacion) {
		return DetalleAutorizacion.de(consulta.porId(id), Perfil.CLINICA.corresponde(autenticacion));
	}

	@GetMapping("/afiliados/{idAfiliado}/autorizaciones")
	PaginaHistorial historial(@PathVariable String idAfiliado,
			@RequestParam(defaultValue = "0") @Min(0) @Max(10_000) int pagina,
			@RequestParam(defaultValue = "20") @Min(1) @Max(100) int tamano, Authentication autenticacion) {
		return PaginaHistorial.de(consulta.historial(idAfiliado, pagina, tamano),
				Perfil.CLINICA.corresponde(autenticacion));
	}

}
