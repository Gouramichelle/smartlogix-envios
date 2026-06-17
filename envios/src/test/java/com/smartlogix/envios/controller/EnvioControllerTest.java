package com.smartlogix.envios.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.smartlogix.envios.model.Cotizacion;
import com.smartlogix.envios.model.Envio;
import com.smartlogix.envios.service.EnvioService;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas del controlador de Envíos")
class EnvioControllerTest {

    @Mock
    private EnvioService envioService;

    @InjectMocks
    private EnvioController envioController;

    private Envio envio;

    @BeforeEach
    void setUp() {
        envio = new Envio();
        envio.setId(1L);
        envio.setPedidoId(10L);
        envio.setEstado("PREPARANDO");
        envio.setTransportista("CHILEXPRESS");
    }

    @Test
    @DisplayName("listar() retorna 200 con la lista")
    void listar() {
        when(envioService.obtenerTodos()).thenReturn(List.of(envio));
        ResponseEntity<List<Envio>> r = envioController.listar();
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(r.getBody()).containsExactly(envio);
    }

    @Test
    @DisplayName("obtener() retorna 200 cuando existe")
    void obtener_existe() {
        when(envioService.obtenerPorId(1L)).thenReturn(Optional.of(envio));
        assertThat(envioController.obtener(1L).getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("obtener() retorna 404 cuando no existe")
    void obtener_noExiste() {
        when(envioService.obtenerPorId(2L)).thenReturn(Optional.empty());
        assertThat(envioController.obtener(2L).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("obtenerPorPedido() retorna 200 cuando existe")
    void obtenerPorPedido() {
        when(envioService.obtenerPorPedido(10L)).thenReturn(Optional.of(envio));
        assertThat(envioController.obtenerPorPedido(10L).getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("obtenerPorSeguimiento() retorna 200 cuando existe")
    void obtenerPorSeguimiento_existe() {
        when(envioService.obtenerPorSeguimiento("SLX-ABC123")).thenReturn(Optional.of(envio));
        assertThat(envioController.obtenerPorSeguimiento("SLX-ABC123").getStatusCode())
                .isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("obtenerPorSeguimiento() retorna 404 cuando no existe")
    void obtenerPorSeguimiento_noExiste() {
        when(envioService.obtenerPorSeguimiento("XXX")).thenReturn(Optional.empty());
        assertThat(envioController.obtenerPorSeguimiento("XXX").getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("cotizar() retorna 200 con las cotizaciones")
    void cotizar() {
        List<Cotizacion> cots = List.of(new Cotizacion("CORREOS", 2590, 3));
        when(envioService.cotizar(1.0, "METROPOLITANA")).thenReturn(cots);
        ResponseEntity<List<Cotizacion>> r = envioController.cotizar(1.0, "METROPOLITANA");
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(r.getBody()).isEqualTo(cots);
    }

    @Test
    @DisplayName("crear() retorna 201 cuando el envío es válido")
    void crear_ok() {
        when(envioService.crearEnvio(any(Envio.class))).thenReturn(envio);
        ResponseEntity<?> r = envioController.crear(envio);
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(r.getBody()).isEqualTo(envio);
    }

    @Test
    @DisplayName("crear() retorna 400 ante datos inválidos")
    void crear_invalido() {
        when(envioService.crearEnvio(any(Envio.class)))
                .thenThrow(new IllegalArgumentException("El envío debe estar asociado a un pedidoId"));
        ResponseEntity<?> r = envioController.crear(envio);
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("actualizarEstado() retorna 200 al cambiar el estado")
    void actualizarEstado_ok() {
        when(envioService.actualizarEstado(1L, "EN_RUTA")).thenReturn(envio);
        ResponseEntity<?> r = envioController.actualizarEstado(1L, "EN_RUTA");
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("actualizarEstado() retorna 400 con estado inválido")
    void actualizarEstado_invalido() {
        when(envioService.actualizarEstado(1L, "X"))
                .thenThrow(new IllegalArgumentException("Estado no válido"));
        assertThat(envioController.actualizarEstado(1L, "X").getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("actualizarEstado() retorna 404 si el envío no existe")
    void actualizarEstado_noExiste() {
        when(envioService.actualizarEstado(9L, "ENTREGADO"))
                .thenThrow(new RuntimeException("Envío no encontrado"));
        assertThat(envioController.actualizarEstado(9L, "ENTREGADO").getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("eliminar() retorna 204 cuando elimina")
    void eliminar_ok() {
        ResponseEntity<Void> r = envioController.eliminar(1L);
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    @DisplayName("eliminar() retorna 404 cuando no existe")
    void eliminar_noExiste() {
        doThrow(new RuntimeException("no encontrado")).when(envioService).eliminarEnvio(eq(5L));
        assertThat(envioController.eliminar(5L).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
