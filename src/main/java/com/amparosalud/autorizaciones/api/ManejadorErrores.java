package com.amparosalud.autorizaciones.api;

import java.util.Map;
import java.util.TreeMap;

import com.amparosalud.autorizaciones.aplicacion.ClaveReutilizadaException;
import com.amparosalud.autorizaciones.aplicacion.DatoNoValidoException;
import com.amparosalud.autorizaciones.aplicacion.NoEncontradoException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ManejadorErrores extends ResponseEntityExceptionHandler {

	@ExceptionHandler
	ProblemDetail noEncontrado(NoEncontradoException error) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, error.getMessage());
	}

	@ExceptionHandler
	ProblemDetail datoNoValido(DatoNoValidoException error) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, error.getMessage());
	}

	@ExceptionHandler
	ProblemDetail claveReutilizada(ClaveReutilizadaException error) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, error.getMessage());
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException error,
			HttpHeaders encabezados, HttpStatusCode estado, WebRequest peticion) {
		Map<String, String> campos = new TreeMap<>();
		error.getFieldErrors().forEach(campo -> campos.put(campo.getField(), campo.getDefaultMessage()));
		return camposNoValidos(error, campos, encabezados, estado, peticion);
	}

	// Spring usa este error cuando el método también valida encabezados o parámetros
	@Override
	protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException error,
			HttpHeaders encabezados, HttpStatusCode estado, WebRequest peticion) {
		Map<String, String> campos = new TreeMap<>();
		error.getBeanResults()
			.forEach(cuerpo -> cuerpo.getFieldErrors()
				.forEach(campo -> campos.put(campo.getField(), campo.getDefaultMessage())));
		error.getValueResults()
			.forEach(parametro -> parametro.getResolvableErrors()
				.forEach(fallo -> campos.put(parametro.getMethodParameter().getParameterName(),
						fallo.getDefaultMessage())));
		return camposNoValidos(error, campos, encabezados, estado, peticion);
	}

	/** Informa qué campos fallaron, sin devolver el valor recibido porque puede ser sensible. */
	private ResponseEntity<Object> camposNoValidos(Exception error, Map<String, String> campos,
			HttpHeaders encabezados, HttpStatusCode estado, WebRequest peticion) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, "La solicitud tiene campos no válidos");
		problema.setProperty("campos", campos);
		return handleExceptionInternal(error, problema, encabezados, estado, peticion);
	}

}
