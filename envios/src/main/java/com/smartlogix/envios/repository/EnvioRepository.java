package com.smartlogix.envios.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartlogix.envios.model.Envio;

/**
 * Repositorio JPA (patrón Repository) para la entidad Envio.
 * Spring Data JPA provee la implementación en tiempo de ejecución.
 */
@Repository
public interface EnvioRepository extends JpaRepository<Envio, Long> {

    /** Busca el envío asociado a un pedido. */
    Optional<Envio> findByPedidoId(Long pedidoId);

    /** Busca un envío por su número de seguimiento (tracking). */
    Optional<Envio> findByNumeroSeguimiento(String numeroSeguimiento);

    /** Lista los envíos en un estado logístico determinado. */
    List<Envio> findByEstado(String estado);
}
