package com.smartlogix.envios.transportista;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Pruebas del Factory Method de Transportistas")
class TransportistaFactoryTest {

    @Test
    @DisplayName("crear() devuelve Chilexpress para el tipo CHILEXPRESS (case-insensitive)")
    void crear_chilexpress() {
        Transportista t = TransportistaFactory.crear("chilexpress");
        assertThat(t).isInstanceOf(Chilexpress.class);
        assertThat(t.getNombre()).isEqualTo("CHILEXPRESS");
    }

    @Test
    @DisplayName("crear() devuelve Starken para el tipo STARKEN")
    void crear_starken() {
        assertThat(TransportistaFactory.crear("STARKEN")).isInstanceOf(Starken.class);
    }

    @Test
    @DisplayName("crear() acepta alias de Correos de Chile")
    void crear_correos() {
        assertThat(TransportistaFactory.crear("CORREOS")).isInstanceOf(CorreosChile.class);
        assertThat(TransportistaFactory.crear("CorreosChile")).isInstanceOf(CorreosChile.class);
    }

    @Test
    @DisplayName("crear() lanza excepción con transportista no soportado")
    void crear_noSoportado() {
        assertThatThrownBy(() -> TransportistaFactory.crear("UPS"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("no soportado");
    }

    @Test
    @DisplayName("crear() lanza excepción con tipo nulo")
    void crear_nulo() {
        assertThatThrownBy(() -> TransportistaFactory.crear(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("disponibles() devuelve los tres transportistas")
    void disponibles() {
        List<Transportista> lista = TransportistaFactory.disponibles();
        assertThat(lista).hasSize(3);
        assertThat(lista).extracting(Transportista::getNombre)
                .containsExactlyInAnyOrder("CHILEXPRESS", "STARKEN", "CORREOS");
    }

    @Test
    @DisplayName("Chilexpress: más caro y más rápido; recargo fuera de la RM")
    void tarifasChilexpress() {
        Transportista t = new Chilexpress();
        // Metropolitana: (3990 + 1200*2) * 1.0 = 6390 ; 1 día
        assertThat(t.calcularCosto(2, "METROPOLITANA")).isEqualTo(6390);
        assertThat(t.calcularDiasEntrega("METROPOLITANA")).isEqualTo(1);
        // Otra región: (3990 + 1200*2) * 1.5 = 9585 ; 3 días
        assertThat(t.calcularCosto(2, "BIOBIO")).isEqualTo(9585);
        assertThat(t.calcularDiasEntrega("BIOBIO")).isEqualTo(3);
    }

    @Test
    @DisplayName("Starken: tarifa y plazo intermedios")
    void tarifasStarken() {
        Transportista t = new Starken();
        // (2990 + 850*1) * 1.0 = 3840 ; 2 días
        assertThat(t.calcularCosto(1, "METROPOLITANA")).isEqualTo(3840);
        assertThat(t.calcularDiasEntrega("METROPOLITANA")).isEqualTo(2);
        assertThat(t.calcularDiasEntrega("OTRA")).isEqualTo(4);
    }

    @Test
    @DisplayName("Correos: el más económico y más lento")
    void tarifasCorreos() {
        Transportista t = new CorreosChile();
        // (1990 + 600*1) * 1.0 = 2590 ; 3 días
        assertThat(t.calcularCosto(1, "METROPOLITANA")).isEqualTo(2590);
        assertThat(t.calcularDiasEntrega("METROPOLITANA")).isEqualTo(3);
        assertThat(t.calcularDiasEntrega("OTRA")).isEqualTo(6);
    }

    @Test
    @DisplayName("Región nula se trata como fuera de la RM (aplica recargo)")
    void regionNula() {
        Transportista t = new CorreosChile();
        assertThat(t.calcularDiasEntrega(null)).isEqualTo(6);
    }
}
