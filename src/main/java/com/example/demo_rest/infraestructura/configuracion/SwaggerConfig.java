package com.example.demo_rest.infraestructura.configuracion;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Saludos - Arquitectura Hexagonal")
                        .version("1.0")
                        .description("Documentación de mi primer proyecto en Debian 12"));
    }
}
