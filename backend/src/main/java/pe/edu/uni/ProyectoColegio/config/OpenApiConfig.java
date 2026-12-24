package pe.edu.uni.ProyectoColegio.config;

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

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI colegioOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Colegio Habitch API")
                        .version("2.0.0")
                        .description("API REST para gestión académica: autenticación JWT, matrícula, cronograma y registro de pagos, y consulta de horarios.")
                        .contact(new Contact()
                                .name("Luis Rodrigo Nuñez Principe")
                                .url("https://github.com/LuisRodrigo2024/PROYECTO-POO")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
