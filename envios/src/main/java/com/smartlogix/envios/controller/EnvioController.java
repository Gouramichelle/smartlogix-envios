package com.smartlogix.envios.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.smartlogix.envios.model.Cotizacion;
import com.smartlogix.envios.model.Envio;
import com.smartlogix.envios.service.EnvioService;

import lombok.RequiredArgsConstructor;

/**
 * API REST del MS-Envíos. Documentada con OpenAPI/Swagger
 * (http://localhost:8087/swagger-ui.html).
 */
@RestController
@RequestMapping("/api/envios")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class EnvioController {

    private final EnvioService envioService;

    /** Lista todos los envíos. */
    @GetMapping
    public ResponseEntity<List<Envio>> listar() {
        return ResponseEntity.ok(envioService.obtenerTodos());
    }

    /** Obtiene un envío por su ID. */
    @GetMapping("/{id}")
    public ResponseEntity<Envio> obtener(@PathVariable Long id) {
        return envioService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Obtiene el envío asociado a un pedido. */
    @GetMapping("/pedido/{pedidoId}")
    public ResponseEntity<Envio> obtenerPorPedido(@PathVariable Long pedidoId) {
        return envioService.obtenerPorPedido(pedidoId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Consulta pública de un envío por su número de seguimiento. */
    @GetMapping("/seguimiento/{numeroSeguimiento}")
    public ResponseEntity<Envio> obtenerPorSeguimiento(@PathVariable String numeroSeguimiento) {
        return envioService.obtenerPorSeguimiento(numeroSeguimiento)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Cotiza el envío con todos los transportistas disponibles. */
    @GetMapping("/cotizar")
    public ResponseEntity<List<Cotizacion>> cotizar(
            @RequestParam(defaultValue = "1.0") double pesoKg,
            @RequestParam(defaultValue = "METROPOLITANA") String region) {
        return ResponseEntity.ok(envioService.cotizar(pesoKg, region));
    }

    /** Crea un nuevo envío (transportista indicado o selección automática). */
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Envio envio) {
        try {
            return new ResponseEntity<>(envioService.crearEnvio(envio), HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /** Actualiza el estado logístico del envío (PREPARANDO, EN_RUTA, ENTREGADO). */
    @PutMapping("/{id}/estado")
    public ResponseEntity<?> actualizarEstado(@PathVariable Long id, @RequestParam String estado) {
        try {
            return ResponseEntity.ok(envioService.actualizarEstado(id, estado));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /** Elimina un envío. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        try {
            envioService.eliminarEnvio(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
