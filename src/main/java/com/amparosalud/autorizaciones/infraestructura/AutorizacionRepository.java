package com.amparosalud.autorizaciones.infraestructura;

import java.time.LocalDate;
import java.util.Optional;

import com.amparosalud.autorizaciones.dominio.Autorizacion;
import com.amparosalud.autorizaciones.dominio.reglas.ConsumoCupo;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AutorizacionRepository extends JpaRepository<Autorizacion, Long>, ConsumoCupo {

	Slice<Autorizacion> findByIdAfiliado(String idAfiliado, Pageable pagina);

	Optional<Autorizacion> findByClaveIdempotencia(String claveIdempotencia);

	@Override
	@Query("""
			select count(a) from Autorizacion a
			where a.idAfiliado = :idAfiliado and a.codigoServicio = :codigoServicio
			and a.fechaServicio >= :desde and a.fechaServicio < :hasta
			and a.estado in (CONFIRMADA, PENDIENTE)
			""")
	long contar(String idAfiliado, String codigoServicio, LocalDate desde, LocalDate hasta);

}
