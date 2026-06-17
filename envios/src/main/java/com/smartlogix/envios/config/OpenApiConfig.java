package com.smartlogix.envios.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

/**
 * Configuración de la documentación OpenAPI / Swagger UI del MS-Envíos.
 * Swagger UI disponible en: http://localhost:8087/swagger-ui.html
 * Especificación OpenAPI (JSON) en: http://localhost:8087/v3/api-docs
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI enviosOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("SmartLogix - MS Envíos API")
                        .description("Microservicio de coordinación de envíos. Aplica el patrón Factory Method "
                                + "para asignar transportistas (Chilexpress, Starken, Correos de Chile), calcular "
                                + "tarifas y plazos, y cotizar la opción más conveniente.")
                        .version("1.0.0")
                        .contact(new Contact().name("Equipo SmartLogix")));
    }
}
