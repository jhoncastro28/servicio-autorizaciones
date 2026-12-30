package com.amparosalud.autorizaciones.aplicacion;

import com.amparosalud.autorizaciones.dominio.Autorizacion;
import com.amparosalud.autorizaciones.infraestructura.AfiliadoRepository;
import com.amparosalud.autorizaciones.infraestructura.AutorizacionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ConsultaAutorizaciones {

	// El id desempata las fechas iguales para que ninguna fila se repita entre páginas
	private static final Sort MAS_RECIENTE_PRIMERO = Sort.by(Sort.Direction.DESC, "fechaServicio", "id");

	private final AfiliadoRepository afiliados;

	private final AutorizacionRepository autorizaciones;

	public ConsultaAutorizaciones(AfiliadoRepository afiliados, AutorizacionRepository autorizaciones) {
		this.afiliados = afiliados;
		this.autorizaciones = autorizaciones;
	}

	public Autorizacion porId(long id) {
		return autorizaciones.findById(id)
			.orElseThrow(() -> new NoEncontradoException("La autorización no existe"));
	}

	public Slice<Autorizacion> historial(String idAfiliado, int pagina, int tamano) {
		if (!afiliados.existsById(idAfiliado)) {
			throw new NoEncontradoException("El afiliado no existe");
		}
		return autorizaciones.findByIdAfiliado(idAfiliado, PageRequest.of(pagina, tamano, MAS_RECIENTE_PRIMERO));
	}

}
