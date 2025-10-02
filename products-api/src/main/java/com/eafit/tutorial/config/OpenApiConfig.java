package com.eafit.tutorial.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Products API - Tutorial Spring Boot",
        version = "1.0.0",
        description = "API REST para gestión de productos (taller).",
        contact = @Contact(name = "Equipo EAFIT", email = "soporte@eafit.edu.co"),
        license = @License(name = "MIT", url = "https://opensource.org/licenses/MIT")
    ),
    servers = {
        @Server(url = "http://localhost:8080", description = "Local")
    }
)
public class OpenApiConfig {}
