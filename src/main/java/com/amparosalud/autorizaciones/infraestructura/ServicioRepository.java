package com.amparosalud.autorizaciones.infraestructura;

import com.amparosalud.autorizaciones.dominio.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicioRepository extends JpaRepository<Servicio, String> {
}
