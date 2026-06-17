package com.smartlogix.envios;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Verifica que el contexto de Spring del MS-Envíos se levante correctamente
 * (todos los beans se construyen y cablean sin errores), usando H2 en memoria.
 */
@SpringBootTest
@DisplayName("Pruebas de la Aplicación Envíos")
class EnviosApplicationTest {

    @Test
    @DisplayName("El contexto de la aplicación carga correctamente")
    void contextLoads() {
        // Si el contexto no carga, la prueba falla automáticamente.
    }
}
