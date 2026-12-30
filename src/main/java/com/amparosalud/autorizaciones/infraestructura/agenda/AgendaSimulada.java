package com.amparosalud.autorizaciones.infraestructura.agenda;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import tools.jackson.databind.json.JsonMapper;

/** Reemplaza a la Agenda de Prestadores en desarrollo y pruebas. Atiende HTTP real para probar los tiempos de espera. */
public class AgendaSimulada implements AutoCloseable {

	public enum Respuesta {
		DISPONIBLE, SIN_DISPONIBILIDAD, SATURADA, LENTA
	}

	public record Reserva(String numeroReserva, String referencia) {
	}

	private static final double PROPORCION_LENTAS = 0.05;

	private static final JsonMapper JSON = new JsonMapper();

	private final HttpServer servidor;

	private final ExecutorService hilos = Executors.newVirtualThreadPerTaskExecutor();

	private final Queue<Respuesta> programadas = new ConcurrentLinkedQueue<>();

	private final List<Reserva> reservas = new CopyOnWriteArrayList<>();

	private final List<String> cuerposRecibidos = new CopyOnWriteArrayList<>();

	private final boolean lentitudAleatoria;

	public AgendaSimulada(int puerto, boolean lentitudAleatoria) throws IOException {
		this.lentitudAleatoria = lentitudAleatoria;
		this.servidor = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), puerto), 0);
		servidor.setExecutor(hilos);
		servidor.createContext("/reservas", this::atender);
		servidor.start();
	}

	/** Define las próximas respuestas a POST /reservas. Sin ninguna programada, hay disponibilidad. */
	public void programar(Respuesta... respuestas) {
		programadas.addAll(List.of(respuestas));
	}

	public void reiniciar() {
		programadas.clear();
		reservas.clear();
		cuerposRecibidos.clear();
	}

	public URI url() {
		return URI.create("http://localhost:" + servidor.getAddress().getPort());
	}

	public List<Reserva> reservas() {
		return List.copyOf(reservas);
	}

	public List<String> cuerposRecibidos() {
		return List.copyOf(cuerposRecibidos);
	}

	@Override
	public void close() {
		servidor.stop(0);
		hilos.shutdownNow();
	}

	private void atender(HttpExchange intercambio) throws IOException {
		try (intercambio) {
			switch (intercambio.getRequestMethod()) {
				case "POST" -> reservar(intercambio);
				case "GET" -> consultar(intercambio);
				default -> intercambio.sendResponseHeaders(405, -1);
			}
		}
	}

	private void reservar(HttpExchange intercambio) throws IOException {
		String cuerpo = new String(intercambio.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
		cuerposRecibidos.add(cuerpo);
		Respuesta respuesta = siguiente();
		if (respuesta == Respuesta.SIN_DISPONIBILIDAD || respuesta == Respuesta.SATURADA) {
			intercambio.sendResponseHeaders(respuesta == Respuesta.SATURADA ? 503 : 422, -1);
			return;
		}
		// Se registra antes de responder, igual que la Agenda real
		Reserva reserva = new Reserva("RES-" + (reservas.size() + 1),
				JSON.readTree(cuerpo).get("referencia").asString());
		reservas.add(reserva);
		if (respuesta == Respuesta.LENTA) {
			esperar();
		}
		responder(intercambio, 201, reserva);
	}

	private void consultar(HttpExchange intercambio) throws IOException {
		String consulta = intercambio.getRequestURI().getRawQuery();
		String referencia = URLDecoder.decode(consulta.substring("referencia=".length()), StandardCharsets.UTF_8);
		responder(intercambio, 200, reservas.stream().filter(r -> r.referencia().equals(referencia)).toList());
	}

	private Respuesta siguiente() {
		Respuesta programada = programadas.poll();
		if (programada != null) {
			return programada;
		}
		return lentitudAleatoria && ThreadLocalRandom.current().nextDouble() < PROPORCION_LENTAS ? Respuesta.LENTA
				: Respuesta.DISPONIBLE;
	}

	private static void esperar() {
		try {
			Thread.sleep(ThreadLocalRandom.current().nextLong(4000, 6000));
		}
		catch (InterruptedException interrupcion) {
			Thread.currentThread().interrupt();
		}
	}

	private static void responder(HttpExchange intercambio, int estado, Object cuerpo) throws IOException {
		byte[] json = JSON.writeValueAsBytes(cuerpo);
		intercambio.getResponseHeaders().add("Content-Type", "application/json");
		intercambio.sendResponseHeaders(estado, json.length);
		intercambio.getResponseBody().write(json);
	}

}
