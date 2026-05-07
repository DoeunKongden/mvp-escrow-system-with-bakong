package com.example.bakongkhqrapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI(
            @Value("${spring.application.name:bakong-khqr-api}") String appName,
            @Value("${app.version:0.0.1}") String appVersion,
            @Value("${app.api-base-url:http://localhost:${server.port:8080}}") String apiBaseUrl
    ) {
        return new OpenAPI()
                .info(new Info()
                        .title(appName)
                        .description("Simple REST API for Bakong KHQR escrow flows.")
                        .version(appVersion))
                .servers(List.of(new Server().url(apiBaseUrl)));
    }
}

