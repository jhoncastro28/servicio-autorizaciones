package com.amparosalud.autorizaciones.infraestructura.agenda;

import java.io.IOException;
import java.net.http.HttpClient;
import java.util.Arrays;
import java.util.Optional;

import com.amparosalud.autorizaciones.aplicacion.Agenda;
import com.amparosalud.autorizaciones.aplicacion.ResultadoReserva;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClient.RequestHeadersSpec.ConvertibleClientHttpResponse;
import org.springframework.web.client.RestClientException;

@Component
public class ClienteAgenda implements Agenda {

	private record Reserva(String numeroReserva) {
	}

	private final RestClient http;

	public ClienteAgenda(PropiedadesAgenda propiedades) {
		JdkClientHttpRequestFactory conexiones = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
			.version(HttpClient.Version.HTTP_1_1)
			.connectTimeout(propiedades.tiempoEspera())
			.build());
		conexiones.setReadTimeout(propiedades.tiempoEspera());
		this.http = RestClient.builder().baseUrl(propiedades.url()).requestFactory(conexiones).build();
	}

	@Override
	public ResultadoReserva reservar(SolicitudReserva solicitud) {
		try {
			return http.post().uri("/reservas").contentType(MediaType.APPLICATION_JSON).body(solicitud)
				.exchange((peticion, respuesta) -> interpretar(respuesta));
		}
		catch (RestClientException error) {
			throw new AgendaNoDisponibleException("sin respuesta de la Agenda", error);
		}
	}

	@Override
	public Optional<String> buscarNumeroReserva(String referencia) {
		try {
			Reserva[] reservas = http.get().uri("/reservas?referencia={referencia}", referencia).retrieve()
				.body(Reserva[].class);
			return Arrays.stream(reservas == null ? new Reserva[0] : reservas).map(Reserva::numeroReserva).findFirst();
		}
		catch (RestClientException error) {
			throw new AgendaNoDisponibleException("la consulta de reservas falló", error);
		}
	}

	private static ResultadoReserva interpretar(ConvertibleClientHttpResponse respuesta) throws IOException {
		int estado = respuesta.getStatusCode().value();
		if (estado == 422) {
			return new ResultadoReserva.SinDisponibilidad();
		}
		Reserva reserva = estado == 201 ? respuesta.bodyTo(Reserva.class) : null;
		if (reserva == null || reserva.numeroReserva() == null) {
			throw new AgendaNoDisponibleException("respuesta " + estado);
		}
		return new ResultadoReserva.Reservada(reserva.numeroReserva());
	}

}
