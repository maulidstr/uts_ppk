package com.stisync.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI stisyncOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("STISync API Documentation")
                        .description("RESTful API untuk Layanan Manajemen Tugas Mahasiswa Politeknik Statistika STIS. " +
                                "API ini menyediakan endpoint untuk manajemen user, task, dan submission dengan " +
                                "autentikasi JWT. Untuk menggunakan API yang memerlukan autentikasi, klik tombol " +
                                "'Authorize' di kanan atas dan masukkan token JWT yang didapat dari endpoint /api/auth/login.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("STISync Team")
                                .email("admin@stis.ac.id")
                                .url("https://stis.ac.id"))
                        .license(new License()
                                .name("Educational Project")
                                .url("https://stis.ac.id")))

                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Development Server"),
                        new Server()
                                .url("https://api.stisync.com")
                                .description("Production Server (if available)")
                ))

                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Masukkan JWT token yang didapat dari endpoint /api/auth/login. " +
                                                "Format: Bearer <token>")))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName));
    }
}