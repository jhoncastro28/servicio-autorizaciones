package com.amparosalud.autorizaciones.api;

import java.util.Map;
import java.util.TreeMap;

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

	/** Informa qué campos fallaron, sin devolver el valor recibido porque puede ser sensible. */
	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException error,
			HttpHeaders encabezados, HttpStatusCode estado, WebRequest peticion) {
		Map<String, String> campos = new TreeMap<>();
		error.getFieldErrors().forEach(campo -> campos.put(campo.getField(), campo.getDefaultMessage()));
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, "La solicitud tiene campos no válidos");
		problema.setProperty("campos", campos);
		return handleExceptionInternal(error, problema, encabezados, estado, peticion);
	}

}
