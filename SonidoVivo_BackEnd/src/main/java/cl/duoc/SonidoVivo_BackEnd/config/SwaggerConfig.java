package cl.duoc.SonidoVivo_BackEnd.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "API REST - SonidoVivo",
                version = "1.0",
                description = "API REST oficial desarrollada con Spring Boot, Spring Security, JWT y Spring Data JPA para la tienda de instrumentos musicales SonidoVivo."
        )
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Ingrese el token JWT obtenido en /api/auth/login o /api/v1/auth/login"
)
public class SwaggerConfig {
}
