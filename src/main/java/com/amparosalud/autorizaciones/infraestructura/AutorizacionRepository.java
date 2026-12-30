package com.amparosalud.autorizaciones.infraestructura;

import com.amparosalud.autorizaciones.dominio.Autorizacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AutorizacionRepository extends JpaRepository<Autorizacion, Long> {
}
