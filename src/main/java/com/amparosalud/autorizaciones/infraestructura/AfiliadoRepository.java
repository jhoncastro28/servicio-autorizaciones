package com.amparosalud.autorizaciones.infraestructura;

import java.util.Optional;

import com.amparosalud.autorizaciones.dominio.Afiliado;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface AfiliadoRepository extends JpaRepository<Afiliado, String> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select a from Afiliado a where a.id = :id")
	Optional<Afiliado> buscarYBloquear(String id);

}
