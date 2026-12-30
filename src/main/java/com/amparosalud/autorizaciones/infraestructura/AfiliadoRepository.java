package com.amparosalud.autorizaciones.infraestructura;

import com.amparosalud.autorizaciones.dominio.Afiliado;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AfiliadoRepository extends JpaRepository<Afiliado, String> {
}
