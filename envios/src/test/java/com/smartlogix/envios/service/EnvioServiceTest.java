package com.smartlogix.envios.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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

import com.smartlogix.envios.model.Cotizacion;
import com.smartlogix.envios.model.Envio;
import com.smartlogix.envios.repository.EnvioRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas del servicio de Envíos")
class EnvioServiceTest {

    @Mock
    private EnvioRepository envioRepository;

    @InjectMocks
    private EnvioService envioService;

    private Envio envio;

    @BeforeEach
    void setUp() {
        envio = new Envio();
        envio.setPedidoId(1L);
        envio.setCliente("Cliente Web");
        envio.setDireccion("Av. Siempre Viva 742");
        envio.setRegion("METROPOLITANA");
        envio.setPesoKg(2.0);
    }

    /** El repositorio devuelve la misma entidad que recibe. */
    private void stubSaveEcho() {
        when(envioRepository.save(any(Envio.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    @DisplayName("crearEnvio() con transportista indicado usa el Factory y calcula costo/plazo")
    void crearEnvio_transportistaIndicado() {
        stubSaveEcho();
        envio.setTransportista("CHILEXPRESS");

        Envio resultado = envioService.crearEnvio(envio);

        assertThat(resultado.getTransportista()).isEqualTo("CHILEXPRESS");
        assertThat(resultado.getCostoEnvio()).isEqualTo(6390); // (3990 + 1200*2)
        assertThat(resultado.getDiasEstimados()).isEqualTo(1);
        assertThat(resultado.getEstado()).isEqualTo("PREPARANDO");
        assertThat(resultado.getNumeroSeguimiento()).startsWith("SLX-");
        verify(envioRepository).save(resultado);
    }

    @Test
    @DisplayName("crearEnvio() sin transportista selecciona automáticamente el más económico")
    void crearEnvio_seleccionAutomatica() {
        stubSaveEcho();
        envio.setTransportista(null);

        Envio resultado = envioService.crearEnvio(envio);

        // Para 2kg en RM, Correos (1990+600*2=3190) es el más barato.
        assertThat(resultado.getTransportista()).isEqualTo("CORREOS");
        assertThat(resultado.getCostoEnvio()).isEqualTo(3190);
    }

    @Test
    @DisplayName("crearEnvio() aplica valores por defecto de región y peso")
    void crearEnvio_valoresPorDefecto() {
        stubSaveEcho();
        envio.setRegion(null);
        envio.setPesoKg(null);
        envio.setTransportista("STARKEN");

        Envio resultado = envioService.crearEnvio(envio);

        assertThat(resultado.getRegion()).isEqualTo("METROPOLITANA");
        assertThat(resultado.getPesoKg()).isEqualTo(1.0);
        assertThat(resultado.getCostoEnvio()).isEqualTo(3840); // (2990 + 850*1)
    }

    @Test
    @DisplayName("crearEnvio() falla si no hay pedidoId")
    void crearEnvio_sinPedido() {
        envio.setPedidoId(null);
        assertThatThrownBy(() -> envioService.crearEnvio(envio))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("pedidoId");
        verify(envioRepository, never()).save(any());
    }

    @Test
    @DisplayName("cotizar() devuelve las 3 alternativas ordenadas por costo ascendente")
    void cotizar() {
        List<Cotizacion> cotizaciones = envioService.cotizar(2.0, "METROPOLITANA");

        assertThat(cotizaciones).hasSize(3);
        assertThat(cotizaciones.get(0).transportista()).isEqualTo("CORREOS");
        assertThat(cotizaciones.get(2).transportista()).isEqualTo("CHILEXPRESS");
        // Ordenadas de menor a mayor costo
        assertThat(cotizaciones.get(0).costo()).isLessThanOrEqualTo(cotizaciones.get(1).costo());
        assertThat(cotizaciones.get(1).costo()).isLessThanOrEqualTo(cotizaciones.get(2).costo());
    }

    @Test
    @DisplayName("actualizarEstado() cambia el estado de un envío existente")
    void actualizarEstado_ok() {
        stubSaveEcho();
        Envio existente = new Envio();
        existente.setId(5L);
        existente.setEstado("PREPARANDO");
        when(envioRepository.findById(5L)).thenReturn(Optional.of(existente));

        Envio actualizado = envioService.actualizarEstado(5L, "en_ruta");

        assertThat(actualizado.getEstado()).isEqualTo("EN_RUTA");
    }

    @Test
    @DisplayName("actualizarEstado() rechaza estados no válidos")
    void actualizarEstado_invalido() {
        assertThatThrownBy(() -> envioService.actualizarEstado(5L, "PERDIDO"))
                .isInstanceOf(IllegalArgumentException.class);
        verify(envioRepository, never()).save(any());
    }

    @Test
    @DisplayName("actualizarEstado() falla si el envío no existe")
    void actualizarEstado_noExiste() {
        when(envioRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> envioService.actualizarEstado(99L, "ENTREGADO"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("no encontrado");
    }

    @Test
    @DisplayName("eliminarEnvio() elimina cuando existe")
    void eliminar_ok() {
        when(envioRepository.existsById(1L)).thenReturn(true);
        envioService.eliminarEnvio(1L);
        verify(envioRepository).deleteById(1L);
    }

    @Test
    @DisplayName("eliminarEnvio() falla cuando no existe")
    void eliminar_noExiste() {
        when(envioRepository.existsById(2L)).thenReturn(false);
        assertThatThrownBy(() -> envioService.eliminarEnvio(2L))
                .isInstanceOf(RuntimeException.class);
        verify(envioRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("obtenerTodos() delega en el repositorio")
    void obtenerTodos() {
        when(envioRepository.findAll()).thenReturn(List.of(envio));
        assertThat(envioService.obtenerTodos()).containsExactly(envio);
    }

    @Test
    @DisplayName("obtenerPorId() y obtenerPorPedido() delegan en el repositorio")
    void obtenerPorIdYPedido() {
        when(envioRepository.findById(1L)).thenReturn(Optional.of(envio));
        when(envioRepository.findByPedidoId(1L)).thenReturn(Optional.of(envio));
        assertThat(envioService.obtenerPorId(1L)).contains(envio);
        assertThat(envioService.obtenerPorPedido(1L)).contains(envio);
    }

    @Test
    @DisplayName("obtenerPorSeguimiento() delega en el repositorio")
    void obtenerPorSeguimiento() {
        when(envioRepository.findByNumeroSeguimiento("SLX-ABC123")).thenReturn(Optional.of(envio));
        assertThat(envioService.obtenerPorSeguimiento("SLX-ABC123")).contains(envio);
    }
}
