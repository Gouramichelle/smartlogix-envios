package com.smartlogix.envios.service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.smartlogix.envios.model.Cotizacion;
import com.smartlogix.envios.model.Envio;
import com.smartlogix.envios.repository.EnvioRepository;
import com.smartlogix.envios.transportista.Transportista;
import com.smartlogix.envios.transportista.TransportistaFactory;

import lombok.RequiredArgsConstructor;

/**
 * Lógica de negocio del MS-Envíos.
 *
 * Aplica el patrón Factory Method ({@link TransportistaFactory}) para crear el
 * transportista solicitado y calcular costo y plazo. Si no se especifica
 * transportista, selecciona automáticamente el más económico ("cotización
 * inteligente").
 */
@Service
@RequiredArgsConstructor
public class EnvioService {

    private final EnvioRepository envioRepository;

    private static final String REGION_POR_DEFECTO = "METROPOLITANA";
    private static final double PESO_POR_DEFECTO = 1.0;
    private static final List<String> ESTADOS_VALIDOS = List.of("PREPARANDO", "EN_RUTA", "ENTREGADO");

    public List<Envio> obtenerTodos() {
        return envioRepository.findAll();
    }

    public Optional<Envio> obtenerPorId(Long id) {
        return envioRepository.findById(id);
    }

    public Optional<Envio> obtenerPorPedido(Long pedidoId) {
        return envioRepository.findByPedidoId(pedidoId);
    }

    public Optional<Envio> obtenerPorSeguimiento(String numeroSeguimiento) {
        return envioRepository.findByNumeroSeguimiento(numeroSeguimiento);
    }

    /**
     * Crea un nuevo envío. Si el transportista viene indicado se usa ese; si no,
     * se selecciona automáticamente la alternativa más económica.
     */
    public Envio crearEnvio(Envio envio) {
        if (envio.getPedidoId() == null) {
            throw new IllegalArgumentException("El envío debe estar asociado a un pedidoId");
        }

        // Valores por defecto para los datos logísticos opcionales.
        String region = (envio.getRegion() == null || envio.getRegion().isBlank())
                ? REGION_POR_DEFECTO : envio.getRegion();
        double peso = (envio.getPesoKg() == null || envio.getPesoKg() <= 0)
                ? PESO_POR_DEFECTO : envio.getPesoKg();

        // Factory Method: transportista indicado o selección automática del más barato.
        Transportista transportista = (envio.getTransportista() == null || envio.getTransportista().isBlank())
                ? seleccionarMasEconomico(peso, region)
                : TransportistaFactory.crear(envio.getTransportista());

        envio.setRegion(region);
        envio.setPesoKg(peso);
        envio.setTransportista(transportista.getNombre());
        envio.setCostoEnvio(transportista.calcularCosto(peso, region));
        envio.setDiasEstimados(transportista.calcularDiasEntrega(region));
        envio.setEstado("PREPARANDO");
        envio.setNumeroSeguimiento(generarTracking());

        return envioRepository.save(envio);
    }

    /**
     * Devuelve la cotización de todos los transportistas disponibles para un
     * peso y región dados, ordenadas de la más económica a la más cara.
     */
    public List<Cotizacion> cotizar(double pesoKg, String region) {
        String regionFinal = (region == null || region.isBlank()) ? REGION_POR_DEFECTO : region;
        double pesoFinal = pesoKg <= 0 ? PESO_POR_DEFECTO : pesoKg;
        return TransportistaFactory.disponibles().stream()
                .map(t -> new Cotizacion(t.getNombre(),
                        t.calcularCosto(pesoFinal, regionFinal),
                        t.calcularDiasEntrega(regionFinal)))
                .sorted(Comparator.comparingDouble(Cotizacion::costo))
                .toList();
    }

    /** Actualiza el estado logístico del envío validando que sea un estado permitido. */
    public Envio actualizarEstado(Long id, String nuevoEstado) {
        if (nuevoEstado == null || !ESTADOS_VALIDOS.contains(nuevoEstado.toUpperCase())) {
            throw new IllegalArgumentException("Estado no válido: " + nuevoEstado);
        }
        return envioRepository.findById(id).map(envio -> {
            envio.setEstado(nuevoEstado.toUpperCase());
            return envioRepository.save(envio);
        }).orElseThrow(() -> new RuntimeException("Envío no encontrado con ID: " + id));
    }

    public void eliminarEnvio(Long id) {
        if (envioRepository.existsById(id)) {
            envioRepository.deleteById(id);
        } else {
            throw new RuntimeException("Envío no encontrado con ID: " + id);
        }
    }

    private Transportista seleccionarMasEconomico(double pesoKg, String region) {
        return TransportistaFactory.disponibles().stream()
                .min(Comparator.comparingDouble(t -> t.calcularCosto(pesoKg, region)))
                .orElseThrow(() -> new IllegalStateException("No hay transportistas disponibles"));
    }

    private String generarTracking() {
        return "SLX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
