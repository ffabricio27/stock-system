
package com.bigoutlet.stocksystem.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Stock System API - Big Outlet")
                        .version("1.0.0")
                        .description("Sistema de gestión de inventario para análisis de competencia y dashboard financiero.") // 
                        .contact(new Contact()
                                .name("Desarrollado por Fabricio!") //
                                .email("ffrezza@utn.edu.ar")
                                .url("https://www.linkedin.com/in/tu-perfil"))
                )
                .addSecurityItem(new SecurityRequirement().addList("ApiKeyAuth"))
                .components(new Components()
                        .addSecuritySchemes("ApiKeyAuth", new SecurityScheme()
                                .name("X-API-KEY") // Nombre del header
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)));
    }

}
